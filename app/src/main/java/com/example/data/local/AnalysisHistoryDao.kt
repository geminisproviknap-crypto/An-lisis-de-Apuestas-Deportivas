package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Objeto de acceso a datos (DAO) para consultar, guardar y eliminar análisis históricos.
 */
@Dao
interface AnalysisHistoryDao {

    /** Observa de forma reactiva todos los análisis ordenados del más reciente al más antiguo. */
    @Query("SELECT * FROM analysis_history ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<AnalysisHistoryEntity>>

    /** Obtiene un análisis puntual por su identificador para la pantalla de detalle. */
    @Query("SELECT * FROM analysis_history WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AnalysisHistoryEntity?

    /** Inserta un nuevo análisis guardado y devuelve su ID autogenerado. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AnalysisHistoryEntity): Long

    /** Elimina una entrada específica del historial por su ID. */
    @Query("DELETE FROM analysis_history WHERE id = :id")
    suspend fun deleteById(id: Long)
}
