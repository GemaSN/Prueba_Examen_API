package com.ieselgrao.prueba_examen_api

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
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
            Prueba_Examen_APITheme {
                NavHost(navController = navController, startDestination = "home") {
                    composable ("login") {
                        LoginScreen(LoginViewModel(), auth, onLoginSuccess = {
                            navController.navigate("home")
                        })
                    }
                    composable ("home") {
                        HomeScreen(HomeViewModel(apiService, scoreRepository), auth)
                    }
                }
            }
        }
    }
}