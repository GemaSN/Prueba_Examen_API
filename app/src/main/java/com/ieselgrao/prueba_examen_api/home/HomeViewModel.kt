package com.ieselgrao.prueba_examen_api.home

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ieselgrao.prueba_examen_api.network.Ghibli
import com.ieselgrao.prueba_examen_api.network.GhibliApiService
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface GhibliUIState {
    data class Success(val animes: List<Ghibli>) : GhibliUIState
    object Error : GhibliUIState
    object Loading : GhibliUIState
}

class HomeViewModel(
    private val apiService: GhibliApiService
) : ViewModel() {

    var ghibliUIState: GhibliUIState by mutableStateOf(GhibliUIState.Loading)
        private set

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

                GhibliUIState.Success(apiAnimes)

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
}