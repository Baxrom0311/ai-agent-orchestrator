package com.kitobxon.app.ui.book

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(bookId: Int, onRead: () -> Unit, onListen: () -> Unit, onBack: () -> Unit, vm: BookDetailViewModel = hiltViewModel()) {
    Scaffold(topBar = {
        TopAppBar(title = { Text(vm.book?.title ?: "") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Orqaga") } })
    }) { padding ->
        val book = vm.book
        if (vm.loading) { LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(padding)) }
        else if (book != null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AsyncImage(model = book.coverUrl, contentDescription = book.title, modifier = Modifier.fillMaxWidth().height(240.dp), contentScale = ContentScale.Fit)
                Text(book.title, style = MaterialTheme.typography.headlineSmall)
                Text(book.author, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                book.description?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (book.filePath != null) Button(onClick = onRead) { Text("O'qish") }
                    Button(onClick = onListen) { Text("Eshitish") }
                    OutlinedButton(onClick = { vm.addToLibrary() }) { Text("Kutubxonaga") }
                }
            }
        }
    }
}
