package com.example.gramakalyana

data class Tournament(
    var id: String = "",
    var name: String = "",
    var sportType: String = "",
    var teamA: String = "",
    var teamB: String = "",
    var schedule: String = "",
    var status: String = "upcoming",
    var score: MutableMap<String, Long> = mutableMapOf(),
    var manOfTheMatch: String = "",
    
    // Cricket specific fields
    var runsA: Int = 0,
    var wicketsA: Int = 0,
    var runsB: Int = 0,
    var wicketsB: Int = 0
)