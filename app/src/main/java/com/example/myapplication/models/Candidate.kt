package com.example.myapplication.models

data class Candidate(
    val id: String,
    val name: String,
    val party: String,
    val voteCount: Int = 0
)
