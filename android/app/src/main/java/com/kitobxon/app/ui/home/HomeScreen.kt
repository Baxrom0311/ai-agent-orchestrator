package com.kitobxon.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kitobxon.app.ui.components.BookCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onBookClick: (Int) -> Unit, vm: HomeViewModel = hiltViewModel()) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Search
        OutlinedTextField(
            value = vm.search,
            onValueChange = { vm.search = it; vm.load() },
            placeholder = { Text("Qidirish...") },
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            singleLine = true
        )
        // Category chips
        LazyRow(contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(selected = vm.selectedCategory == null, onClick = { vm.selectedCategory = null; vm.load() }, label = { Text("Barchasi") })
            }
            items(vm.categories) { cat ->
                FilterChip(selected = vm.selectedCategory == cat.id, onClick = { vm.selectedCategory = cat.id; vm.load() }, label = { Text(cat.name) })
            }
        }
        Spacer(Modifier.height(8.dp))
        if (vm.loading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(vm.books) { book ->
                BookCard(book = book, modifier = Modifier.clickable { onBookClick(book.id) })
            }
        }
    }
}
