package com.ieselgrao.prueba_examen_api.home

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ieselgrao.prueba_examen_api.data.AnimeScore
import com.ieselgrao.prueba_examen_api.data.AnimeScoreRepository
import com.ieselgrao.prueba_examen_api.network.Ghibli
import com.ieselgrao.prueba_examen_api.network.GhibliApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface GhibliUIState {
    data class Success(val animes: List<GhibliWhithScore>) : GhibliUIState
    object Error : GhibliUIState
    object Loading : GhibliUIState
}

data class GhibliWhithScore (
    val ghibli: Ghibli,
    val personalScore: String = ""
)

class HomeViewModel(
    private val apiService: GhibliApiService,
    private val scoreRepository: AnimeScoreRepository
) : ViewModel(){

    var ghibliUIState: GhibliUIState by mutableStateOf(GhibliUIState.Loading)
        private set

    private var allAnimes: List<GhibliWhithScore> = emptyList()

    private val _showOnlyScored = MutableStateFlow(false)

    val showOnlyScored: StateFlow<Boolean> = _showOnlyScored.asStateFlow()

    init {
        loadGhibli()
    }
    fun loadGhibli() {
            ghibliUIState = GhibliUIState.Loading

            viewModelScope.launch {
                ghibliUIState = try {
                    Log.i("ANIME API", "Llamando a la API...")
                    val apiAnimes = apiService.getAnimes()
                    Log.i("ANIME API", "API respondió con ${apiAnimes.size} animes")

                    val animesWithScores = apiAnimes.map { ghibli ->
                        val score = scoreRepository.getScoreById(ghibli.id)
                        GhibliWhithScore(
                            ghibli = ghibli,
                            personalScore = score?.score?.toString() ?: ""
                        )
                    }

                    allAnimes = animesWithScores

                    val filteredAnimes = if (_showOnlyScored.value) {
                        animesWithScores.filter { it.personalScore.isNotEmpty() }
                    } else {
                        animesWithScores
                    }

                    GhibliUIState.Success(filteredAnimes)

                } catch (e: IOException) {
                    Log.e("ANIME API", "IOException: ${e.message}")
                    GhibliUIState.Error
                } catch (e: Exception) {
                    Log.e("ANIME API", "Exception: ${e.message}")
                    e.printStackTrace()
                    GhibliUIState.Error
                }
            }
        }

        fun savePersonalScore(id: String, score: String) {
            viewModelScope.launch {
                try {
                    val scoreValue = score.toDoubleOrNull() ?: return@launch

                    if (scoreValue !in 0.0..10.0) return@launch

                    scoreRepository.insertScore(
                        AnimeScore(id = id, score = scoreValue)
                    )

                    loadGhibli()

                } catch (e: Exception) {
                    Log.e("GHIBLI API", "Error guardando score: ${e.message}")
                }
            }
        }

    fun toggleFilter() {
        _showOnlyScored.value = !_showOnlyScored.value

        ghibliUIState = if (allAnimes.isNotEmpty()) {
            val filteredAnimes = if (_showOnlyScored.value) {
                allAnimes.filter { it.personalScore.isNotEmpty() }
            } else {
                allAnimes
            }
            GhibliUIState.Success(filteredAnimes)
        } else {
            ghibliUIState
        }
    }


}