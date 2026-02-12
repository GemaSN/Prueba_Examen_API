package com.ieselgrao.prueba_examen_api

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.ieselgrao.prueba_examen_api.characters.PersonScreen
import com.ieselgrao.prueba_examen_api.characters.PersonViewModel
import com.ieselgrao.prueba_examen_api.data.AnimeDatabase
import com.ieselgrao.prueba_examen_api.data.OfflineAnimeScoreRepository
import com.ieselgrao.prueba_examen_api.home.HomeScreen
import com.ieselgrao.prueba_examen_api.home.HomeViewModel
import com.ieselgrao.prueba_examen_api.login.LoginScreen
import com.ieselgrao.prueba_examen_api.login.LoginViewModel
import com.ieselgrao.prueba_examen_api.network.GhibliApi
import com.ieselgrao.prueba_examen_api.ui.theme.Prueba_Examen_APITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuth.getInstance()
        val database = AnimeDatabase.getDatabase(this)
        val scoreRepository = OfflineAnimeScoreRepository(database.animeScoreDao())
        val apiService = GhibliApi.retrofitService


        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val currentBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = currentBackStackEntry?.destination?.route

            Prueba_Examen_APITheme {
                NavHost(navController = navController, startDestination = "home") {
                    composable ("login") {
                        LoginScreen(LoginViewModel(), auth, onLoginSuccess = {
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        })
                    }
                    composable ("home") {
                        Scaffold(
                            bottomBar = {
                                if (currentRoute == "home" || currentRoute == "characters") {
                                    NavigationBar {
                                        NavigationBarItem(
                                            icon = { Icon(Icons.Default.Home, contentDescription = "Animes") },
                                            label = { Text("Animes") },
                                            selected = currentRoute == "home",
                                            onClick = {
                                                navController.navigate("home") {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        )
                                        NavigationBarItem(
                                            icon = { Icon(Icons.Default.Person, contentDescription = "Personajes") },
                                            label = { Text("Personajes") },
                                            selected = currentRoute == "characters",
                                            onClick = {
                                                navController.navigate("characters") {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        ) { paddingValues ->
                            HomeScreen(HomeViewModel(apiService, scoreRepository), auth)
                        }
                    }
                    composable ("characters") {
                        Scaffold(
                            bottomBar = {
                                if (currentRoute == "home" || currentRoute == "characters") {
                                    NavigationBar {
                                        NavigationBarItem(
                                            icon = { Icon(Icons.Default.Home, contentDescription = "Animes") },
                                            label = { Text("Animes") },
                                            selected = currentRoute == "home",
                                            onClick = {
                                                navController.navigate("home") {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        )
                                        NavigationBarItem(
                                            icon = { Icon(Icons.Default.Person, contentDescription = "Personajes") },
                                            label = { Text("Personajes") },
                                            selected = currentRoute == "characters",
                                            onClick = {
                                                navController.navigate("characters") {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        ) { paddingValues ->
                            PersonScreen(PersonViewModel(apiService))
                        }
                    }
                }
            }
        }
    }
}