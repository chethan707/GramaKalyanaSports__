package com.example.gramakalyana

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.TextView
import com.google.firebase.database.*

class ScorerActivity : AppCompatActivity() {

    private lateinit var db: DatabaseReference
    private var score1 = 0
    private var score2 = 0
    private var tournamentId = ""
    private var team1Name = ""
    private var team2Name = ""
    private var matchName = ""

    // UI Elements
    private lateinit var tvTeam1Name: TextView
    private lateinit var tvTeam2Name: TextView
    private lateinit var tvMatchName: TextView
    private lateinit var tvScore1: TextView
    private lateinit var tvScore2: TextView
    private lateinit var btnPlus1: Button
    private lateinit var btnMinus1: Button
    private lateinit var btnPlus2: Button
    private lateinit var btnMinus2: Button
    private lateinit var btnShare: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scorer)

        // Initialize UI elements
        tvTeam1Name = findViewById(R.id.tvTeam1Name)
        tvTeam2Name = findViewById(R.id.tvTeam2Name)
        tvMatchName = findViewById(R.id.tvMatchName)
        tvScore1 = findViewById(R.id.tvScore1)
        tvScore2 = findViewById(R.id.tvScore2)
        btnPlus1 = findViewById(R.id.btnPlus1)
        btnMinus1 = findViewById(R.id.btnMinus1)
        btnPlus2 = findViewById(R.id.btnPlus2)
        btnMinus2 = findViewById(R.id.btnMinus2)
        btnShare = findViewById(R.id.btnShare)

        // Get data from Intent
        tournamentId = intent.getStringExtra("tournamentId") ?: ""
        team1Name = intent.getStringExtra("team1") ?: "Team 1"
        team2Name = intent.getStringExtra("team2") ?: "Team 2"
        matchName = intent.getStringExtra("name") ?: "Match"

        tvTeam1Name.text = team1Name
        tvTeam2Name.text = team2Name
        tvMatchName.text = matchName

        db = FirebaseDatabase.getInstance()
            .getReference("tournaments/$tournamentId")

        // Load current scores
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Using "score/teamA" and "score/teamB" to match MainActivity creation logic
                score1 = snapshot.child("score").child("teamA").getValue(Int::class.java) ?: 0
                score2 = snapshot.child("score").child("teamB").getValue(Int::class.java) ?: 0
                tvScore1.text = score1.toString()
                tvScore2.text = score2.toString()
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Buttons
        btnPlus1.setOnClickListener { updateScore(1, +1) }
        btnMinus1.setOnClickListener { updateScore(1, -1) }
        btnPlus2.setOnClickListener { updateScore(2, +1) }
        btnMinus2.setOnClickListener { updateScore(2, -1) }

        btnShare.setOnClickListener { shareScore() }
    }

    private fun updateScore(team: Int, delta: Int) {
        val field = if (team == 1) "teamA" else "teamB"
        val current = if (team == 1) score1 else score2
        val newVal = (current + delta).coerceAtLeast(0)
        
        val updates = hashMapOf<String, Any>(
            "score/$field" to newVal,
            "status" to "LIVE"
        )
        db.updateChildren(updates)

        // NEW: Also update the "live_scores" duplicate node for faster global access
        val liveUpdates = hashMapOf<String, Any>(
            "live_scores/$tournamentId/scoreA" to (if (team == 1) newVal else score1),
            "live_scores/$tournamentId/scoreB" to (if (team == 2) newVal else score2),
            "live_scores/$tournamentId/matchName" to matchName,
            "live_scores/$tournamentId/teamA" to team1Name,
            "live_scores/$tournamentId/teamB" to team2Name,
            "live_scores/$tournamentId/status" to "LIVE"
        )
        FirebaseDatabase.getInstance().reference.updateChildren(liveUpdates)
    }

    private fun shareScore() {
        val text = "🏆 $matchName\n" +
                "$team1Name : $score1\n" +
                "$team2Name : $score2\n" +
                "via Grama-Kalyana Sports App 🏐"
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(intent, "Share Score"))
    }
}