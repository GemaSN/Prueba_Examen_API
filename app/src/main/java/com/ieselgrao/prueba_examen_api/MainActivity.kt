package com.ieselgrao.prueba_examen_api

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.ieselgrao.prueba_examen_api.characters.CharactersScreen
import com.ieselgrao.prueba_examen_api.characters.CharactersViewModel
import com.ieselgrao.prueba_examen_api.data.AnimeDatabase
import com.ieselgrao.prueba_examen_api.data.OfflineAnimeScoreRepository
import com.ieselgrao.prueba_examen_api.home.HomeScreen
import com.ieselgrao.prueba_examen_api.home.HomeViewModel
import com.ieselgrao.prueba_examen_api.login.LoginScreen
import com.ieselgrao.prueba_examen_api.login.LoginViewModel
import com.ieselgrao.prueba_examen_api.network.GhibliApi
import com.ieselgrao.prueba_examen_api.network.GhibliApiService
import com.ieselgrao.prueba_examen_api.ui.theme.Prueba_Examen_APITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /**
         * Inicializamos:
         * - Firebase Auth para autenticación
         * - Room Database para persistencia local
         * - Retrofit API Service para consumo de la API Jikan
         * - Navegacion entre Login y Home
         */
        val auth = FirebaseAuth.getInstance()
        val database = AnimeDatabase.getDatabase(this)
        val scoreRepository = OfflineAnimeScoreRepository(database.animeScoreDao())
        val apiService = GhibliApi.retrofitService

        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            Prueba_Examen_APITheme {
                NavHost(navController = navController, startDestination = "home") { // Parametro para la navegación
                    composable("login") {
                        LoginScreen(
                            // Le pasamos la utenticación y nuestro ViewModel
                            LoginViewModel(),
                            auth,
                            onLoginSuccess = {
                                navController.navigate("home")
                            }
                        )
                    }
                    composable("home") {
                        HomeScreen(
                            // Le pasamos el auth unicamente para identificar quien está conectado en el momento
                            HomeViewModel(apiService, scoreRepository),
                            auth,
                            // Esto sirve para sacar los personajes de una pelicula
                            onNavigateToCharacters = { filmId, filmTitle ->
                                navController.navigate("characters/$filmId/$filmTitle")
                            }
                        )
                    }
                    composable(
                        route = "characters/{filmId}/{filmTitle}",
                        arguments = listOf(
                            navArgument("filmId") { type = NavType.StringType },
                            navArgument("filmTitle") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val filmId = backStackEntry.arguments?.getString("filmId") ?: ""
                        val filmTitle = backStackEntry.arguments?.getString("filmTitle") ?: ""

                        // Usar viewModel con Factory para mantener el estado
                        val viewModel: CharactersViewModel = viewModel(
                            factory = CharactersViewModelFactory(apiService)
                        )

                        CharactersScreen(
                            filmId = filmId,
                            filmTitle = filmTitle,
                            charactersViewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

// Factory para crear el CharactersViewModel con dependencias
class CharactersViewModelFactory(
    private val apiService: GhibliApiService
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CharactersViewModel::class.java)) {
            return CharactersViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}