package com.ieselgrao.prueba_examen_api.characters

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ieselgrao.prueba_examen_api.network.GhibliApiService
import com.ieselgrao.prueba_examen_api.network.Person
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface CharactersUIState {
    data class Success(val characters: List<Person>) : CharactersUIState
    object Error : CharactersUIState
    object Loading : CharactersUIState
}

class CharactersViewModel(
    private val apiService: GhibliApiService
) : ViewModel() {

    var charactersUIState: CharactersUIState by mutableStateOf(CharactersUIState.Loading)
        private set

    fun loadCharacters(filmId: String) {
        Log.i("CHARACTERS API", "=== INICIO loadCharacters ===")
        Log.i("CHARACTERS API", "Film ID recibido: $filmId")

        charactersUIState = CharactersUIState.Loading

        viewModelScope.launch {
            charactersUIState = try {
                Log.i("CHARACTERS API", "Llamando a la API de personajes...")
                val allPeople = apiService.getPeople()
                Log.i("CHARACTERS API", "API respondió con ${allPeople.size} personajes totales")

                val filmUrl = "https://ghibliapi.vercel.app/films/$filmId"
                Log.i("CHARACTERS API", "Buscando personajes para URL: $filmUrl")

                val filteredCharacters = allPeople.filter { person ->
                    person.films.contains(filmUrl)
                }

                Log.i("CHARACTERS API", "Personajes filtrados: ${filteredCharacters.size}")

                CharactersUIState.Success(filteredCharacters)

            } catch (e: IOException) {
                Log.e("CHARACTERS API", "❌ IOException: ${e.message}", e)
                CharactersUIState.Error
            } catch (e: Exception) {
                Log.e("CHARACTERS API", "❌ Exception: ${e.message}", e)
                e.printStackTrace()
                CharactersUIState.Error
            }
        }
    }
}