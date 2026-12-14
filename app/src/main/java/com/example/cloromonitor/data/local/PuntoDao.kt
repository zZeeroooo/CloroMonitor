package com.example.cloromonitor.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cloromonitor.data.model.PuntoMedicion
import kotlinx.coroutines.flow.Flow

@Dao
interface PuntoDao {

    @Query("SELECT * FROM puntos ORDER BY id DESC")
    fun observarPuntos(): Flow<List<PuntoMedicion>>

    @Query("SELECT COUNT(*) FROM puntos")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(punto: PuntoMedicion): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(puntos: List<PuntoMedicion>)

    @Query("DELETE FROM puntos")
    suspend fun vaciar()
}
