package com.cdgapp.plexoh.ui.screens.shorts

import android.content.pm.ActivityInfo
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.cdgapp.plexoh.R
import com.cdgapp.plexoh.data.cast.GoogleDlnaScreencastProvider
import com.cdgapp.plexoh.data.engines.newpipe.ShortPlaybackSources
import com.cdgapp.plexoh.data.engines.newpipe.ShortVideoItem
import com.cdgapp.plexoh.data.engines.newpipe.YouTubeAudioTrack
import com.cdgapp.plexoh.data.engines.newpipe.YouTubeVideoVariant
import com.cdgapp.plexoh.data.playback.MediaMimeResolver
import com.cdgapp.plexoh.data.playback.YouTubeHubPlaybackManager
import com.cdgapp.plexoh.domain.model.SponsorSegment
import com.cdgapp.plexoh.ui.components.findPlexohActivity
import com.cdgapp.plexoh.ui.components.plexohTvFocusable
import com.cdgapp.plexoh.ui.state.LocalActivityCoordinator
import com.cdgapp.plexoh.ui.theme.PlexohColors

@kotlin.OptIn(ExperimentalFoundationApi::class)
@OptIn(UnstableApi::class)
@Composable
internal fun VideoPlaybackContent(
    item: ShortVideoItem,
    sources: ShortPlaybackSources?,
    selectedVariant: YouTubeVideoVariant?,
    activeAudioTrack: YouTubeAudioTrack?,
    activeSubtitleLanguage: String?,
    isResolving: Boolean,
    isEnrichingSources: Boolean,
    isBuffering: Boolean,
    playbackState: Int,
    isPlaying: Boolean,
    playbackError: String?,
    isSpeedBoostActive: Boolean,
    items: List<ShortVideoItem>,
    player: ExoPlayer,
    playbackManager: YouTubeHubPlaybackManager,
    playbackSpeed: Float,
    sponsorSegments: List<SponsorSegment>,
    subtitlesEnabled: Boolean,
    isMuted: Boolean,
    isFollowingChannel: Boolean,
    directQualityLabel: String?,
    preparingDownloadUrls: Set<String> = emptySet(),
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSelectRelated: (ShortVideoItem) -> Unit,
    onSelectVariant: (YouTubeVideoVariant) -> Unit,
    onSelectAudioTrack: (YouTubeAudioTrack) -> Unit,
    onEnrichSources: () -> Unit,
    onSelectSubtitleLanguage: (String) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onHoldSpeedChange: (Boolean) -> Unit,
    onToggleSubtitles: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenOptions: () -> Unit,
    onPlayNext: () -> Unit,
    onToggleFollow: () -> Unit,
    onOpenDetails: (Int) -> Unit,
    allowPictureInPicture: Boolean,
    gesturesEnabled: Boolean,
    isMusicContent: Boolean,
    showLikes: Boolean,
    showComments: Boolean,
    showShare: Boolean,
    onSwitchToHeadphonesMode: () -> Unit,
    onEnterPictureInPicture: () -> Unit,
    onDownload: (ShortVideoItem) -> Unit,
    onOpenDownloadOptions: (ShortVideoItem) -> Unit,
    onSave: (ShortVideoItem) -> Unit,
    onOpenExternal: (String) -> Unit,
    onShare: (ShortVideoItem) -> Unit
) {
    val isPreparingCurrentDownload = item.sourceUrl in preparingDownloadUrls
    var qualityMenuExpanded by remember(item.sourceUrl) { mutableStateOf(false) }
    var speedMenuExpanded by remember(item.sourceUrl) { mutableStateOf(false) }
    var audioMenuExpanded by remember(item.sourceUrl) { mutableStateOf(false) }
    var subtitleMenuExpanded by remember(item.sourceUrl) { mutableStateOf(false) }
    val activityCoordinator = LocalActivityCoordinator.current
    val castVariant = selectedVariant?.takeIf { !it.videoOnly }
        ?: sources?.availableVariants?.firstOrNull { !it.videoOnly }
    val castUrl = castVariant?.videoUrl ?: sources?.takeIf { !it.videoOnly }?.videoUrl
    val castMime = castVariant?.mimeType
        ?: castUrl?.let { MediaMimeResolver.inferMimeType(it) }
        ?: "video/mp4"
    val castHeaders = castVariant?.httpHeaders
        ?.takeIf { it.isNotEmpty() }
        ?: sources?.httpHeaders.orEmpty()
    val castUnsupportedReason = castUrl?.let {
        GoogleDlnaScreencastProvider.validateCastRequest(
            streamUrl = it,
            mimeType = castMime,
            headers = castHeaders
        )
    }
    val canCast = sources != null &&
        castUrl != null &&
        (activeAudioTrack == null || activeAudioTrack.isOriginal) &&
        castUnsupportedReason == null
    val castSelectedVideo = {
        val url = castUrl
        if (sources != null && url != null && (activeAudioTrack == null || activeAudioTrack.isOriginal)) {
            activityCoordinator?.requestScreencast(
                streamUrl = url,
                title = item.title,
                mimeType = castMime,
                headers = castHeaders
            )
        }
    }
    val related = remember(items, item, sources) {
        val fromStream = sources?.relatedItems.orEmpty()
            .filterNot { it.sourceUrl == item.sourceUrl }
        val base = if (fromStream.isNotEmpty()) fromStream else items.filterNot { it.sourceUrl == item.sourceUrl }
        base.distinctBy { it.sourceUrl }
    }
    val playbackContext = LocalContext.current
    val playbackActivity = remember(playbackContext) { playbackContext.findPlexohActivity() }
    val originalOrientation = remember(playbackActivity) {
        playbackActivity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
    var fullscreen by remember(item.sourceUrl) { mutableStateOf(false) }
    var forceLandscape by remember(item.sourceUrl) { mutableStateOf(true) }

    SideEffect {
        if (playbackActivity != null) {
            val controller = WindowCompat.getInsetsController(
                playbackActivity.window,
                playbackActivity.window.decorView
            )
            if (fullscreen) {
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
                playbackActivity.requestedOrientation = if (forceLandscape) {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                }
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
                playbackActivity.requestedOrientation = originalOrientation
            }
        }
    }

    DisposableEffect(playbackActivity, originalOrientation) {
        onDispose {
            if (playbackActivity != null) {
                WindowCompat.getInsetsController(
                    playbackActivity.window,
                    playbackActivity.window.decorView
                ).show(WindowInsetsCompat.Type.systemBars())
                playbackActivity.requestedOrientation = originalOrientation
            }
        }
    }

    if (fullscreen) {
        FullscreenVideoOverlay(
            title = item.title,
            sourceUrl = item.sourceUrl,
            hasSources = sources != null,
            canCast = canCast,
            isBuffering = isBuffering,
            playbackState = playbackState,
            isPlaying = isPlaying,
            isSpeedBoostActive = isSpeedBoostActive,
            gesturesEnabled = gesturesEnabled,
            activeAudioName = activeAudioTrack?.displayName,
            playbackSpeed = playbackSpeed,
            player = player,
            playbackManager = playbackManager,
            onCast = castSelectedVideo,
            onToggleOrientation = { forceLandscape = !forceLandscape },
            onOpenOptions = onOpenOptions,
            onHoldSpeedChange = onHoldSpeedChange,
            onExitFullscreen = { fullscreen = false }
        )
        return
    }

    val primaryPlaybackPane: @Composable (Boolean) -> Unit = { isTwoPane ->
        Column(
            modifier = if (isTwoPane) {
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isTwoPane) Modifier.heightIn(max = 420.dp) else Modifier)
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (event.key) {
                            Key.MediaPlayPause, Key.Spacebar -> {
                                if (player.isPlaying) player.pause() else player.play()
                                true
                            }
                            Key.MediaFastForward -> {
                                playbackManager.seekRelative(10_000L)
                                true
                            }
                            Key.MediaRewind -> {
                                playbackManager.seekRelative(-10_000L)
                                true
                            }
                            else -> false
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                key("portrait", player) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            (LayoutInflater.from(viewContext).inflate(
                                R.layout.view_plexoh_texture_player,
                                android.widget.FrameLayout(viewContext),
                                false
                            ) as PlayerView).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                useController = false
                                setKeepContentOnPlayerReset(true)
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                this.player = player
                            }
                        },
                        update = { view ->
                            if (view.player !== player) view.player = player
                        },
                        onRelease = { view ->
                            view.player = null
                        }
                    )
                }
                PlayerGestureOverlay(
                    modifier = Modifier.matchParentSize(),
                    player = player,
                    enabled = gesturesEnabled,
                    onHoldSpeedChange = onHoldSpeedChange
                )
                if (isSpeedBoostActive) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Black.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = "2.0x >>",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = PlexohColors.ElectricCyan,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(
                    onClick = {
                        forceLandscape = true
                        fullscreen = true
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .plexohTvFocusable(shape = CircleShape)
                ) {
                    Icon(Icons.Rounded.Fullscreen, "Pantalla completa", tint = Color.White)
                }
                if ((sources == null && isResolving) || (sources != null && isBuffering && playbackState == Player.STATE_BUFFERING)) {
                    CircularProgressIndicator(color = PlexohColors.ElectricCyan)
                } else if (sources == null && playbackError != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF181818).copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, Color(0xFF333333)),
                        modifier = Modifier.padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = playbackError,
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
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
            }

            Text(
                item.title,
                modifier = Modifier
                    .padding(top = 10.dp)
                    .clickable { onOpenDetails(1) },
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = buildString {
                        append(item.author)
                        (sources?.viewCount ?: item.viewCount)?.let {
                            append(" · ")
                            append(formatViewCount(it))
                            append(" vistas")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFAAAAAA),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (sources?.uploaderUrl != null) {
                    FilterChip(
                        selected = isFollowingChannel,
                        onClick = onToggleFollow,
                        label = { Text(if (isFollowingChannel) "Siguiendo" else "Seguir", fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(
                                if (isFollowingChannel) Icons.Rounded.Check else Icons.Rounded.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color.White,
                            selectedLabelColor = Color.Black,
                            selectedLeadingIconColor = Color.Black,
                            containerColor = Color(0xFF212121),
                            labelColor = Color.White,
                            iconColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isFollowingChannel,
                            borderColor = Color(0xFF3F3F3F),
                            selectedBorderColor = Color.White
                        )
                    )
                }
                if (sources?.chapters?.isNotEmpty() == true) {
                    AssistChip(
                        onClick = { onOpenDetails(0) },
                        label = { Text("${sources.chapters.size} cap.", fontSize = 11.sp) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color(0xFF212121),
                            labelColor = Color.White
                        ),
                        border = AssistChipDefaults.assistChipBorder(
                            enabled = true,
                            borderColor = Color(0xFF3F3F3F)
                        )
                    )
                }
            }

            PortraitVideoSeekSection(
                playbackManager = playbackManager,
                player = player,
                videoUrl = item.sourceUrl,
                isPlaying = isPlaying,
                sponsorSegments = sponsorSegments,
                canPlayNext = related.isNotEmpty(),
                onPlayNext = onPlayNext
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    TextButton(onClick = { qualityMenuExpanded = true }, enabled = sources != null) {
                        Text(selectedVariant?.resolutionLabel ?: sources?.resolutionLabel ?: "Calidad", color = PlexohColors.ElectricCyan)
                    }
                    DropdownMenu(
                        expanded = qualityMenuExpanded,
                        onDismissRequest = { qualityMenuExpanded = false },
                        containerColor = Color(0xFF212121)
                    ) {
                        val currentLabel = selectedVariant?.resolutionLabel ?: sources?.resolutionLabel
                        sources?.availableVariants.orEmpty().forEach { variant ->
                            val selected = selectedVariant?.height == variant.height ||
                                (selectedVariant == null && currentLabel == variant.resolutionLabel)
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
                        if ((sources?.availableVariants?.maxOfOrNull { it.height } ?: 0) <= 360) {
                            HorizontalDivider(color = Color(0xFF333333))
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (isEnrichingSources) "Buscando calidad HD..." else "Buscar calidad HD",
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
                if (sources != null) {
                    Box {
                        TextButton(onClick = { audioMenuExpanded = true }) {
                            Icon(
                                Icons.Rounded.Translate,
                                contentDescription = "Idioma de audio",
                                tint = PlexohColors.ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = activeAudioTrack?.displayName ?: "Audio",
                                color = PlexohColors.ElectricCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DropdownMenu(
                            expanded = audioMenuExpanded,
                            onDismissRequest = { audioMenuExpanded = false },
                            containerColor = Color(0xFF212121)
                        ) {
                            sources.availableAudioTracks.forEach { track ->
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
                            if (sources.availableAudioTracks.size <= 1) {
                                if (sources.availableAudioTracks.isNotEmpty()) HorizontalDivider(color = Color(0xFF333333))
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isEnrichingSources) "Buscando pistas de audio..." else "Buscar más pistas de audio",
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
                        }
                    }
                }
                Box {
                    TextButton(onClick = { speedMenuExpanded = true }) {
                        Text("${playbackSpeed}x", color = PlexohColors.ElectricCyan)
                    }
                    DropdownMenu(
                        expanded = speedMenuExpanded,
                        onDismissRequest = { speedMenuExpanded = false },
                        containerColor = Color(0xFF212121)
                    ) {
                        listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { speed ->
                            DropdownMenuItem(
                                text = { Text("${speed}x", color = Color.White) },
                                onClick = {
                                    onSpeedChange(speed)
                                    speedMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Box {
                    IconButton(onClick = {
                        if ((sources?.subtitles?.size ?: 0) > 1 && subtitlesEnabled) {
                            subtitleMenuExpanded = true
                        } else {
                            onToggleSubtitles()
                        }
                    }) {
                        Icon(
                            Icons.Rounded.ClosedCaption,
                            "Subtítulos",
                            tint = if (subtitlesEnabled) PlexohColors.ElectricCyan else Color.White
                        )
                    }
                    DropdownMenu(
                        expanded = subtitleMenuExpanded,
                        onDismissRequest = { subtitleMenuExpanded = false },
                        containerColor = Color(0xFF212121)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Desactivar subtítulos", color = Color.White) },
                            onClick = {
                                if (subtitlesEnabled) onToggleSubtitles()
                                subtitleMenuExpanded = false
                            }
                        )
                        sources?.subtitles.orEmpty().forEach { sub ->
                            val selected = subtitlesEnabled && activeSubtitleLanguage.equals(sub.languageTag, ignoreCase = true)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (sub.isAutoGenerated) "${sub.displayName} (auto)" else sub.displayName,
                                        color = if (selected) PlexohColors.ElectricCyan else Color.White
                                    )
                                },
                                onClick = {
                                    onSelectSubtitleLanguage(sub.languageTag)
                                    subtitleMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                IconButton(onClick = onToggleMute) {
                    Icon(
                        if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        if (isMuted) "Activar sonido" else "Silenciar",
                        tint = if (isMuted) PlexohColors.Warning else Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .combinedClickable(
                            enabled = !isPreparingCurrentDownload,
                            role = Role.Button,
                            onClick = { onDownload(item) },
                            onLongClick = { onOpenDownloadOptions(item) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPreparingCurrentDownload) {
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
                IconButton(onClick = { onSave(item) }) {
                    Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, "Agregar a playlist", tint = Color.White)
                }
                if (showLikes) {
                    IconButton(onClick = { onOpenDetails(1) }) {
                        Icon(Icons.Rounded.ThumbUp, "Detalles y estadísticas", tint = Color.White)
                    }
                }
                if (showComments) {
                    IconButton(onClick = { onOpenDetails(2) }) {
                        Icon(Icons.Rounded.ChatBubbleOutline, "Comentarios y detalles", tint = Color.White)
                    }
                }
                IconButton(onClick = { onOpenExternal(item.sourceUrl) }) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, "Abrir en YouTube", tint = Color.White)
                }
                if (isMusicContent) {
                    FilledTonalButton(
                        onClick = onSwitchToHeadphonesMode,
                        modifier = Modifier.testTag("video_headphones_mode_button"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = PlexohColors.ElectricCyan.copy(alpha = 0.16f),
                            contentColor = PlexohColors.ElectricCyan
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Headphones,
                            contentDescription = "Solo audio con auriculares",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Auriculares", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (allowPictureInPicture) {
                    IconButton(onClick = onEnterPictureInPicture) {
                        Icon(Icons.Rounded.PictureInPictureAlt, "Picture-in-Picture", tint = Color.White)
                    }
                }
                if (showShare) {
                    IconButton(onClick = { onShare(item) }) {
                        Icon(Icons.Rounded.Share, "Compartir", tint = Color.White)
                    }
                }
            }
        }
    }

    val relatedPaneContent: @Composable (Modifier) -> Unit = { paneModifier ->
        Column(modifier = paneModifier) {
            Text(
                "Videos relacionados",
                color = PlexohColors.ElectricCyan,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(related, key = ShortVideoItem::sourceUrl) { relatedItem ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .plexohTvFocusable(shape = RoundedCornerShape(10.dp))
                            .clickable { onSelectRelated(relatedItem) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = relatedItem.thumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.width(128.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(8.dp))
                        )
                        Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(relatedItem.title, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(relatedItem.author, color = PlexohColors.TextSecondary, style = MaterialTheme.typography.labelSmall)
                        }
                        val isPreparingRelated = relatedItem.sourceUrl in preparingDownloadUrls
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .plexohTvFocusable(shape = CircleShape, enabled = !isPreparingRelated)
                                .combinedClickable(
                                    enabled = !isPreparingRelated,
                                    role = Role.Button,
                                    onClick = { onDownload(relatedItem) },
                                    onLongClick = { onOpenDownloadOptions(relatedItem) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPreparingRelated) {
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
                            onClick = { onSave(relatedItem) },
                            modifier = Modifier.plexohTvFocusable(shape = CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, "Agregar a playlist", tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.plexohTvFocusable(shape = CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver a Videos", tint = Color.White)
            }
            Text(
                text = item.title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(
                onClick = onOpenOptions,
                modifier = Modifier.plexohTvFocusable(shape = CircleShape)
            ) {
                Icon(Icons.Rounded.Tune, "Opciones", tint = PlexohColors.ElectricCyan)
            }
            IconButton(
                onClick = castSelectedVideo,
                enabled = canCast,
                modifier = Modifier.plexohTvFocusable(shape = CircleShape, enabled = canCast)
            ) {
                Icon(Icons.Rounded.Cast, "Transmitir a TV", tint = PlexohColors.ElectricCyan)
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (maxWidth >= 720.dp) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.weight(1.35f).fillMaxHeight()) {
                        primaryPlaybackPane(true)
                    }
                    relatedPaneContent(Modifier.weight(0.85f).fillMaxHeight())
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    primaryPlaybackPane(false)
                    relatedPaneContent(Modifier.weight(1f).fillMaxWidth())
                }
            }
        }
    }
}
