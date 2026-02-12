package com.ieselgrao.prueba_examen_api.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "anime_score")
data class AnimeScore (
    @PrimaryKey
    val id: String,

    val score: Double
)