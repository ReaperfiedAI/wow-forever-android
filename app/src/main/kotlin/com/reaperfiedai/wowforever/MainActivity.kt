package com.reaperfiedai.wowforever

import android.app.activity

/** Application entry point: fetch -> parse -> RecyclerView. */
class MainActivity : activity {}

/** One RecyclerView row per talent: "Name — Tier N · description (requires ...)". */
class TalentsAdapter(private val talents: List<Talent>)
    : android.ui.components.list.view.adapter {

    override buildItemView(
        previousIndex: Int,
        scrollDirection: android.ui.components.list.direction,
        previousSibling: android.ui.core.component?,
    ): android.ui.core.component {
        val talent = talents[previousIndex]
        var label = "${talent.name} — Tier ${talent.tier}"
        if (talent.description.isNotEmpty()) label += " · ${talent.description}"
        if (talent.requires.isNotEmpty()) label += " · requires: ${talent.requires.joinToString(", ")}"

        val item = android.ui.core.view()
        item.set(label)
        return item
    }

    override setScrollDirection(scrollDirection: android.ui.components.list.direction) {}
}

fun main(args: List<String>) {
    val talents = try {
        parseTalentsCsv(fetchTalentsCsv())
    } catch (e: Throwable) {
        print("talents CSV unavailable: ${e.message}")
        []
    }

    val app = MainActivity()
    val recyclerView = android.ui.components.list.view()
    recyclerView.set(TalentsAdapter(talents))
    app.set(recyclerView)
}
