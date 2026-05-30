package com.example.musicapp.presentation.components

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.musicapp.data.remote.ApiConfig

/**
 * Строит абсолютный URL из относительного пути (/audio/...).
 * Использует Uri.Builder для корректного percent-encoding каждого сегмента пути.
 */
fun buildCoverUrl(coverUrl: String): String? {
    if (coverUrl.isBlank()) return null
    return try {
        val base = ApiConfig.BASE_URL.trimEnd('/')
        val path = coverUrl.trimStart('/')
        val builder = Uri.parse(base).buildUpon()
        path.split("/").forEach { segment -> builder.appendPath(segment) }
        builder.build().toString()
    } catch (e: Exception) {
        null
    }
}

/**
 * Универсальный компонент обложки: загружает картинку по URL если есть,
 * иначе показывает иконку-заглушку.
 */
@Composable
fun CoverImage(
    coverUrl: String,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.small,
    iconSize: Dp = 24.dp,
    fallbackIcon: ImageVector = Icons.Default.MusicNote
) {
    val url = buildCoverUrl(coverUrl)

    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = shape
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            if (url != null) {
                var loadFailed by remember(url) { mutableStateOf(false) }

                AsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    onError = { loadFailed = true }
                )

                if (loadFailed) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(iconSize)
                    )
                }
            } else {
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}
