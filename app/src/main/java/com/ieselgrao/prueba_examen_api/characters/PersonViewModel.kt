package com.ieselgrao.prueba_examen_api.characters

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ieselgrao.prueba_examen_api.network.Ghibli
import com.ieselgrao.prueba_examen_api.network.Person
import com.ieselgrao.prueba_examen_api.network.GhibliApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface PersonUIState {
    data class Success(val people: List<PersonWithFilmTitles>) : PersonUIState
    object Error : PersonUIState
    object Loading : PersonUIState
}

data class PersonWithFilmTitles(
    val person: Person,
    val filmTitles: List<String>
)

class PersonViewModel(
    private val apiService: GhibliApiService
) : ViewModel() {

    var personUIState: PersonUIState by mutableStateOf(PersonUIState.Loading)
        private set

    private var allPeopleWithTitles: List<PersonWithFilmTitles> = emptyList()
    private var filmsMap: Map<String, String> = emptyMap()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        personUIState = PersonUIState.Loading

        viewModelScope.launch {
            personUIState = try {
                Log.i("PEOPLE API", "Cargando películas y personas...")

                val films = apiService.getAnimes()
                filmsMap = films.associate { film ->
                    film.id to film.title
                }
                Log.i("PEOPLE API", "Cargadas ${films.size} películas")

                val people = apiService.getPeople()
                Log.i("PEOPLE API", "Cargadas ${people.size} personas")

                val peopleWithTitles = people.map { person ->
                    val filmTitles = person.films.mapNotNull { filmUrl ->
                        val filmId = filmUrl.substringAfterLast("/")
                        filmsMap[filmId]
                    }
                    PersonWithFilmTitles(person, filmTitles)
                }

                allPeopleWithTitles = peopleWithTitles

                val filteredPeople = filterPeople(peopleWithTitles, _searchQuery.value)

                PersonUIState.Success(filteredPeople)

            } catch (e: IOException) {
                Log.e("PEOPLE API", "IOException: ${e.message}")
                PersonUIState.Error
            } catch (e: Exception) {
                Log.e("PEOPLE API", "Exception: ${e.message}")
                e.printStackTrace()
                PersonUIState.Error
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query

        if (allPeopleWithTitles.isNotEmpty()) {
            val filteredPeople = filterPeople(allPeopleWithTitles, query)
            personUIState = PersonUIState.Success(filteredPeople)
        }
    }

    private fun filterPeople(
        peopleWithTitles: List<PersonWithFilmTitles>,
        query: String
    ): List<PersonWithFilmTitles> {
        if (query.isBlank()) {
            return peopleWithTitles
        }

        return peopleWithTitles.filter { personWithTitles ->
            val nameMatches = personWithTitles.person.name.contains(query, ignoreCase = true)
            val filmMatches = personWithTitles.filmTitles.any { title ->
                title.contains(query, ignoreCase = true)
            }
            nameMatches || filmMatches
        }
    }
}