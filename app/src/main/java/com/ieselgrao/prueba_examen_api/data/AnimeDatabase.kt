package com.ieselgrao.prueba_examen_api.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AnimeScore::class], version = 1, exportSchema = false)
// * AnimeScore::class --> Indica que tablas contiene
abstract class AnimeDatabase : RoomDatabase() {

    abstract fun animeScoreDao(): AnimeScoreDao // Proporciona acceso al DAO que tiene las consultas SQL

    companion object {
        @Volatile
        private var Instance: AnimeDatabase? = null

        fun getDatabase(context: Context): AnimeDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    AnimeDatabase::class.java,
                    "anime_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}