package com.kitobxon.app.ui.book

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    onRead: (Long) -> Unit,
    onListen: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: BookDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.book?.title ?: "Kitob") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                    }
                },
                actions = {
                    if (state.inLibrary) {
                        IconButton(
                            onClick = viewModel::toggleFavorite,
                            enabled = !state.mutating,
                        ) {
                            Icon(
                                imageVector = if (state.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (state.isFavorite) "Sevimlidan olib tashlash" else "Sevimliga qo'shish",
                                tint = if (state.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        val book = state.book
        if (state.loading || book == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (state.error != null) {
                    Text(state.error!!, modifier = Modifier.padding(16.dp))
                } else {
                    Text("Yuklanmoqda...", modifier = Modifier.padding(16.dp))
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            if (!book.coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = book.coverUrl,
                    contentDescription = book.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .aspectRatio(0.66f)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Spacer(Modifier.height(16.dp))
            }
            Text(book.title, style = MaterialTheme.typography.headlineSmall)
            Text(book.author, style = MaterialTheme.typography.titleMedium)
            if (!book.description.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(book.description, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onRead(viewModel.id) },
                    enabled = book.filePath != null,
                ) { Text("O'qish") }
                OutlinedButton(
                    onClick = { onListen(viewModel.id) },
                ) { Text("Eshitish") }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = viewModel::toggleLibrary,
                enabled = !state.mutating,
            ) {
                Text(if (state.inLibrary) "Kutubxonadan olib tashlash" else "Kutubxonaga qo'shish")
            }
        }
    }
}
