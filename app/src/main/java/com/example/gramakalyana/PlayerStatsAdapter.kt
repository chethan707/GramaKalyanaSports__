package com.example.gramakalyana

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlayerStatsAdapter(private val statsList: List<PlayerStat>) :
    RecyclerView.Adapter<PlayerStatsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvRank: TextView = view.findViewById(R.id.tvRank)
        val tvPlayerName: TextView = view.findViewById(R.id.tvPlayerName)
        val tvTournaments: TextView = view.findViewById(R.id.tvTournaments)
        val tvMomCount: TextView = view.findViewById(R.id.tvMomCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_player_stat, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stat = statsList[position]
        holder.tvRank.text = (position + 1).toString()
        holder.tvPlayerName.text = stat.name
        holder.tvMomCount.text = stat.momCount.toString()
        holder.tvTournaments.text = "Events: ${stat.tournaments.joinToString(", ")}"
    }

    override fun getItemCount(): Int = statsList.size
}
