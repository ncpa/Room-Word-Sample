package com.example.roomwordsample.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Clase que representa una entidad (una fila) en la tabla 'word_table'.
 *
 * @Entity - Anotación para indicar que esta clase es una tabla de la base de datos.
 * @PrimaryKey - Anotación que identifica la clave primaria.
 * @ColumnInfo - Anotación para nombrar la columna, útil si es diferente al nombre de la variable.
 */
@Entity(tableName = "word_table")
data class Word(
    // La palabra será la clave primaria y el valor de la columna 'word'
    @PrimaryKey
    @ColumnInfo(name = "word")
    val word: String
)