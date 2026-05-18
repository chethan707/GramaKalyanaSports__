package com.example.gramakalyana

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class ScorerActivity : AppCompatActivity() {

    private lateinit var db: DatabaseReference
    private var runsA = 0
    private var wicketsA = 0
    private var runsB = 0
    private var wicketsB = 0
    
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
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scorer)

        // Initialize UI elements
        tvTeam1Name = findViewById(R.id.tvTeam1Name)
        tvTeam2Name = findViewById(R.id.tvTeam2Name)
        tvMatchName = findViewById(R.id.tvMatchName)
        tvScore1 = findViewById(R.id.tvScore1)
        tvScore2 = findViewById(R.id.tvScore2)

        // Get data from Intent
        tournamentId = intent.getStringExtra("tournamentId") ?: ""
        team1Name = intent.getStringExtra("team1") ?: "Team A"
        team2Name = intent.getStringExtra("team2") ?: "Team B"
        matchName = intent.getStringExtra("name") ?: "Match"

        tvTeam1Name.text = team1Name
        tvTeam2Name.text = team2Name
        tvMatchName.text = matchName

        db = FirebaseDatabase.getInstance().getReference("tournaments/$tournamentId")

        // Load current scores
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tournament = snapshot.getValue(Tournament::class.java)
                if (tournament != null) {
                    runsA = tournament.runsA
                    wicketsA = tournament.wicketsA
                    runsB = tournament.runsB
                    wicketsB = tournament.wicketsB
                    
                    tvScore1.text = "$runsA/$wicketsA"
                    tvScore2.text = "$runsB/$wicketsB"
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Team A Buttons
        findViewById<Button>(R.id.btnPlus1A).setOnClickListener { updateCricketScore("A", 1, 0) }
        findViewById<Button>(R.id.btnPlus4A).setOnClickListener { updateCricketScore("A", 4, 0) }
        findViewById<Button>(R.id.btnPlus6A).setOnClickListener { updateCricketScore("A", 6, 0) }
        findViewById<Button>(R.id.btnWicketA).setOnClickListener { updateCricketScore("A", 0, 1) }
        findViewById<Button>(R.id.btnMinusA).setOnClickListener { updateCricketScore("A", -1, 0) }
        findViewById<Button>(R.id.btnUndoWicketA).setOnClickListener { 
            if (wicketsA > 0) {
                updateCricketScore("A", 0, -1)
                Toast.makeText(this, "Wicket Removed for $team1Name", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "No wickets to undo", Toast.LENGTH_SHORT).show()
            }
        }

        // Team B Buttons
        findViewById<Button>(R.id.btnPlus1B).setOnClickListener { updateCricketScore("B", 1, 0) }
        findViewById<Button>(R.id.btnPlus4B).setOnClickListener { updateCricketScore("B", 4, 0) }
        findViewById<Button>(R.id.btnPlus6B).setOnClickListener { updateCricketScore("B", 6, 0) }
        findViewById<Button>(R.id.btnWicketB).setOnClickListener { updateCricketScore("B", 0, 1) }
        findViewById<Button>(R.id.btnMinusB).setOnClickListener { updateCricketScore("B", -1, 0) }
        findViewById<Button>(R.id.btnUndoWicketB).setOnClickListener {
            if (wicketsB > 0) {
                updateCricketScore("B", 0, -1)
                Toast.makeText(this, "Wicket Removed for $team2Name", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "No wickets to undo", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnShare).setOnClickListener { shareScore() }
    }

    private fun updateCricketScore(team: String, runDelta: Int, wicketDelta: Int) {
        val updates = hashMapOf<String, Any>()
        if (team == "A") {
            updates["runsA"] = (runsA + runDelta).coerceAtLeast(0)
            updates["wicketsA"] = (wicketsA + wicketDelta).coerceAtLeast(0)
        } else {
            updates["runsB"] = (runsB + runDelta).coerceAtLeast(0)
            updates["wicketsB"] = (wicketsB + wicketDelta).coerceAtLeast(0)
        }
        updates["status"] = "LIVE"
        
        db.updateChildren(updates)
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update score: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun shareScore() {
        val text = "🏆 $matchName\n\n" +
                "$team1Name: $runsA/$wicketsA\n" +
                "$team2Name: $runsB/$wicketsB\n\n" +
                "Status: LIVE\n" +
                "Check live updates on Grama-Kalyana Sports App! 🏏"

        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(intent, "Share Score"))
    }
}