package com.ieselgrao.prueba_examen_api.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AnimeScoreDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(animeScore: AnimeScore)

    @Query("SELECT * FROM anime_score WHERE id = :id")
    suspend fun getScoreById(id: String): AnimeScore?

    @Query("SELECT * FROM anime_score")
    fun getAllScores(): Flow<List<AnimeScore>>

    @Delete
    suspend fun deleteScore(animeScore: AnimeScore)

    @Query("DELETE FROM anime_score")
    suspend fun deleteAllScores()
}