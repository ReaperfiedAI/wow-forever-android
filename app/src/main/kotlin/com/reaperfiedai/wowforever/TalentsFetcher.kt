package com.reaperfiedai.wowforever

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Default talents table: the sample CSV from this very repo, fetched at runtime. */
private const val DEFAULT_TALENTS_CSV_URL =
    "https://raw.githubusercontent.com/ReaperfiedAI/wow-forever-android/main/data/talents-sample.csv"

private const val TIMEOUT_MS = 10_000

/** Fetches raw CSV text over the network. Blocks, so call it off the main thread. */
fun fetchTalentsCsv(csvUrl: String = DEFAULT_TALENTS_CSV_URL): String {
    val connection = URL(csvUrl).openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        val code = connection.responseCode
        if (code != HttpURLConnection.HTTP_OK) {
            throw IOException("talents CSV fetch failed: HTTP $code for $csvUrl")
        }
        return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    } finally {
        connection.disconnect()
    }
}
