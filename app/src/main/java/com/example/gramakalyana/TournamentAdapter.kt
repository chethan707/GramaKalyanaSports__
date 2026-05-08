package com.example.gramakalyana

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TournamentAdapter(
    private var tournaments: MutableList<Tournament>,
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
        holder.tvSport.text = tournament.sportType

        if (tournament.status == "LIVE") {
            holder.tvScore.visibility = View.VISIBLE
            val scoreA = tournament.score["teamA"] ?: 0L
            val scoreB = tournament.score["teamB"] ?: 0L
            holder.tvScore.text = "LIVE: $scoreA - $scoreB"
        } else {
            holder.tvScore.visibility = View.GONE
        }

        holder.btnScore.setOnClickListener {
            val intent = Intent(context, ScorerActivity::class.java)
            intent.putExtra("tournamentId", tournament.id)
            intent.putExtra("name", tournament.name)
            intent.putExtra("team1", tournament.teamA)
            intent.putExtra("team2", tournament.teamB)
            context.startActivity(intent)
        }

        holder.btnWatch.setOnClickListener {
            val intent = Intent(context, FanViewActivity::class.java)
            intent.putExtra("tournamentId", tournament.id)
            intent.putExtra("name", tournament.name)
            intent.putExtra("team1", tournament.teamA)
            intent.putExtra("team2", tournament.teamB)
            context.startActivity(intent)
        }
        
        holder.itemView.setOnLongClickListener {
            onDelete(tournament.id)
            true
        }
    }

    override fun getItemCount(): Int = tournaments.size

    fun updateData(newList: List<Tournament>) {
        tournaments = newList.toMutableList()
        notifyDataSetChanged()
    }
}
