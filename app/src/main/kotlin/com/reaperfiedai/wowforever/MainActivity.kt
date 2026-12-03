package com.reaperfiedai.wowforever

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.concurrent.thread

/** Application entry point: fetch -> parse -> RecyclerView. */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            // Keeps rows clear of the status and navigation bars.
            fitsSystemWindows = true
        }
        setContentView(recyclerView)
        loadTalents(recyclerView)
    }

    /** Network I/O is not allowed on the main thread, so fetch in the background. */
    private fun loadTalents(recyclerView: RecyclerView) {
        thread {
            val result = runCatching { parseTalentsCsv(fetchTalentsCsv()) }
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                result
                    .onSuccess { recyclerView.adapter = TalentsAdapter(it) }
                    .onFailure {
                        Toast.makeText(
                            this,
                            "Talents unavailable: ${it.message}",
                            Toast.LENGTH_LONG,
                        ).show()
                    }
            }
        }
    }
}

/** One two-line row per talent: "Name — Tier N" over description and prerequisites. */
class TalentsAdapter(private val talents: List<Talent>) :
    RecyclerView.Adapter<TalentsAdapter.TalentViewHolder>() {

    class TalentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(android.R.id.text1)
        val details: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TalentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return TalentViewHolder(view)
    }

    override fun onBindViewHolder(holder: TalentViewHolder, position: Int) {
        val talent = talents[position]
        holder.title.text = "${talent.name} — Tier ${talent.tier}"
        holder.details.text = talentDetails(talent)
    }

    override fun getItemCount(): Int = talents.size
}
