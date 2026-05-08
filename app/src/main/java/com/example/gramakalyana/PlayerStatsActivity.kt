package com.example.gramakalyana

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class PlayerStatsActivity : AppCompatActivity() {

    private lateinit var rvStats: RecyclerView
    private val playerList = mutableListOf<PlayerStat>()
    private lateinit var adapter: PlayerStatsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player_stats)

        rvStats = findViewById(R.id.rvPlayerStats)
        rvStats.layoutManager = LinearLayoutManager(this)
        adapter = PlayerStatsAdapter(playerList)
        rvStats.adapter = adapter

        loadAllTournaments()
    }

    private fun loadAllTournaments() {
        FirebaseDatabase.getInstance().getReference("tournaments")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val playerStatsMap = mutableMapOf<String, PlayerStat>()

                    for (ds in snapshot.children) {
                        val tournament = ds.getValue(Tournament::class.java) ?: continue
                        val mom = tournament.manOfTheMatch
                        if (mom.isNotEmpty()) {
                            val stat = playerStatsMap.getOrPut(mom) {
                                PlayerStat(name = mom, momCount = 0, tournaments = mutableListOf())
                            }
                            stat.momCount++
                            stat.tournaments.add(tournament.name)
                        }
                    }

                    playerList.clear()
                    // Sort by MOM count descending for leaderboard
                    playerList.addAll(playerStatsMap.values.sortedByDescending { it.momCount })
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }
}

data class PlayerStat(
    val name: String = "",
    var momCount: Int = 0,
    val tournaments: MutableList<String> = mutableListOf()
)
