package com.example.gramakalyana

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.*

class MainViewModel : ViewModel() {

    private val _tournaments = MutableLiveData<List<Tournament>>()
    val tournaments: LiveData<List<Tournament>> get() = _tournaments

    private val dbRef = FirebaseDatabase.getInstance().getReference("tournaments")

    init {
        loadTournaments()
    }

    private fun loadTournaments() {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Tournament>()
                for (ds in snapshot.children) {
                    val tournament = ds.getValue(Tournament::class.java)
                    if (tournament != null) {
                        tournament.id = ds.key ?: ""
                        list.add(tournament)
                    }
                }
                _tournaments.value = list.reversed()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun createTournament(tournament: Tournament, onComplete: (Boolean, String?) -> Unit) {
        val id = dbRef.push().key ?: return
        tournament.id = id
        dbRef.child(id).setValue(tournament)
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { onComplete(false, it.message) }
    }

    fun deleteTournament(id: String) {
        dbRef.child(id).removeValue()
    }
}
