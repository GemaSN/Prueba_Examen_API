package com.ieselgrao.prueba_examen_api.data

import kotlinx.coroutines.flow.Flow

class OfflineAnimeScoreRepository(private val animeScoreDao: AnimeScoreDao) : AnimeScoreRepository {

    override fun getAllScoresStream(): Flow<List<AnimeScore>> =
        animeScoreDao.getAllScores()

    override suspend fun getScoreById(id: String): AnimeScore? =
        animeScoreDao.getScoreById(id)

    override suspend fun insertScore(animeScore: AnimeScore) =
        animeScoreDao.insertScore(animeScore)

    override suspend fun deleteScore(animeScore: AnimeScore) =
        animeScoreDao.deleteScore(animeScore)
}