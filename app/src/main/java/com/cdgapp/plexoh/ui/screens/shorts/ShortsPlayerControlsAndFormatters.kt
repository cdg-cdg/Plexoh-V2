package com.cdgapp.plexoh.ui.screens.shorts

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.cdgapp.plexoh.R
import com.cdgapp.plexoh.data.engines.newpipe.ShortVideoItem
import com.cdgapp.plexoh.data.playback.YouTubeHubPlaybackManager
import com.cdgapp.plexoh.domain.model.SponsorSegment
import com.cdgapp.plexoh.ui.components.plexohTvFocusable
import com.cdgapp.plexoh.ui.theme.PlexohColors
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Composable
internal fun PlayerGestureOverlay(
    modifier: Modifier,
    player: Player,
    enabled: Boolean,
    volumeGesturesEnabled: Boolean = true,
    onTap: (() -> Unit)? = null,
    onHoldSpeedChange: ((Boolean) -> Unit)? = null
) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnHoldSpeedChange by rememberUpdatedState(onHoldSpeedChange)
    val hasHoldSpeed = onHoldSpeedChange != null
    var seekHudSide by remember { mutableStateOf<Int?>(null) }
    var seekHudCounter by remember { mutableIntStateOf(0) }

    LaunchedEffect(seekHudCounter) {
        if (seekHudCounter > 0) {
            delay(650L)
            seekHudSide = null
        }
    }

    val gestureModifier = if (enabled) {
        Modifier
            .pointerInput(player, hasHoldSpeed) {
                var pressActive = false
                var longPressTriggered = false
                detectTapGestures(
                    onPress = {
                        pressActive = true
                        longPressTriggered = false
                        try {
                            tryAwaitRelease()
                        } finally {
                            pressActive = false
                            if (longPressTriggered) {
                                longPressTriggered = false
                                currentOnHoldSpeedChange?.invoke(false)
                            }
                        }
                    },
                    onLongPress = {
                        if (pressActive && hasHoldSpeed) {
                            longPressTriggered = true
                            currentOnHoldSpeedChange?.invoke(true)
                        }
                    },
                    onTap = { currentOnTap?.invoke() },
                    onDoubleTap = { offset ->
                        val isRewind = offset.x < size.width / 2f
                        val delta = if (isRewind) -10_000L else 10_000L
                        val duration = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
                        player.seekTo((player.currentPosition + delta).coerceIn(0L, duration))
                        seekHudSide = if (isRewind) -1 else 1
                        seekHudCounter++
                    }
                )
            }
            .then(
                if (volumeGesturesEnabled) {
                    Modifier.pointerInput(player, audioManager) {
                        var dragStartX = 0f
                        detectDragGestures(
                            onDragStart = { dragStartX = it.x },
                            onDrag = { change, dragAmount ->
                                if (dragStartX >= size.width / 2f) {
                                    val height = size.height.coerceAtLeast(1).toFloat()
                                    val adjustment = (-dragAmount.y / height).coerceIn(-0.15f, 0.15f)
                                    val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                    val nextVolume = (currentVolume + (adjustment * maxVolume).toInt())
                                        .coerceIn(0, maxVolume)
                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, nextVolume, 0)
                                    change.consume()
                                }
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
    } else {
        Modifier
    }

    Box(modifier = modifier.then(gestureModifier)) {
        AnimatedVisibility(
            visible = seekHudSide == -1,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 32.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.65f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Replay10, contentDescription = "-10s", tint = Color.White, modifier = Modifier.size(28.dp))
                    Text("-10s", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
        AnimatedVisibility(
            visible = seekHudSide == 1,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 32.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.65f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Forward10, contentDescription = "+10s", tint = Color.White, modifier = Modifier.size(28.dp))
                    Text("+10s", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
internal fun FullscreenVideoOverlay(
    title: String,
    sourceUrl: String,
    hasSources: Boolean,
    canCast: Boolean,
    isBuffering: Boolean,
    playbackState: Int,
    isPlaying: Boolean,
    isSpeedBoostActive: Boolean,
    gesturesEnabled: Boolean,
    activeAudioName: String?,
    playbackSpeed: Float,
    player: ExoPlayer,
    playbackManager: YouTubeHubPlaybackManager,
    onCast: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenOptions: () -> Unit,
    onHoldSpeedChange: (Boolean) -> Unit,
    onExitFullscreen: () -> Unit
) {
    var showFullscreenControls by remember(sourceUrl) { mutableStateOf(true) }
    BackHandler(onBack = onExitFullscreen)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.MediaPlayPause, Key.Spacebar -> {
                        showFullscreenControls = true
                        if (player.isPlaying) player.pause() else player.play()
                        true
                    }
                    Key.MediaFastForward -> {
                        showFullscreenControls = true
                        playbackManager.seekRelative(10_000L)
                        true
                    }
                    Key.MediaRewind -> {
                        showFullscreenControls = true
                        playbackManager.seekRelative(-10_000L)
                        true
                    }
                    Key.DirectionRight -> {
                        if (!showFullscreenControls && isPlaying) {
                            showFullscreenControls = true
                            playbackManager.seekRelative(10_000L)
                            true
                        } else {
                            false
                        }
                    }
                    Key.DirectionLeft -> {
                        if (!showFullscreenControls && isPlaying) {
                            showFullscreenControls = true
                            playbackManager.seekRelative(-10_000L)
                            true
                        } else {
                            false
                        }
                    }
                    Key.DirectionCenter, Key.Enter, Key.NumPadEnter, Key.DirectionUp, Key.DirectionDown -> {
                        if (!showFullscreenControls && isPlaying) {
                            showFullscreenControls = true
                            true
                        } else {
                            false
                        }
                    }
                    else -> false
                }
            }
    ) {
        key("fullscreen", player) {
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
            onTap = { showFullscreenControls = !showFullscreenControls },
            onHoldSpeedChange = onHoldSpeedChange
        )
        if (hasSources && isBuffering && playbackState == Player.STATE_BUFFERING) {
            CircularProgressIndicator(
                color = PlexohColors.ElectricCyan,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        if (isSpeedBoostActive) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 14.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, PlexohColors.ElectricCyan.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "2.0x >>",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = PlexohColors.ElectricCyan,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        AnimatedVisibility(
            visible = showFullscreenControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)))
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onCast,
                        enabled = canCast,
                        modifier = Modifier.plexohTvFocusable(shape = CircleShape, enabled = canCast)
                    ) {
                        Icon(Icons.Rounded.Cast, "Transmitir a TV", tint = PlexohColors.ElectricCyan)
                    }
                    IconButton(
                        onClick = onToggleOrientation,
                        modifier = Modifier.plexohTvFocusable(shape = CircleShape)
                    ) {
                        Icon(Icons.Rounded.ScreenRotation, "Rotar pantalla", tint = Color.White)
                    }
                    IconButton(
                        onClick = onOpenOptions,
                        modifier = Modifier.plexohTvFocusable(shape = CircleShape)
                    ) {
                        Icon(Icons.Rounded.Tune, "Opciones de reproducción", tint = Color.White)
                    }
                    IconButton(
                        onClick = onExitFullscreen,
                        modifier = Modifier.plexohTvFocusable(shape = CircleShape)
                    ) {
                        Icon(Icons.Rounded.FullscreenExit, "Salir de pantalla completa", tint = Color.White)
                    }
                }
                IconButton(
                    onClick = { if (player.isPlaying) player.pause() else player.play() },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(64.dp)
                        .clip(CircleShape)
                        .plexohTvFocusable(shape = CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(
                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        "Reproducir o pausar",
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }
                FullscreenVideoSeekSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))))
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    playbackManager = playbackManager,
                    player = player,
                    videoUrl = sourceUrl,
                    hasSources = hasSources,
                    activeAudioName = activeAudioName,
                    playbackSpeed = playbackSpeed,
                    onOpenOptions = onOpenOptions
                )
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
internal fun FullscreenVideoSeekSection(
    modifier: Modifier = Modifier,
    playbackManager: YouTubeHubPlaybackManager,
    player: ExoPlayer,
    videoUrl: String,
    hasSources: Boolean,
    activeAudioName: String?,
    playbackSpeed: Float,
    onOpenOptions: () -> Unit
) {
    val progressTriple by remember(playbackManager) {
        playbackManager.state
            .map { Triple(it.positionMillis, it.durationMillis, it.bufferedPositionMillis) }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(
        initialValue = Triple(0L, 0L, 0L)
    )
    val (positionMs, durationMs, bufferedMs) = progressTriple
    var isUserSeeking by remember(videoUrl) { mutableStateOf(false) }
    var pendingSeek by remember(videoUrl) { mutableFloatStateOf(0f) }
    val seekValue = if (isUserSeeking) {
        pendingSeek
    } else if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    val bufferedFraction = if (durationMs > 0L) {
        (bufferedMs.toFloat() / durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(modifier = modifier) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .height(4.dp)
            ) {
                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.24f),
                    cornerRadius = radius
                )
                if (bufferedFraction > 0f) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.62f),
                        size = Size(width = size.width * bufferedFraction, height = size.height),
                        cornerRadius = radius
                    )
                }
            }
            Slider(
                value = seekValue.coerceIn(0f, 1f),
                onValueChange = {
                    pendingSeek = it
                    isUserSeeking = true
                },
                onValueChangeFinished = {
                    player.seekTo((pendingSeek * durationMs).toLong())
                    isUserSeeking = false
                },
                enabled = durationMs > 0L,
                colors = SliderDefaults.colors(
                    thumbColor = PlexohColors.ElectricCyan,
                    activeTrackColor = PlexohColors.ElectricCyan,
                    inactiveTrackColor = Color.Transparent,
                    disabledInactiveTrackColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${formatPlaybackTime(positionMs)} / ${formatPlaybackTime(durationMs)}",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hasSources) {
                    TextButton(onClick = onOpenOptions) {
                        Icon(Icons.Rounded.Translate, null, tint = PlexohColors.ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(activeAudioName ?: "Audio", color = PlexohColors.ElectricCyan)
                    }
                }
                TextButton(onClick = onOpenOptions) {
                    Text("${playbackSpeed}x", color = PlexohColors.ElectricCyan)
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
internal fun PortraitVideoSeekSection(
    playbackManager: YouTubeHubPlaybackManager,
    player: ExoPlayer,
    videoUrl: String,
    isPlaying: Boolean,
    sponsorSegments: List<SponsorSegment>,
    canPlayNext: Boolean,
    onPlayNext: () -> Unit
) {
    val progressTriple by remember(playbackManager) {
        playbackManager.state
            .map { Triple(it.positionMillis, it.durationMillis, it.bufferedPositionMillis) }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(
        initialValue = Triple(0L, 0L, 0L)
    )
    val (positionMs, durationMs, bufferedMs) = progressTriple
    var isUserSeeking by remember(videoUrl) { mutableStateOf(false) }
    var pendingSeek by remember(videoUrl) { mutableFloatStateOf(0f) }
    val seekValue = if (isUserSeeking) {
        pendingSeek
    } else if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    val bufferedFraction = if (durationMs > 0L) {
        (bufferedMs.toFloat() / durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .height(4.dp)
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                cornerRadius = radius
            )
            if (bufferedFraction > 0f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.62f),
                    size = Size(width = size.width * bufferedFraction, height = size.height),
                    cornerRadius = radius
                )
            }
        }
        Slider(
            value = seekValue.coerceIn(0f, 1f),
            onValueChange = {
                pendingSeek = it
                isUserSeeking = true
            },
            onValueChangeFinished = {
                player.seekTo((pendingSeek * durationMs).toLong())
                isUserSeeking = false
            },
            enabled = durationMs > 0L,
            colors = SliderDefaults.colors(
                thumbColor = PlexohColors.ElectricCyan,
                activeTrackColor = PlexohColors.ElectricCyan,
                inactiveTrackColor = Color.Transparent,
                disabledInactiveTrackColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
    if (durationMs > 0L && sponsorSegments.isNotEmpty()) {
        val sponsorMarkerColor = PlexohColors.Success
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .padding(horizontal = 8.dp)
        ) {
            drawRect(color = Color.White.copy(alpha = 0.14f))
            sponsorSegments.forEach { seg ->
                val startFraction = (seg.startMillis.toFloat() / durationMs).coerceIn(0f, 1f)
                val endFraction = (seg.endMillis.toFloat() / durationMs).coerceIn(startFraction, 1f)
                val width = ((endFraction - startFraction) * size.width).coerceAtLeast(3.dp.toPx())
                drawRect(
                    color = sponsorMarkerColor,
                    topLeft = Offset(startFraction * size.width, 0f),
                    size = Size(width, size.height)
                )
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(formatPlaybackTime(positionMs), color = PlexohColors.TextSecondary, style = MaterialTheme.typography.labelSmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { player.seekTo((player.currentPosition - 10_000L).coerceAtLeast(0L)) }) {
                Icon(Icons.Rounded.Replay10, "Retroceder 10 segundos", tint = Color.White)
            }
            IconButton(onClick = { if (player.isPlaying) player.pause() else player.play() }) {
                Icon(
                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    "Reproducir o pausar",
                    tint = PlexohColors.ElectricCyan
                )
            }
            IconButton(onClick = {
                val end = durationMs.takeIf { it > 0L } ?: Long.MAX_VALUE
                player.seekTo((player.currentPosition + 10_000L).coerceAtMost(end))
            }) {
                Icon(Icons.Rounded.Forward10, "Avanzar 10 segundos", tint = Color.White)
            }
            IconButton(onClick = onPlayNext, enabled = canPlayNext) {
                Icon(Icons.Rounded.SkipNext, "Siguiente video", tint = Color.White)
            }
        }
        Text(formatPlaybackTime(durationMs), color = PlexohColors.TextSecondary, style = MaterialTheme.typography.labelSmall)
    }
}

@OptIn(UnstableApi::class)
@Composable
internal fun ShortPageProgressRow(
    playbackManager: YouTubeHubPlaybackManager,
    onSeekTo: (Long) -> Unit
) {
    val progressTriple by remember(playbackManager) {
        playbackManager.state
            .map { Triple(it.positionMillis, it.durationMillis, it.bufferedPositionMillis) }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(
        initialValue = Triple(0L, 0L, 0L)
    )
    val (positionMs, durationMs, bufferedMs) = progressTriple
    if (durationMs <= 0L) return

    Spacer(Modifier.height(8.dp))
    val progress = (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    val bufferedFraction = (bufferedMs.toFloat() / durationMs).coerceIn(0f, 1f)
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "${formatPlaybackTime(positionMs)} / ${formatPlaybackTime(durationMs)}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 11.sp,
            modifier = Modifier
                .align(Alignment.End)
                .padding(bottom = 2.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .height(3.dp)
            ) {
                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.24f),
                    cornerRadius = radius
                )
                if (bufferedFraction > 0f) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.64f),
                        size = Size(width = size.width * bufferedFraction, height = size.height),
                        cornerRadius = radius
                    )
                }
            }
            Slider(
                value = progress,
                onValueChange = { fraction -> onSeekTo((fraction * durationMs).toLong()) },
                colors = SliderDefaults.colors(
                    thumbColor = PlexohColors.ElectricCyan,
                    activeTrackColor = PlexohColors.ElectricCyan,
                    inactiveTrackColor = Color.Transparent,
                    disabledInactiveTrackColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
            )
        }
    }
}

