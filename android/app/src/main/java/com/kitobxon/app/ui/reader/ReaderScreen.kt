package com.kitobxon.app.ui.reader

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.io.File

/**
 * PDF reader backed by the platform [PdfRenderer]. The book file is downloaded
 * via authenticated OkHttp in [ReaderViewModel] and rendered page-by-page
 * here. EPUB / other formats fall back to a graceful "not yet supported"
 * message.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    onBack: () -> Unit,
    viewModel: ReaderViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val total = state.totalPages
                    val page = state.currentPage + 1
                    Text(if (total > 0) "Sahifa $page / $total" else "O'qish")
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.saveProgress()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            when {
                state.loading -> CircularProgressIndicator()
                state.error != null -> Text(state.error!!, color = MaterialTheme.colorScheme.error)
                state.unsupported -> Text(
                    "Bu fayl turi (PDF emas) hozircha qo'llanmaydi",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(24.dp),
                )
                state.localFilePath != null -> PdfPager(
                    filePath = state.localFilePath!!,
                    initialPage = state.currentPage,
                    onPagesLoaded = viewModel::onPagesLoaded,
                    onPageChanged = viewModel::onPageChanged,
                )
                else -> Text("Yuklab bo'lmadi")
            }
        }
    }
}

@Composable
private fun PdfPager(
    filePath: String,
    initialPage: Int,
    onPagesLoaded: (Int) -> Unit,
    onPageChanged: (Int) -> Unit,
) {
    val density = LocalDensity.current
    var renderer by remember(filePath) { mutableStateOf<PdfRenderer?>(null) }
    var fd by remember(filePath) { mutableStateOf<ParcelFileDescriptor?>(null) }
    var page by remember(filePath) { mutableStateOf(initialPage) }
    var bitmap by remember(filePath) { mutableStateOf<Bitmap?>(null) }
    var pageCount by remember(filePath) { mutableStateOf(0) }
    var renderError by remember(filePath) { mutableStateOf<String?>(null) }

    DisposableEffect(filePath) {
        try {
            val parcel = ParcelFileDescriptor.open(File(filePath), ParcelFileDescriptor.MODE_READ_ONLY)
            val r = PdfRenderer(parcel)
            fd = parcel
            renderer = r
            pageCount = r.pageCount
            onPagesLoaded(r.pageCount)
            page = initialPage.coerceIn(0, (r.pageCount - 1).coerceAtLeast(0))
        } catch (t: Throwable) {
            renderError = t.localizedMessage ?: "Faylni ochib bo'lmadi"
        }
        onDispose {
            bitmap?.recycle()
            bitmap = null
            renderer?.close()
            renderer = null
            fd?.close()
            fd = null
        }
    }

    LaunchedEffect(renderer, page) {
        val r = renderer ?: return@LaunchedEffect
        if (page !in 0 until r.pageCount) return@LaunchedEffect
        // Render at a reasonable resolution for the device — width capped at 1440 px.
        val targetWidth = with(density) { 360.dp.toPx() }.toInt().coerceAtLeast(720)
        r.openPage(page).use { p ->
            val ratio = p.height.toFloat() / p.width.toFloat()
            val w = targetWidth.coerceAtMost(1440)
            val h = (w * ratio).toInt().coerceAtLeast(1)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            bmp.eraseColor(android.graphics.Color.WHITE)
            p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bitmap?.recycle()
            bitmap = bmp
        }
        onPageChanged(page)
    }

    if (renderError != null) {
        Text(renderError!!, color = MaterialTheme.colorScheme.error)
        return
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.LightGray),
            contentAlignment = Alignment.Center,
        ) {
            bitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "PDF sahifa ${page + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            } ?: CircularProgressIndicator()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { if (page > 0) page -= 1 },
                enabled = page > 0,
            ) { Text("← Oldingi") }
            Text(
                "${page + 1} / $pageCount",
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = { if (page < pageCount - 1) page += 1 },
                enabled = page < pageCount - 1,
            ) { Text("Keyingi →") }
        }
    }
}
