package com.example.roomwordsample.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.roomwordsample.model.Word
import com.example.roomwordsample.data.WordRepository
import kotlinx.coroutines.launch

/**
 * ViewModel que proporciona datos a la UI y sobrevive a los cambios de configuración.
 * Utiliza un constructor específico para inyectar el Repositorio.
 */
class WordViewModel(private val repository: WordRepository) : ViewModel() {

    // Convierte el Flow<List<Word>> del repositorio en LiveData, para ser observado por la UI.
    // asLiveData() maneja automáticamente el ciclo de vida de la observación.
    val allWords = repository.allWords.asLiveData()

    /**
     * Lanza una nueva corrutina para insertar el dato en el hilo adecuado.
     */
    fun insert(word: Word) = viewModelScope.launch {
        repository.insert(word)
    }
}

/**
 * Clase Factory para instanciar el ViewModel de forma segura con dependencias.
 */
class WordViewModelFactory(private val repository: WordRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WordViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WordViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}