package com.example.roomwordsample

import android.app.Application
import com.example.roomwordsample.data.WordRepository
import com.example.roomwordsample.data.WordRoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * Clase de aplicación personalizada para inicializar las dependencias de la aplicación.
 * Sigue el patrón de inyección manual de dependencias.
 */
class WordsApplication : Application() {
    // Uso de SupervisorJob para permitir que una falla de corrutina no cancele otras.
    val applicationScope = CoroutineScope(SupervisorJob())

    // Inicialización perezosa de la base de datos y el DAO.
    // lazy significa que se inicializarán solo cuando se acceda por primera vez.
    val database by lazy { WordRoomDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { WordRepository(database.wordDao()) }
}
