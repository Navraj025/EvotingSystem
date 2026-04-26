package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import com.example.myapplication.models.Candidate
import com.example.myapplication.models.Election
import com.example.myapplication.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VotingViewModel : ViewModel() {
    private val _elections = MutableStateFlow<List<Election>>(emptyList())
    val elections: StateFlow<List<Election>> = _elections.asStateFlow()

    private val _users = MutableStateFlow<List<User>>(listOf(
        User("admin", "admin", true)
    ))
    val users: StateFlow<List<User>> = _users.asStateFlow()

    init {
        // Sample data
        _elections.value = listOf(
            Election(
                id = "1",
                title = "Student Council President",
                description = "Vote for the next student council president.",
                candidates = listOf(
                    Candidate("1", "Alice Johnson", "Tech Party"),
                    Candidate("2", "Bob Smith", "Innovators Party"),
                    Candidate("3", "Charlie Brown", "Creative Guild")
                )
            ),
            Election(
                id = "2",
                title = "Class Representative",
                description = "Choose your representative for Section A.",
                candidates = listOf(
                    Candidate("4", "David Wilson", "Unity"),
                    Candidate("5", "Eve Davis", "Progress")
                )
            )
        )
    }

    private val _votedElections = MutableStateFlow<Set<String>>(emptySet())
    val votedElections: StateFlow<Set<String>> = _votedElections.asStateFlow()

    fun vote(electionId: String, candidateId: String) {
        if (_votedElections.value.contains(electionId)) return

        val updatedElections = _elections.value.map { election ->
            if (election.id == electionId) {
                val updatedCandidates = election.candidates.map { candidate ->
                    if (candidate.id == candidateId) {
                        candidate.copy(voteCount = candidate.voteCount + 1)
                    } else {
                        candidate
                    }
                }
                election.copy(candidates = updatedCandidates)
            } else {
                election
            }
        }
        _elections.value = updatedElections
        _votedElections.value = _votedElections.value + electionId
    }

    fun addElection(title: String, description: String) {
        val newElection = Election(
            id = (System.currentTimeMillis()).toString(),
            title = title,
            description = description,
            candidates = emptyList()
        )
        _elections.value = _elections.value + newElection
    }

    fun addCandidate(electionId: String, name: String, party: String) {
        val updatedElections = _elections.value.map { election ->
            if (election.id == electionId) {
                val newCandidate = Candidate(
                    id = (System.currentTimeMillis()).toString(),
                    name = name,
                    party = party
                )
                election.copy(candidates = election.candidates + newCandidate)
            } else {
                election
            }
        }
        _elections.value = updatedElections
    }

    fun deleteElection(electionId: String) {
        _elections.value = _elections.value.filter { it.id != electionId }
    }

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun signUp(username: String, password: String): Boolean {
        if (_users.value.any { it.username == username }) return false
        _users.value = _users.value + User(username, password)
        return true
    }

    fun login(username: String, password: String): User? {
        val user = _users.value.find { it.username == username && it.password == password }
        _currentUser.value = user
        return user
    }

    fun logout() {
        _currentUser.value = null
    }
}
