package com.cdgapp.plexoh.ui.screens.shorts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cdgapp.plexoh.data.engines.newpipe.ShortVideoItem
import com.cdgapp.plexoh.data.local.YouTubeHistoryEntity
import com.cdgapp.plexoh.ui.components.plexohTvFocusable
import com.cdgapp.plexoh.ui.theme.PlexohColors
import kotlinx.coroutines.flow.distinctUntilChanged

@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun VideoResultsList(
    items: List<ShortVideoItem>,
    continueWatching: List<YouTubeHistoryEntity>,
    topContentPadding: Dp,
    hasMiniPlayer: Boolean,
    directQualityLabel: String?,
    preparingDownloadUrls: Set<String> = emptySet(),
    showLikes: Boolean,
    showComments: Boolean,
    showShare: Boolean,
    onSelect: (ShortVideoItem) -> Unit,
    onSelectHistory: (YouTubeHistoryEntity) -> Unit,
    onClearHistory: () -> Unit,
    onVisibleStartChanged: (Int) -> Unit,
    onReachEnd: (Int) -> Unit,
    onDownload: (ShortVideoItem) -> Unit,
    onOpenDownloadOptions: (ShortVideoItem) -> Unit,
    onSave: (ShortVideoItem) -> Unit,
    onOpenDetails: (ShortVideoItem, Int) -> Unit,
    onShare: (ShortVideoItem) -> Unit
) {
    val uniqueItems = remember(items) { items.distinctBy { it.sourceUrl } }
    val listState = rememberLazyListState()
    val headerOffset = if (continueWatching.isNotEmpty()) 1 else 0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 900.dp -> 3
            maxWidth >= 600.dp -> 2
            else -> 1
        }
        val chunkedItems = remember(uniqueItems, columns) {
            uniqueItems.chunked(columns)
        }

        LaunchedEffect(listState, uniqueItems.size, headerOffset, columns) {
            snapshotFlow {
                ((listState.firstVisibleItemIndex - headerOffset).coerceAtLeast(0)) * columns
            }
                .distinctUntilChanged()
                .collect { visibleStart ->
                    onVisibleStartChanged(visibleStart)
                }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = topContentPadding + 8.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = if (hasMiniPlayer) 96.dp else 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (continueWatching.isNotEmpty()) {
                item(key = "continue_watching_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Continuar viendo",
                                style = MaterialTheme.typography.titleSmall,
                                color = PlexohColors.ElectricCyan,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(
                                onClick = onClearHistory,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.plexohTvFocusable(shape = RoundedCornerShape(8.dp))
                            ) {
                                Text(
                                    text = "Limpiar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PlexohColors.TextSecondary
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(continueWatching, key = { "hist_${it.sourceUrl}" }) { entry ->
                                val durationMs = (entry.durationSeconds * 1000L).coerceAtLeast(1L)
                                val progress = if (entry.durationSeconds > 0L) {
                                    (entry.positionMillis.toFloat() / durationMs).coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                                Card(
                                    modifier = Modifier
                                        .width(172.dp)
                                        .plexohTvFocusable(shape = RoundedCornerShape(12.dp)),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF181818)),
                                    border = BorderStroke(1.dp, Color(0xFF282828)),
                                    onClick = { onSelectHistory(entry) }
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(16f / 9f)
                                        ) {
                                            AsyncImage(
                                                model = entry.thumbnailUrl,
                                                contentDescription = entry.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            if (progress > 0.02f) {
                                                LinearProgressIndicator(
                                                    progress = { progress },
                                                    modifier = Modifier
                                                        .align(Alignment.BottomCenter)
                                                        .fillMaxWidth()
                                                        .height(3.dp),
                                                    color = PlexohColors.ElectricCyan,
                                                    trackColor = Color.Black.copy(alpha = 0.55f)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text(
                                                text = entry.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = entry.author,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFAAAAAA),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(
                chunkedItems,
                key = { rowIdx, rowItems -> rowItems.firstOrNull()?.sourceUrl?.let { "${it}_r$rowIdx" } ?: "row_$rowIdx" }
            ) { rowIndex, rowItems ->
                val maxItemIndex = ((rowIndex + 1) * columns - 1).coerceAtMost(uniqueItems.lastIndex)
                if (maxItemIndex >= uniqueItems.lastIndex - 4) {
                    LaunchedEffect(uniqueItems.size, rowIndex, columns) {
                        onReachEnd(maxItemIndex)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { item ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .plexohTvFocusable(shape = RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF181818)),
                            border = BorderStroke(1.dp, Color(0xFF262626)),
                            onClick = { onSelect(item) }
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                ) {
                                    AsyncImage(
                                        model = item.thumbnailUrl,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp),
                                        color = Color.Black.copy(alpha = 0.8f),
                                        shape = RoundedCornerShape(5.dp)
                                    ) {
                                        Text(
                                            text = formatDuration(item.durationSeconds),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!item.authorAvatarUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = item.authorAvatarUrl,
                                            contentDescription = "Avatar de ${item.author}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        Surface(shape = CircleShape, color = PlexohColors.ElectricCyan.copy(alpha = 0.2f)) {
                                            Text(
                                                text = item.author.take(1).uppercase(),
                                                modifier = Modifier.padding(10.dp),
                                                color = PlexohColors.ElectricCyan,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 10.dp)
                                    ) {
                                        Text(
                                            item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            buildString {
                                                append(item.author)
                                                item.viewCount?.let {
                                                    append(" · ")
                                                    append(formatViewCount(it))
                                                    append(" vistas")
                                                }
                                                item.uploadDate?.let {
                                                    append(" · ")
                                                    append(it)
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFAAAAAA),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val isPreparingDownload = item.sourceUrl in preparingDownloadUrls
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .plexohTvFocusable(shape = CircleShape, enabled = !isPreparingDownload)
                                            .combinedClickable(
                                                enabled = !isPreparingDownload,
                                                role = Role.Button,
                                                onClick = { onDownload(item) },
                                                onLongClick = { onOpenDownloadOptions(item) }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isPreparingDownload) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = PlexohColors.ElectricCyan
                                            )
                                        } else {
                                            Icon(
                                                Icons.Rounded.DownloadForOffline,
                                                contentDescription = directQualityLabel?.let { "Descargar $it (mantén para opciones)" } ?: "Descargar",
                                                tint = if (directQualityLabel != null) PlexohColors.ElectricCyan else Color.White
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onSave(item) },
                                        modifier = Modifier.plexohTvFocusable(shape = CircleShape)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, "Agregar a playlist", tint = Color.White)
                                    }
                                    if (showLikes) {
                                        IconButton(
                                            onClick = { onOpenDetails(item, 1) },
                                            modifier = Modifier.plexohTvFocusable(shape = CircleShape)
                                        ) {
                                            Icon(Icons.Rounded.ThumbUp, "Detalles y estadísticas", tint = Color.White)
                                        }
                                    }
                                    if (showComments) {
                                        IconButton(
                                            onClick = { onOpenDetails(item, 2) },
                                            modifier = Modifier.plexohTvFocusable(shape = CircleShape)
                                        ) {
                                            Icon(Icons.Rounded.ChatBubbleOutline, "Comentarios", tint = Color.White)
                                        }
                                    }
                                    if (showShare) {
                                        IconButton(
                                            onClick = { onShare(item) },
                                            modifier = Modifier.plexohTvFocusable(shape = CircleShape)
                                        ) {
                                            Icon(Icons.Rounded.Share, "Compartir", tint = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
