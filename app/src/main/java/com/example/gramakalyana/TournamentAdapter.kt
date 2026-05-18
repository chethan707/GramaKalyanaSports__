package com.example.gramakalyana

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TournamentAdapter(
    private var tournaments: List<Tournament>,
    private val onDelete: (String) -> Unit
) : RecyclerView.Adapter<TournamentAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvTName)
        val tvTeams: TextView = view.findViewById(R.id.tvTTeams)
        val tvScore: TextView = view.findViewById(R.id.tvTScore)
        val tvSport: TextView = view.findViewById(R.id.tvTSport)
        val btnScore: Button = view.findViewById(R.id.btnScore)
        val btnWatch: Button = view.findViewById(R.id.btnWatch)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tournament, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tournament = tournaments[position]
        val context = holder.itemView.context

        holder.tvName.text = tournament.name
        holder.tvTeams.text = "${tournament.teamA} vs ${tournament.teamB}"
        holder.tvSport.text = "🏏 ${tournament.sportType}"

        if (tournament.status == "LIVE") {
            holder.tvScore.visibility = View.VISIBLE
            holder.tvScore.text = "LIVE: ${tournament.teamA} ${tournament.runsA}/${tournament.wicketsA} vs ${tournament.teamB} ${tournament.runsB}/${tournament.wicketsB}"
        } else {
            holder.tvScore.visibility = View.GONE
        }

        // Open Scorer Activity on click of SCORE button
        holder.btnScore.setOnClickListener {
            val intent = Intent(context, ScorerActivity::class.java).apply {
                putExtra("tournamentId", tournament.id)
                putExtra("name", tournament.name)
                putExtra("team1", tournament.teamA)
                putExtra("team2", tournament.teamB)
            }
            context.startActivity(intent)
        }

        // Open Fan View Activity on click of WATCH button
        holder.btnWatch.setOnClickListener {
            val intent = Intent(context, FanViewActivity::class.java).apply {
                putExtra("tournamentId", tournament.id)
                putExtra("name", tournament.name)
                putExtra("team1", tournament.teamA)
                putExtra("team2", tournament.teamB)
            }
            context.startActivity(intent)
        }
        
        // Open Fan View Activity on clicking the whole item (as requested)
        holder.itemView.setOnClickListener {
            val intent = Intent(context, FanViewActivity::class.java).apply {
                putExtra("tournamentId", tournament.id)
                putExtra("name", tournament.name)
                putExtra("team1", tournament.teamA)
                putExtra("team2", tournament.teamB)
            }
            context.startActivity(intent)
        }
        
        holder.itemView.setOnLongClickListener {
            onDelete(tournament.id)
            true
        }
    }

    override fun getItemCount(): Int = tournaments.size

    fun updateData(newList: List<Tournament>) {
        tournaments = newList
        notifyDataSetChanged()
    }
}
