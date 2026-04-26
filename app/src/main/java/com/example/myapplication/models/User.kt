package com.example.myapplication.models

data class User(
    val username: String,
    val password: String,
    val isAdmin: Boolean = false
)
