package com.example.gramakalyana

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class FanViewActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fan_view)

        val tvFanMatchName: TextView = findViewById(R.id.tvFanMatchName)
        val tvFanTeam1: TextView = findViewById(R.id.tvFanTeam1)
        val tvFanTeam2: TextView = findViewById(R.id.tvFanTeam2)
        val tvFanScore1: TextView = findViewById(R.id.tvFanScore1)
        val tvFanScore2: TextView = findViewById(R.id.tvFanScore2)

        val tournamentId = intent.getStringExtra("tournamentId") ?: return

        tvFanMatchName.text = intent.getStringExtra("name") ?: "Match"
        tvFanTeam1.text     = intent.getStringExtra("team1") ?: "Team 1"
        tvFanTeam2.text     = intent.getStringExtra("team2") ?: "Team 2"

        // REAL-TIME LISTENER — updates score automatically
        FirebaseDatabase.getInstance()
            .getReference("tournaments/$tournamentId")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val scoreSnap = snapshot.child("score")
                    tvFanScore1.text = scoreSnap.child("teamA")
                        .getValue(Int::class.java)?.toString() ?: "0"
                    tvFanScore2.text = scoreSnap.child("teamB")
                        .getValue(Int::class.java)?.toString() ?: "0"
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }
}
