package com.kitobxon.app.ui.reader

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(bookId: Int, onBack: () -> Unit, vm: ReaderViewModel = hiltViewModel()) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Sahifa: ${vm.currentPage + 1}") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Orqaga") } }
        )
    }) { padding ->
        // Placeholder — actual PDF rendering requires platform view or bouquet library integration
        Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PDF Reader", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text("Kitob ID: ${vm.bookId}", style = MaterialTheme.typography.bodyMedium)
                Text("URL: ${vm.pdfUrl}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
