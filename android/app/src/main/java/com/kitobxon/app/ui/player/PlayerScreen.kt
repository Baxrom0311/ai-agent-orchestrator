package com.kitobxon.app.ui.player

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(bookId: Int, onBack: () -> Unit, vm: PlayerViewModel = hiltViewModel()) {
    Scaffold(topBar = {
        TopAppBar(title = { Text("Audio Player") }, navigationIcon = { IconButton(onClick = { vm.saveProgress(); onBack() }) { Icon(Icons.Default.ArrowBack, "Orqaga") } })
    }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Kitob ID: $bookId", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(32.dp))
            Slider(value = vm.position.toFloat(), onValueChange = { vm.seekTo(it.toLong()) }, valueRange = 0f..maxOf(vm.duration.toFloat(), 1f))
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = { vm.togglePlay() }) {
                    Icon(if (vm.playing) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pause", modifier = Modifier.size(48.dp))
                }
            }
        }
    }
}
