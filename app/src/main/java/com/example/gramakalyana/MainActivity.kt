package com.example.gramakalyana

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private val TAG = "MainActivity"

    private lateinit var etName: EditText
    private lateinit var spinnerSport: Spinner
    private lateinit var etTeamA: EditText
    private lateinit var etTeamB: EditText
    private lateinit var etSchedule: EditText
    private lateinit var btnCreate: Button
    private lateinit var rvTournaments: RecyclerView
    private lateinit var btnPlayerStats: Button
    private lateinit var chipGroupFilter: ChipGroup

    private lateinit var dbRef: DatabaseReference
    private lateinit var adapter: TournamentAdapter
    private val tournamentList = mutableListOf<Tournament>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etName = findViewById(R.id.etName)
        spinnerSport = findViewById(R.id.spinnerSport)
        etTeamA = findViewById(R.id.etTeamA)
        etTeamB = findViewById(R.id.etTeamB)
        etSchedule = findViewById(R.id.etSchedule)
        btnCreate = findViewById(R.id.btnCreate)
        rvTournaments = findViewById(R.id.rvTournaments)
        btnPlayerStats = findViewById(R.id.btnPlayerStats)
        chipGroupFilter = findViewById(R.id.chipGroupFilter)

        ArrayAdapter.createFromResource(
            this,
            R.array.sports_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerSport.adapter = adapter
        }

        adapter = TournamentAdapter(tournamentList) { id -> deleteTournament(id) }
        rvTournaments.layoutManager = LinearLayoutManager(this)
        rvTournaments.adapter = adapter

        dbRef = FirebaseDatabase.getInstance().getReference("tournaments")

        loadTournaments()

        chipGroupFilter.setOnCheckedChangeListener { _, checkedId ->
            applyFilter(checkedId)
        }

        btnCreate.setOnClickListener { createTournament() }
        btnPlayerStats.setOnClickListener {
            startActivity(Intent(this, PlayerStatsActivity::class.java))
        }
    }

    private fun createTournament() {

        val name = etName.text.toString().trim()
        val sport = spinnerSport.selectedItem.toString()
        val teamA = etTeamA.text.toString().trim()
        val teamB = etTeamB.text.toString().trim()
        val schedule = etSchedule.text.toString().trim()

        if (name.isEmpty() || teamA.isEmpty() || teamB.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val id = dbRef.push().key ?: return

        val score = mutableMapOf<String, Long>()
        score["teamA"] = 0L
        score["teamB"] = 0L

        val tournament = Tournament(
            id = id,
            name = name,
            sportType = sport,
            teamA = teamA,
            teamB = teamB,
            schedule = schedule,
            status = "upcoming",
            score = score
        )

        dbRef.child(id).setValue(tournament)
            .addOnSuccessListener {
                // Duplicate into "player_stats" node if needed, 
                // but for now, we'll ensure the player names are stored in a dedicated node for easy listing
                val playerUpdates = hashMapOf<String, Any>(
                    "players/$teamA/name" to teamA,
                    "players/$teamB/name" to teamB
                )
                FirebaseDatabase.getInstance().reference.updateChildren(playerUpdates)

                Toast.makeText(this, "Tournament Created!", Toast.LENGTH_SHORT).show()
                clearFields()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadTournaments() {
        Log.d(TAG, "Starting to load tournaments from Firebase")
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d(TAG, "onDataChange: snapshot exists? ${snapshot.exists()}, children count: ${snapshot.childrenCount}")
                tournamentList.clear()
                for (ds in snapshot.children) {
                    try {
                        val tournament = ds.getValue(Tournament::class.java)
                        if (tournament != null) {
                            tournament.id = ds.key ?: ""
                            tournamentList.add(tournament)
                            Log.d(TAG, "Added tournament: ${tournament.name}")
                        } else {
                            Log.w(TAG, "Tournament is null for key: ${ds.key}")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing tournament: ${e.message}")
                    }
                }
                adapter.updateData(ArrayList(tournamentList))
                applyFilter(chipGroupFilter.checkedChipId)
                Log.d(TAG, "Adapter updated with ${tournamentList.size} items")
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Database Error: ${error.message}")
                Toast.makeText(this@MainActivity, "Load failed: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun applyFilter(checkedId: Int) {
        val filteredList = when (checkedId) {
            R.id.chipLive -> tournamentList.filter { it.status == "LIVE" }
            else -> tournamentList
        }
        adapter.updateData(filteredList)
        
        // Add a nice animation when the list changes
        rvTournaments.scheduleLayoutAnimation()
    }

    private fun deleteTournament(id: String) {
        dbRef.child(id).removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Tournament deleted", Toast.LENGTH_SHORT).show()
            }
    }

    private fun clearFields() {
        etName.text?.clear()
        etTeamA.text?.clear()
        etTeamB.text?.clear()
        etSchedule.text?.clear()
    }
}