package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.screens.AdminDashboardScreen
import com.example.myapplication.ui.screens.ElectionDetailScreen
import com.example.myapplication.ui.screens.ElectionListScreen
import com.example.myapplication.ui.screens.LoginScreen
import com.example.myapplication.ui.screens.ProfileScreen
import com.example.myapplication.ui.screens.SignUpScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.viewmodel.VotingViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                VotingApp()
            }
        }
    }
}

@Composable
fun VotingApp(viewModel: VotingViewModel = viewModel()) {
    val navController = rememberNavController()
    val elections by viewModel.elections.collectAsState()
    val votedElections by viewModel.votedElections.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    NavHost(
        navController = navController, 
        startDestination = "login",
        enterTransition = { fadeIn(animationSpec = tween(400)) + slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(400)) },
        exitTransition = { fadeOut(animationSpec = tween(400)) + slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(400)) },
        popEnterTransition = { fadeIn(animationSpec = tween(400)) + slideInHorizontally(initialOffsetX = { -1000 }, animationSpec = tween(400)) },
        popExitTransition = { fadeOut(animationSpec = tween(400)) + slideOutHorizontally(targetOffsetX = { 1000 }, animationSpec = tween(400)) }
    ) {
        composable("login") {
            LoginScreen(
                onLogin = { user, pass -> viewModel.login(user, pass) != null },
                onLoginSuccess = { username ->
                    if (username.lowercase() == "admin") {
                        navController.navigate("adminDashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        navController.navigate("electionList") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                onSignUpClick = {
                    navController.navigate("signUp")
                }
            )
        }
        composable("signUp") {
            SignUpScreen(
                onSignUpSuccess = { user, pass ->
                    val success = viewModel.signUp(user, pass)
                    if (success) {
                        navController.navigate("login") {
                            popUpTo("signUp") { inclusive = true }
                        }
                    }
                    success
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("adminDashboard") {
            AdminDashboardScreen(
                elections = elections,
                onAddElection = { title, desc -> viewModel.addElection(title, desc) },
                onAddCandidate = { eid, name, party -> viewModel.addCandidate(eid, name, party) },
                onDeleteElection = { eid -> viewModel.deleteElection(eid) },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("adminDashboard") { inclusive = true }
                    }
                }
            )
        }
        composable("electionList") {
            ElectionListScreen(
                elections = elections,
                onElectionClick = { election ->
                    navController.navigate("electionDetail/${election.id}")
                },
                onProfileClick = {
                    navController.navigate("profile")
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("electionList") { inclusive = true }
                    }
                }
            )
        }
        composable("profile") {
            ProfileScreen(
                user = currentUser,
                votedCount = votedElections.size,
                onBack = { navController.popBackStack() },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("electionList") { inclusive = true }
                    }
                }
            )
        }
        composable(
            "electionDetail/{electionId}",
            arguments = listOf(navArgument("electionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val electionId = backStackEntry.arguments?.getString("electionId")
            val election = elections.find { it.id == electionId }
            
            election?.let {
                ElectionDetailScreen(
                    election = it,
                    hasVoted = votedElections.contains(it.id),
                    onVote = { candidateId ->
                        viewModel.vote(it.id, candidateId)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
