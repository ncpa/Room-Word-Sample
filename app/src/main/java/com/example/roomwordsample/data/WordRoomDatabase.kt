package com.example.roomwordsample.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.roomwordsample.model.Word
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * WordRoomDatabase es el contenedor principal de la base de datos Room.
 *
 * @Database - Define las entidades (tablas) y la versión de la base de datos.
 */
@Database(entities = [Word::class], version = 1, exportSchema = false)
abstract class WordRoomDatabase : RoomDatabase() {

    // Método abstracto para obtener el DAO
    abstract fun wordDao(): WordDao

    companion object {
        // Marcado como @Volatile para que la escritura en esta variable sea inmediatamente visible a otros hilos.
        @Volatile
        private var INSTANCE: WordRoomDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): WordRoomDatabase {
            // Si la instancia es nula, se crea una nueva (Singleton).
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WordRoomDatabase::class.java,
                    "word_database"
                )
                    // Agrega una callback para pre-poblar la base de datos cuando se crea por primera vez.
                    .addCallback(WordDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    /**
     * Callback para pre-poblar la base de datos cuando se crea.
     */
    private class WordDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Se lanza una corrutina para realizar la operación de pre-poblado en un hilo I/O.
            INSTANCE?.let { database ->
                scope.launch {
                    populateDatabase(database.wordDao())
                }
            }
        }

        /**
         * Elimina todos los datos y luego añade algunas palabras de ejemplo.
         */
        suspend fun populateDatabase(wordDao: WordDao) {
            // Inicia la aplicación sin ninguna palabra.
            wordDao.deleteAll()

            // Agrega palabras de ejemplo
            var word = Word("Hola")
            wordDao.insert(word)
            word = Word("Mundo")
            wordDao.insert(word)
            word = Word("Room")
            wordDao.insert(word)
        }
    }
}