internal fun formatDuration(durationSeconds: Long): String {
    val seconds = durationSeconds.coerceAtLeast(0)
    return "%d:%02d".format(Locale.US, seconds / 60, seconds % 60)
}

internal fun formatViewCount(views: Long): String = when {
    views >= 1_000_000 -> "%.1f M".format(Locale.getDefault(), views / 1_000_000.0)
    views >= 1_000 -> "%.1f mil".format(Locale.getDefault(), views / 1_000.0)
    else -> views.toString()
}

internal fun formatPlaybackTime(positionMillis: Long): String {
    val totalSeconds = (positionMillis.coerceAtLeast(0L) / 1000L).toInt()
    return "%d:%02d".format(Locale.US, totalSeconds / 60, totalSeconds % 60)
}

internal fun openYouTubeAction(
    context: Context,
    url: String,
    onError: (String) -> Unit
) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (error: ActivityNotFoundException) {
        onError("No hay una aplicación disponible para abrir YouTube: ${error.message}")
    }
}

internal fun shareVideo(
    context: Context,
    item: ShortVideoItem,
    onError: (String) -> Unit
) {
    try {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, item.title)
            putExtra(Intent.EXTRA_TEXT, "${item.title}\n${item.sourceUrl}")
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartir video"))
    } catch (error: ActivityNotFoundException) {
        onError("No se pudo abrir el menú para compartir: ${error.message}")
    }
}
