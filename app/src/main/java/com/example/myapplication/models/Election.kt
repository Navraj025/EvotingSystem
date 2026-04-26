package com.example.myapplication.models

data class Election(
    val id: String,
    val title: String,
    val description: String,
    val candidates: List<Candidate>,
    val isActive: Boolean = true
)
