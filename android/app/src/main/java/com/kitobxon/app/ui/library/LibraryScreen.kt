package com.kitobxon.app.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(onBookClick: (Int) -> Unit, vm: LibraryViewModel = hiltViewModel()) {
    val tabs = listOf(null to "Barchasi", "reading" to "O'qilmoqda", "completed" to "O'qilgan", "want_to_read" to "Yangi")

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Kutubxona", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tabs) { (status, label) ->
                FilterChip(selected = vm.filter == status, onClick = { vm.filter = status; vm.load() }, label = { Text(label) })
            }
        }
        if (vm.loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.items) { item ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onBookClick(item.bookId) }) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(item.book?.title ?: "Kitob #${item.bookId}", style = MaterialTheme.typography.titleSmall)
                        Text(item.book?.author ?: "", style = MaterialTheme.typography.bodySmall)
                        Text("Status: ${item.status}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
