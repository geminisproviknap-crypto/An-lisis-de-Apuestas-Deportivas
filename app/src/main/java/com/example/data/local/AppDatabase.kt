package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos local Room para almacenar el catálogo de ligas y equipos con sus
 * perfiles tácticos, los partidos programados del día y el historial de análisis.
 */
@Database(
    entities = [
        AnalysisHistoryEntity::class,
        LeagueEntity::class,
        TeamEntity::class,
        ScheduledMatchEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun analysisHistoryDao(): AnalysisHistoryDao
    abstract fun footballCatalogDao(): FootballCatalogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** Obtiene la instancia única (Singleton) de la base de datos local. */
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "analisis_deportivo.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
