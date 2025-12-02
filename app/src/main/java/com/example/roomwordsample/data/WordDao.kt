package com.example.roomwordsample.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.roomwordsample.model.Word
import kotlinx.coroutines.flow.Flow

/**
 * WordDao es el Objeto de Acceso a Datos, donde se definen los métodos
 * que mapean llamadas de función a consultas SQL de Room.
 */
@Dao
interface WordDao {

    // Consulta que retorna un Flow, lo que permite observar los cambios de datos en tiempo real.
    // Los datos se ordenan alfabéticamente.
    @Query("SELECT * FROM word_table ORDER BY word ASC")
    fun getAlphabetizedWords(): Flow<List<Word>>

    // Inserta una palabra. Si hay conflicto (ya existe), la ignora.
    // 'suspend' indica que esta operación debe ejecutarse fuera del hilo principal (Main Thread).
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(word: Word)

    // Consulta para eliminar todos los registros de la tabla.
    @Query("DELETE FROM word_table")
    suspend fun deleteAll()
}