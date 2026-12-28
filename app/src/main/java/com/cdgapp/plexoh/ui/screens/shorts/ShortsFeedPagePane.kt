package com.cdgapp.plexoh.ui.screens.shorts

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.cdgapp.plexoh.R
import com.cdgapp.plexoh.data.engines.newpipe.ShortPlaybackSources
import com.cdgapp.plexoh.data.engines.newpipe.ShortVideoItem
import com.cdgapp.plexoh.data.engines.newpipe.YouTubeAudioTrack
import com.cdgapp.plexoh.data.engines.newpipe.YouTubeVideoVariant
import com.cdgapp.plexoh.data.playback.YouTubeHubPlaybackManager
import com.cdgapp.plexoh.ui.theme.PlexohColors

@OptIn(UnstableApi::class)
@Composable
internal fun ShortPageContent(
    item: ShortVideoItem,
    isCurrentPage: Boolean,
    isInPipMode: Boolean,
    exoPlayer: ExoPlayer,
    resolvedSources: ShortPlaybackSources?,
    activeVariant: YouTubeVideoVariant?,
    activeAudioTrack: YouTubeAudioTrack?,
    firstFrameRenderedForUrl: String?,
    videoAspectRatio: Float?,
    isResolving: Boolean,
    isEnrichingSources: Boolean,
    isPreparingDownload: Boolean = false,
    isBuffering: Boolean,
    playbackState: Int,
    playbackError: String?,
    isPaused: Boolean,
    isMuted: Boolean,
    subtitlesEnabled: Boolean,
    autoAdvanceShorts: Boolean,
    playbackSpeed: Float,
    isSpeedBoostActive: Boolean,
    isFollowingChannel: Boolean,
    playbackManager: YouTubeHubPlaybackManager,
    directQualityLabel: String?,
    gesturesEnabled: Boolean,
    showLikes: Boolean,
    showComments: Boolean,
    showShare: Boolean,
    allowPictureInPicture: Boolean,
    onEnterPictureInPicture: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSubtitles: () -> Unit,
    onToggleAutoAdvanceShorts: (Boolean) -> Unit,
    onToggleFollow: () -> Unit,
    onSelectVariant: (YouTubeVideoVariant) -> Unit,
    onSelectAudioTrack: (YouTubeAudioTrack) -> Unit,
    onEnrichSources: () -> Unit,
    onOpenOptions: () -> Unit,
    onCast: () -> Unit,
    onHoldSpeedChange: (Boolean) -> Unit,
    onSeekTo: (Long) -> Unit,
    onRetry: () -> Unit,
    onDownload: () -> Unit,
    onOpenDownloadOptions: () -> Unit,
    onSave: () -> Unit,
    onOpenDetails: (Int) -> Unit,
    onOpenExternal: (String) -> Unit,
    onShare: (ShortVideoItem) -> Unit
) {
    var audioMenuExpanded by remember(item.sourceUrl) { mutableStateOf(false) }
    var qualityMenuExpanded by remember(item.sourceUrl) { mutableStateOf(false) }
    val isFirstFrameReady = isCurrentPage &&
        resolvedSources != null &&
        firstFrameRenderedForUrl == item.sourceUrl
    val desiredResizeMode = if ((videoAspectRatio ?: 0.5625f) > 1.05f) {
        AspectRatioFrameLayout.RESIZE_MODE_FIT
    } else {
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    }
    val canCastCurrentShort = isCurrentPage &&
        resolvedSources != null &&
        !(activeVariant?.videoOnly ?: resolvedSources.videoOnly) &&
        (activeAudioTrack == null || activeAudioTrack.isOriginal)

    Box(modifier = Modifier.fillMaxSize()) {
        if (isCurrentPage && resolvedSources != null) {
            key(item.sourceUrl, exoPlayer) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        (LayoutInflater.from(ctx).inflate(
                            R.layout.view_plexoh_texture_player,
                            android.widget.FrameLayout(ctx),
                            false
                        ) as PlayerView).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            useController = false
                            setKeepContentOnPlayerReset(true)
                            player = exoPlayer
                            resizeMode = desiredResizeMode
                        }
                    },
                    update = { view ->
                        if (view.player !== exoPlayer) view.player = exoPlayer
                        if (view.resizeMode != desiredResizeMode) view.resizeMode = desiredResizeMode
                    },
                    onRelease = { view ->
                        view.player = null
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = !isFirstFrameReady,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        PlayerGestureOverlay(
            modifier = Modifier.matchParentSize(),
            player = exoPlayer,
            enabled = gesturesEnabled,
            volumeGesturesEnabled = false,
            onTap = onTogglePause,
            onHoldSpeedChange = onHoldSpeedChange
        )

        if (isCurrentPage && isSpeedBoostActive && !isInPipMode) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 128.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color.Black.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, PlexohColors.ElectricCyan.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "2.0x Velocidad >>",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = PlexohColors.ElectricCyan,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        val showLoadingSpinner = isCurrentPage && (
            (resolvedSources == null && isResolving) ||
                (resolvedSources != null && isBuffering && playbackState == Player.STATE_BUFFERING)
            )
        if (showLoadingSpinner) {
            CircularProgressIndicator(
                color = PlexohColors.ElectricCyan,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (isCurrentPage && playbackError != null && resolvedSources == null && !isResolving) {
            Card(
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF181818).copy(alpha = 0.94f)),
                border = BorderStroke(1.dp, Color(0xFF333333)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = PlexohColors.Error)
                    Text(
                        text = playbackError,
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = PlexohColors.ElectricCyan)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = PlexohColors.OnCyan)
                        Spacer(Modifier.width(6.dp))
                        Text("Reintentar", color = PlexohColors.OnCyan)
                    }
                }
            }
        }

        if (isCurrentPage && isPaused && playbackError == null && !showLoadingSpinner) {
            Icon(
                Icons.Rounded.PlayArrow,
                contentDescription = "Reproducir",
                tint = Color.White.copy(alpha = 0.65f),
                modifier = Modifier.align(Alignment.Center).size(76.dp)
            )
        }

        if (!isInPipMode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))))
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 12.dp, top = 28.dp, bottom = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                            .clickable { onOpenDetails(1) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!item.authorAvatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = item.authorAvatarUrl,
                                    contentDescription = "Avatar de ${item.author}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(32.dp).clip(CircleShape)
                                )
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = item.author.removePrefix("@").take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "@${item.author.removePrefix("@")}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (resolvedSources?.uploaderUrl != null) {
                                Surface(
                                    onClick = onToggleFollow,
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isFollowingChannel) {
                                        Color.White.copy(alpha = 0.22f)
                                    } else {
                                        Color.White
                                    }
                                ) {
                                    Text(
                                        text = if (isFollowingChannel) "Seguido" else "Seguir",
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isFollowingChannel) Color.White else Color.Black,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val hashtagColor = PlexohColors.ElectricCyan
                        val styledTitle = remember(item.title, hashtagColor) {
                            buildAnnotatedString {
                                item.title.split(" ").forEachIndexed { idx, token ->
                                    if (idx > 0) append(' ')
                                    if (token.startsWith("#") && token.length > 1) {
                                        withStyle(SpanStyle(color = hashtagColor, fontWeight = FontWeight.SemiBold)) {
                                            append(token)
                                        }
                                    } else {
                                        append(token)
                                    }
                                }
                            }
                        }
                        Text(
                            text = styledTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.94f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        val qualityBadge = activeVariant?.resolutionLabel ?: resolvedSources?.resolutionLabel
                        val speedBadge = if (playbackSpeed != 1f) "${playbackSpeed}x" else null
                        val viewsBadge = (resolvedSources?.viewCount ?: item.viewCount)?.let {
                            "${formatViewCount(it)} vistas"
                        }
                        if (qualityBadge != null || viewsBadge != null || speedBadge != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = listOfNotNull(qualityBadge, speedBadge, viewsBadge).joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCCCCCC)
                            )
                        }
                        if (resolvedSources != null) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (resolvedSources.availableVariants.isNotEmpty()) {
                                    Box {
                                        Surface(
                                            onClick = { qualityMenuExpanded = true },
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color.Black.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.HighQuality,
                                                    contentDescription = "Calidad",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = activeVariant?.resolutionLabel ?: resolvedSources.resolutionLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                                Icon(
                                                    Icons.Rounded.ArrowDropDown,
                                                    contentDescription = null,
                                                    tint = Color.White.copy(alpha = 0.8f),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = qualityMenuExpanded,
                                            onDismissRequest = { qualityMenuExpanded = false },
                                            containerColor = Color(0xFF212121)
                                        ) {
                                            val currentLabel = activeVariant?.resolutionLabel ?: resolvedSources.resolutionLabel
                                            resolvedSources.availableVariants.forEach { variant ->
                                                val selected = activeVariant?.height == variant.height ||
                                                    (activeVariant == null && currentLabel == variant.resolutionLabel)
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            variant.resolutionLabel,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                            color = if (selected) PlexohColors.ElectricCyan else Color.White
                                                        )
                                                    },
                                                    trailingIcon = if (selected) {
                                                        { Icon(Icons.Rounded.Check, contentDescription = null, tint = PlexohColors.ElectricCyan) }
                                                    } else null,
                                                    onClick = {
                                                        onSelectVariant(variant)
                                                        qualityMenuExpanded = false
                                                    }
                                                )
                                            }
                                            if ((resolvedSources.availableVariants.maxOfOrNull { it.height } ?: 0) <= 360) {
                                                HorizontalDivider(color = Color(0xFF333333))
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            if (isEnrichingSources) "Buscando HD..." else "Buscar calidad HD",
                                                            color = PlexohColors.ElectricCyan
                                                        )
                                                    },
                                                    enabled = !isEnrichingSources,
                                                    leadingIcon = {
                                                        Icon(Icons.Rounded.Sync, contentDescription = null, tint = PlexohColors.ElectricCyan)
                                                    },
                                                    onClick = {
                                                        onEnrichSources()
                                                        qualityMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                Box {
                                    Surface(
                                        onClick = { audioMenuExpanded = true },
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.Black.copy(alpha = 0.55f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (resolvedSources.availableAudioTracks.size > 1) {
                                                PlexohColors.ElectricCyan.copy(alpha = 0.55f)
                                            } else {
                                                Color.White.copy(alpha = 0.22f)
                                            }
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Translate,
                                                contentDescription = "Idioma de audio",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Audio: ${activeAudioTrack?.displayName ?: "Original"}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Icon(
                                                Icons.Rounded.ArrowDropDown,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.8f),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = audioMenuExpanded,
                                        onDismissRequest = { audioMenuExpanded = false },
                                        containerColor = Color(0xFF212121)
                                    ) {
                                        resolvedSources.availableAudioTracks.forEach { track ->
                                            val selected = activeAudioTrack?.id == track.id
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        buildString {
                                                            append(track.displayName)
                                                            track.trackTypeLabel?.let { append(" ($it)") }
                                                        },
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (selected) PlexohColors.ElectricCyan else Color.White
                                                    )
                                                },
                                                trailingIcon = if (selected) {
                                                    { Icon(Icons.Rounded.Check, contentDescription = null, tint = PlexohColors.ElectricCyan) }
                                                } else null,
                                                onClick = {
                                                    onSelectAudioTrack(track)
                                                    audioMenuExpanded = false
                                                }
                                            )
                                        }
                                        if (resolvedSources.availableAudioTracks.size <= 1) {
                                            if (resolvedSources.availableAudioTracks.isNotEmpty()) HorizontalDivider(color = Color(0xFF333333))
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        if (isEnrichingSources) "Buscando pistas..." else "Buscar más pistas de audio",
                                                        color = PlexohColors.ElectricCyan
                                                    )
                                                },
                                                enabled = !isEnrichingSources,
                                                leadingIcon = {
                                                    Icon(Icons.Rounded.Sync, contentDescription = null, tint = PlexohColors.ElectricCyan)
                                                },
                                                onClick = {
                                                    onEnrichSources()
                                                    audioMenuExpanded = false
                                                }
                                            )
                                        }
                                        HorizontalDivider(color = Color(0xFF333333))
                                        DropdownMenuItem(
                                            text = { Text("Todas las opciones", color = Color.White) },
                                            leadingIcon = {
                                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color.White)
                                            },
                                            onClick = {
                                                audioMenuExpanded = false
                                                onOpenOptions()
                                            }
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { onToggleAutoAdvanceShorts(!autoAdvanceShorts) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (autoAdvanceShorts) {
                                        Color(0xFFAEEA00).copy(alpha = 0.25f)
                                    } else {
                                        Color.Black.copy(alpha = 0.55f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (autoAdvanceShorts) {
                                            Color(0xFFAEEA00).copy(alpha = 0.8f)
                                        } else {
                                            Color.White.copy(alpha = 0.22f)
                                        }
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            if (autoAdvanceShorts) Icons.Rounded.SkipNext else Icons.Rounded.RepeatOne,
                                            contentDescription = "Modo al terminar Short",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (autoAdvanceShorts) "Auto-sig." else "Bucle",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ShortActionButton(
                            icon = Icons.Rounded.Tune,
                            label = "Opciones",
                            onClick = onOpenOptions,
                            highlighted = (resolvedSources?.availableAudioTracks?.size ?: 0) > 1
                        )
                        ShortActionButton(
                            icon = Icons.Rounded.Cast,
                            label = "TV",
                            onClick = onCast,
                            enabled = canCastCurrentShort
                        )
                        if (allowPictureInPicture) {
                            ShortActionButton(
                                icon = Icons.Rounded.PictureInPictureAlt,
                                label = "PiP",
                                onClick = onEnterPictureInPicture
                            )
                        }
                        ShortActionButton(
                            icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            label = if (isMuted) "Mudo" else "Sonido",
                            onClick = onToggleMute,
                            highlighted = isMuted
                        )
                        ShortActionButton(
                            icon = Icons.Rounded.ClosedCaption,
                            label = "CC",
                            onClick = onToggleSubtitles,
                            highlighted = subtitlesEnabled
                        )
                        ShortActionButton(icon = Icons.Rounded.BookmarkAdd, label = "Guardar", onClick = onSave)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ShortActionButton(
                                icon = Icons.Rounded.Download,
                                label = if (isPreparingDownload) "Prep..." else "Turbo",
                                onClick = onDownload,
                                onLongClick = onOpenDownloadOptions,
                                iconTintOverride = Color(0xFF3EA6FF),
                                enabled = !isPreparingDownload
                            )
                            Text(
                                text = directQualityLabel?.let { "($it)" } ?: "(Calidad)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (showLikes) {
                            ShortActionButton(
                                icon = Icons.Rounded.ThumbUp,
                                label = "Me gusta",
                                onClick = { onOpenExternal(item.sourceUrl) }
                            )
                        }
                        if (showComments) {
                            ShortActionButton(
                                icon = Icons.Rounded.ChatBubbleOutline,
                                label = "Comentarios",
                                onClick = { onOpenDetails(2) }
                            )
                        }
                        if (showShare) {
                            ShortActionButton(
                                icon = Icons.Rounded.Share,
                                label = "Compartir",
                                onClick = { onShare(item) }
                            )
                        }
                    }
                }

                if (isCurrentPage) {
                    ShortPageProgressRow(
                        playbackManager = playbackManager,
                        onSeekTo = onSeekTo
                    )
                }
            }
        }
    }
}

@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShortActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    highlighted: Boolean = false,
    iconTintOverride: Color? = null,
    enabled: Boolean = true
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (highlighted) {
                        Color(0xFFAEEA00).copy(alpha = 0.90f)
                    } else {
                        Color.White.copy(alpha = if (enabled) 0.15f else 0.06f)
                    }
                )
                .combinedClickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = onLongClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = iconTintOverride ?: if (highlighted) Color(0xFF08141A) else Color.White.copy(alpha = if (enabled) 1f else 0.4f),
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = if (enabled) 1f else 0.45f),
            fontSize = 11.sp
        )
    }
}
