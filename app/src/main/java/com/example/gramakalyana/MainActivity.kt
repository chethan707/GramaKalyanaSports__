package com.example.gramakalyana

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup

class MainActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var spinnerSport: Spinner
    private lateinit var etTeamA: EditText
    private lateinit var etTeamB: EditText
    private lateinit var etSchedule: EditText
    private lateinit var btnCreate: Button
    private lateinit var rvTournaments: RecyclerView
    private lateinit var btnPlayerStats: Button
    private lateinit var chipGroupFilter: ChipGroup

    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: TournamentAdapter
    private var allTournaments = listOf<Tournament>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize UI
        etName = findViewById(R.id.etName)
        spinnerSport = findViewById(R.id.spinnerSport)
        etTeamA = findViewById(R.id.etTeamA)
        etTeamB = findViewById(R.id.etTeamB)
        etSchedule = findViewById(R.id.etSchedule)
        btnCreate = findViewById(R.id.btnCreate)
        rvTournaments = findViewById(R.id.rvTournaments)
        btnPlayerStats = findViewById(R.id.btnPlayerStats)
        chipGroupFilter = findViewById(R.id.chipGroupFilter)

        // Setup Spinner
        ArrayAdapter.createFromResource(
            this,
            R.array.sports_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerSport.adapter = adapter
        }

        // Setup RecyclerView
        adapter = TournamentAdapter(listOf()) { id -> viewModel.deleteTournament(id) }
        rvTournaments.layoutManager = LinearLayoutManager(this)
        rvTournaments.adapter = adapter
        rvTournaments.isNestedScrollingEnabled = false

        // Initialize ViewModel
        viewModel = ViewModelProvider(this).get(MainViewModel::class.java)

        // Observe Tournament List
        viewModel.tournaments.observe(this) { list ->
            allTournaments = list
            applyFilter(chipGroupFilter.checkedChipId)
        }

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

        if (name.isEmpty() || teamA.isEmpty() || teamB.isEmpty() || schedule.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val tournament = Tournament(
            name = name,
            sportType = sport,
            teamA = teamA,
            teamB = teamB,
            schedule = schedule,
            status = "upcoming"
        )

        viewModel.createTournament(tournament) { success, error ->
            if (success) {
                Toast.makeText(this, "Tournament Created Successfully", Toast.LENGTH_SHORT).show()
                clearFields()
                chipGroupFilter.check(R.id.chipAll)
            } else {
                Toast.makeText(this, "Error: $error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun applyFilter(checkedId: Int) {
        val filteredList = when (checkedId) {
            R.id.chipLive -> allTournaments.filter { it.status == "LIVE" }
            else -> allTournaments
        }
        adapter.updateData(filteredList)
    }

    private fun clearFields() {
        etName.text?.clear()
        etTeamA.text?.clear()
        etTeamB.text?.clear()
        etSchedule.text?.clear()
    }
}