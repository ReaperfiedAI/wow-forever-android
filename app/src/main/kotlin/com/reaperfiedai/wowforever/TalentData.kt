package com.reaperfiedai.wowforever

/**
 * Data model for one row of the talents CSV.
 *
 * Schema (header resolved by name, so column order is free):
 *   id          stable identifier
 *   name        display name
 *   tier        integer tier, 1 = top
 *   requires    pipe-separated prerequisite talent ids, may be empty
 *   description free text; quoted fields with "" escapes are supported
 */
data class Talent(
    val id: String,
    val name: String,
    val tier: Int,
    val requires: List<String>,
    val description: String,
)

private val requiredColumns = listOf("id", "name", "tier", "requires", "description")

/** Splits the fetched CSV text into rows of fields (RFC 4180-ish subset). */
fun parseCsvRows(text: String): List<List<String>> {
    val rows = mutableListOf<List<String>>()
    var row = mutableListOf<String>()
    var field = ""
    var inQuotes = false
    var i = if (text.isNotEmpty() && text[0] == '\uFEFF') 1 else 0

    while (i < text.length) {
        val c = text[i]
        if (inQuotes) {
            if (c == '"') {
                if (i + 1 < text.length && text[i + 1] == '"') {
                    field += "\""
                    i += 2
                    continue
                }
                inQuotes = false
            } else {
                field += c.toString()
            }
        } else if (c == '"') {
            inQuotes = true
        } else if (c == ',') {
            row.add(field)
            field = ""
        } else if (c == '\n' || c == '\r') {
            row.add(field)
            field = ""
            rows.add(row)
            row = mutableListOf()
            if (c == '\r' && i + 1 < text.length && text[i + 1] == '\n') i += 1
        } else {
            field += c.toString()
        }
        i += 1
    }
    if (inQuotes) throw IllegalArgumentException("talents CSV has an unterminated quoted field")
    if (field.isNotEmpty() || row.isNotEmpty()) {
        row.add(field)
        rows.add(row)
    }
    return rows.filter { r -> r.any { f -> f.isNotBlank() } }
}

/** Parses the fetched CSV text into the typed talent model. */
fun parseTalentsCsv(csv: String): List<Talent> {
    val rows = parseCsvRows(csv)
    if (rows.isEmpty()) throw IllegalArgumentException("talents CSV is empty")

    val header = rows[0].map { it.trim().lowercase() }
    val columnIndex = requiredColumns.map { col ->
        val idx = header.indexOf(col)
        if (idx < 0) throw IllegalArgumentException("talents CSV is missing column '$col'")
        idx
    }

    return rows.drop(1).map { row ->
        Talent(
            id = row.getOrElse(columnIndex[0]) { "" }.trim(),
            name = row.getOrElse(columnIndex[1]) { "" }.trim(),
            tier = row.getOrElse(columnIndex[2]) { "" }.trim().toIntOrNull() ?: 0,
            requires = row.getOrElse(columnIndex[3]) { "" }
                .split('|')
                .map { it.trim() }
                .filter { it.isNotEmpty() },
            description = row.getOrElse(columnIndex[4]) { "" }.trim(),
        )
    }
}

/** Second line of a list row: description, then prerequisite ids if there are any. */
fun talentDetails(talent: Talent): String =
    listOfNotNull(
        talent.description.ifEmpty { null },
        talent.requires.takeIf { it.isNotEmpty() }?.joinToString(prefix = "requires: "),
    ).joinToString(" · ")
