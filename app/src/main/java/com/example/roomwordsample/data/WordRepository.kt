package com.example.roomwordsample.data

import androidx.annotation.WorkerThread
import com.example.roomwordsample.model.Word
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio que aísla la fuente de datos (el DAO) del resto de la lógica de la app (ViewModel).
 * Esto sigue el patrón recomendado por la Guía de Arquitectura de Android.
 */
class WordRepository(private val wordDao: WordDao) {

    // Room ejecuta todas las consultas en un hilo separado.
    // El Flow observado notificará al ViewModel cuando los datos cambien.
    val allWords: Flow<List<Word>> = wordDao.getAlphabetizedWords()

    // Las consultas suspend (suspender) de Room se ejecutan por defecto fuera del hilo principal.
    // Por lo tanto, se marca con @Suppress("RedundantSuspendModifier") para mantener la claridad.
    @Suppress("RedundantSuspendModifier")
    @WorkerThread
    suspend fun insert(word: Word) {
        wordDao.insert(word)
    }
}