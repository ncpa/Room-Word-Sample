package com.example.roomwordsample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.roomwordsample.model.Word
import com.example.roomwordsample.ui.screens.WordViewModel
import com.example.roomwordsample.ui.screens.WordViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Instanciamos el ViewModel usando el Factory.
        // Esto conecta: Application -> Repository -> ViewModel
        val wordViewModel: WordViewModel by viewModels {
            WordViewModelFactory((application as WordsApplication).repository)
        }

        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    // Pasamos el ViewModel a la navegación principal
                    WordApp(wordViewModel)
                }
            }
        }
    }
}

@Composable
fun WordApp(wordViewModel: WordViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "word_list") {
        // Pantalla de Lista
        composable("word_list") {
            // MVVM: La vista observa los datos del ViewModel
            val words by wordViewModel.allWords.observeAsState(initial = emptyList())

            WordListScreen(
                words = words, // Solo pasamos datos puros (List<Word>)
                onNavigateToAdd = { navController.navigate("add_word") }
            )
        }

        // Pantalla de Agregar
        composable("add_word") {
            AddWordScreen(
                onSave = { text ->
                    // MVVM: La vista notifica al ViewModel de una acción
                    wordViewModel.insert(Word(text))
                    navController.popBackStack()
                }
            )
        }
    }
}

// UI Pura: No sabe de ViewModels ni Base de datos, solo recibe datos y emite eventos
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordListScreen(
    words: List<Word>,
    onNavigateToAdd: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Lista de Palabras") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir")
            }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = padding,
            modifier = Modifier.fillMaxSize().padding(16.dp)
        ) {
            items(words) { word ->
                WordRow(word.word)
                Divider()
            }
        }
    }
}

@Composable
fun WordRow(word: String) {
    Text(
        text = word,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWordScreen(onSave: (String) -> Unit) {
    var text by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Ingresa una palabra") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { if (text.isNotBlank()) onSave(text) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }
    }
}