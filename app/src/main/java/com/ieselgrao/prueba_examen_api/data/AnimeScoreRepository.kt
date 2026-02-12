package com.ieselgrao.prueba_examen_api.data

import kotlinx.coroutines.flow.Flow

interface AnimeScoreRepository {

    fun getAllScoresStream(): Flow<List<AnimeScore>>
    suspend fun getScoreById(id: String): AnimeScore?
    suspend fun insertScore(animeScore: AnimeScore)
    suspend fun deleteScore(animeScore: AnimeScore)
}