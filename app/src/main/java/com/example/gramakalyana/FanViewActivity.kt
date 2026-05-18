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
        tvFanTeam1.text     = intent.getStringExtra("team1") ?: "Team A"
        tvFanTeam2.text     = intent.getStringExtra("team2") ?: "Team B"

        // REAL-TIME LISTENER
        FirebaseDatabase.getInstance()
            .getReference("tournaments/$tournamentId")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val tournament = snapshot.getValue(Tournament::class.java)
                    if (tournament != null) {
                        tvFanScore1.text = "${tournament.runsA}/${tournament.wicketsA}"
                        tvFanScore2.text = "${tournament.runsB}/${tournament.wicketsB}"
                        
                        // Shrink text size if it's long
                        if (tvFanScore1.text.length > 3) tvFanScore1.textSize = 64f
                        if (tvFanScore2.text.length > 3) tvFanScore2.textSize = 64f
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }
}
