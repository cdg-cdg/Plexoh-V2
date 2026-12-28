package com.cdgapp.plexoh.ui.screens.shorts

import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import com.cdgapp.plexoh.data.cast.GoogleDlnaScreencastProvider
import com.cdgapp.plexoh.data.engines.newpipe.ShortVideoItem
import com.cdgapp.plexoh.data.local.HeaderJsonCodec
import com.cdgapp.plexoh.data.playback.MediaMimeResolver
import com.cdgapp.plexoh.data.playback.YouTubeHubPlaybackState
import com.cdgapp.plexoh.data.preferences.FollowedYouTubeChannel
import com.cdgapp.plexoh.data.preferences.YouTubeHubTab
import com.cdgapp.plexoh.domain.model.WatchLaterItem
import com.cdgapp.plexoh.ui.components.YouTubeHubMiniBar
import com.cdgapp.plexoh.ui.state.LocalActivityCoordinator
import com.cdgapp.plexoh.ui.theme.PlexohColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun ShortsScreen(
    onBack: () -> Unit,
    viewModel: ShortsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playlistNames by viewModel.playlistNames.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val savedYouTubeItems by viewModel.savedYouTubeItems.collectAsStateWithLifecycle()
    val hubPlaybackState by remember(viewModel.youtubeHubPlaybackManager) {
        viewModel.youtubeHubPlaybackManager.state
            .map { it.copy(positionMillis = 0L, bufferedPositionMillis = 0L, durationMillis = 0L) }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(
        initialValue = YouTubeHubPlaybackState()
    )
    val forceAvcInSession by viewModel.youtubeHubPlaybackManager.forceAvcInSession.collectAsStateWithLifecycle()
    val preferAvcPlayback = forceAvcInSession || viewModel.shouldPreferAvcPlayback()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val activityCoordinator = LocalActivityCoordinator.current
    val isInPipMode by activityCoordinator?.isInPipMode?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(false) }
    val globalPipEnabled = activityCoordinator?.appSettings?.collectAsStateWithLifecycle()?.value
        ?.enableGlobalPictureInPicture ?: false
    val pendingHubLaunch by activityCoordinator?.pendingYouTubeHubLaunch?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(null) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val screenScope = rememberCoroutineScope()

    var isPausedByUser by remember { mutableStateOf(false) }
    var isHoldSpeedBoost by remember { mutableStateOf(false) }
    var optionsTarget by remember { mutableStateOf<ShortVideoItem?>(null) }
    var onShortEndedHandler by remember { mutableStateOf<(() -> Unit)?>(null) }
    val currentShortEndedHandler by rememberUpdatedState(onShortEndedHandler)
    var shortsCategoriesExpanded by remember { mutableStateOf(false) }
    var shortsChannelsExpanded by remember { mutableStateOf(false) }
    val directQualityLabel = viewModel.effectiveDirectDownloadQuality(uiState)?.label

    val exoPlayer = viewModel.youtubeHubPlaybackManager.player

    LaunchedEffect(pendingHubLaunch?.requestId) {
        val req = pendingHubLaunch ?: return@LaunchedEffect
        viewModel.openExternalYouTubeQueue(req.items, req.startIndex)
        activityCoordinator?.consumePendingYouTubeHubLaunch()
    }

    var showBackgroundPlayExitDialog by remember { mutableStateOf(false) }

    fun executeExit(keepPlaying: Boolean) {
        if (!keepPlaying) {
            viewModel.youtubeHubPlaybackManager.clearNowPlaying()
        }
        viewModel.setBackgroundPlayPreference(keepPlaying, true)
        showBackgroundPlayExitDialog = false
        onBack()
    }

    val tryExitHub = {
        val playing = hubPlaybackState.nowPlaying != null
        if (playing) {
            val settings = uiState.hubSettings
            if (!settings.backgroundPlayPromptAnswered) {
                showBackgroundPlayExitDialog = true
            } else {
                executeExit(settings.backgroundPlayEnabled)
            }
        } else {
            onBack()
        }
    }

    BackHandler(enabled = true) {
        when {
            drawerState.isOpen -> screenScope.launch { drawerState.close() }
            optionsTarget != null -> optionsTarget = null
            uiState.showSettings -> viewModel.toggleSettings()
            uiState.selectedVideo != null -> viewModel.closeSelectedVideo()
            uiState.drawerSection != YouTubeHubDrawerSection.VIDEOS && uiState.drawerSection != YouTubeHubDrawerSection.SHORTS -> {
                viewModel.selectDrawerSection(YouTubeHubDrawerSection.VIDEOS)
            }
            else -> {
                tryExitHub()
            }
        }
    }

    LaunchedEffect(uiState.settingsLoaded) {
        if (uiState.settingsLoaded && viewModel.youtubeHubPlaybackManager.state.value.nowPlaying != null) {
            viewModel.restoreActivePlayback()
        }
    }

    LaunchedEffect(uiState.selectedTab, uiState.selectedVideo) {
        isHoldSpeedBoost = false
        viewModel.setTemporarySpeedBoost(false)
        shortsCategoriesExpanded = false
        shortsChannelsExpanded = false
    }

    LaunchedEffect(shortsCategoriesExpanded) {
        if (shortsCategoriesExpanded) {
            delay(6_000L)
            shortsCategoriesExpanded = false
        }
    }

    LaunchedEffect(shortsChannelsExpanded) {
        if (shortsChannelsExpanded) {
            delay(6_000L)
            shortsChannelsExpanded = false
        }
    }

    val backgroundPlaybackEnabled = rememberUpdatedState(uiState.hubSettings.backgroundPlayback)
    val isInPipModeState = rememberUpdatedState(isInPipMode)
    val isShortsTabState = rememberUpdatedState(uiState.selectedTab == YouTubeHubTab.SHORTS)
    val hasSelectedVideoState = rememberUpdatedState(uiState.selectedVideo != null)
    var pausedByLifecycle by remember { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    isHoldSpeedBoost = false
                    viewModel.setTemporarySpeedBoost(false)
                    viewModel.saveCurrentWatchProgress()
                    if (!backgroundPlaybackEnabled.value && !isInPipModeState.value) {
                        if (exoPlayer.isPlaying || exoPlayer.playWhenReady) {
                            pausedByLifecycle = true
                        }
                        exoPlayer.pause()
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (pausedByLifecycle && !isPausedByUser && (isShortsTabState.value || hasSelectedVideoState.value)) {
                        exoPlayer.play()
                    }
                    pausedByLifecycle = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val autoPlayNextState = rememberUpdatedState(uiState.hubSettings.autoPlayNextVideo)
    val autoAdvanceShortsState = rememberUpdatedState(uiState.hubSettings.autoAdvanceShorts)
    val selectedTabState = rememberUpdatedState(uiState.selectedTab)
    val selectedVideoState = rememberUpdatedState(uiState.selectedVideo)
    DisposableEffect(exoPlayer, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    if (selectedTabState.value == YouTubeHubTab.VIDEOS &&
                        selectedVideoState.value != null &&
                        autoPlayNextState.value
                    ) {
                        viewModel.playNextRelatedVideo()
                    } else if (selectedTabState.value == YouTubeHubTab.SHORTS &&
                        autoAdvanceShortsState.value
                    ) {
                        val isForeground = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
                        if (isForeground) {
                            currentShortEndedHandler?.invoke()
                        } else {
                            viewModel.advanceShortInBackground()
                        }
                    }
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    LaunchedEffect(
        uiState.selectedVideo,
        uiState.selectedTab,
        uiState.items.size,
        uiState.hubSettings.pictureInPicture,
        globalPipEnabled
    ) {
        val isShortsMode = uiState.selectedTab == YouTubeHubTab.SHORTS && uiState.selectedVideo == null
        val hasActiveVideo = uiState.selectedVideo != null ||
            (isShortsMode && uiState.items.isNotEmpty())
        activityCoordinator?.setPipAspectRatio(
            width = if (isShortsMode) 9 else 16,
            height = if (isShortsMode) 16 else 9
        )
        activityCoordinator?.setCanEnterPipOnLeave(
            hasActiveVideo && (uiState.hubSettings.pictureInPicture || globalPipEnabled)
        )
    }

    DisposableEffect(activityCoordinator) {
        onDispose {
            activityCoordinator?.setCanEnterPipOnLeave(false)
            activityCoordinator?.setPipAspectRatio(16, 9)
        }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeFeedback()
    }

    LaunchedEffect(hubPlaybackState.errorMessage) {
        val error = hubPlaybackState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar("Error de reproducción: $error")
        viewModel.youtubeHubPlaybackManager.consumeError()
    }

    val isShortsFeedActive = uiState.drawerSection == YouTubeHubDrawerSection.SHORTS &&
        uiState.selectedVideo == null
    val hubFeedBackground = if (isShortsFeedActive) Color.Black else Color(0xFF0F0F0F)
    val showTopHeader = !isInPipMode && uiState.selectedVideo == null

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = uiState.selectedVideo == null && !isInPipMode,
        drawerContent = {
            YouTubeHubNavigationDrawerSheet(
                activeSection = uiState.drawerSection,
                followedCount = uiState.hubSettings.followedChannels.size,
                savedCount = savedYouTubeItems.size,
                historyCount = watchHistory.size,
                onSelectSection = { section ->
                    viewModel.selectDrawerSection(section)
                    screenScope.launch { drawerState.close() }
                },
                onOpenSettings = {
                    screenScope.launch { drawerState.close() }
                    viewModel.toggleSettings()
                },
                onExitHub = {
                    screenScope.launch { drawerState.close() }
                    tryExitHub()
                }
            )
        }
    ) {
        Scaffold(
            containerColor = hubFeedBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .background(hubFeedBackground)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (showTopHeader && !isShortsFeedActive) {
                        YouTubeHubTopBar(
                            isSolidBar = true,
                            uiState = uiState,
                            onOpenDrawer = { screenScope.launch { drawerState.open() } },
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onSelectDrawerSection = viewModel::selectDrawerSection,
                            onPerformSearch = viewModel::performSearch,
                            onLoadCategory = viewModel::loadCategory
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(hubFeedBackground)
                    ) {
                        when {
                            uiState.drawerSection == YouTubeHubDrawerSection.CHANNELS -> {
                                YouTubeHubChannelsSectionView(
                                    channels = uiState.hubSettings.followedChannels,
                                    hasMiniPlayer = hubPlaybackState.nowPlaying != null,
                                    onSelectChannel = { ch ->
                                        viewModel.loadFollowedChannel(ch)
                                        viewModel.selectDrawerSection(YouTubeHubDrawerSection.VIDEOS)
                                    },
                                    onUnfollow = { ch ->
                                        viewModel.toggleFollowChannel(ch.url, ch.name, ch.avatarUrl)
                                    }
                                )
                            }

                            uiState.drawerSection == YouTubeHubDrawerSection.SAVED -> {
                                YouTubeHubSavedSectionView(
                                    items = savedYouTubeItems,
                                    hasMiniPlayer = hubPlaybackState.nowPlaying != null,
                                    onPlayItem = { index ->
                                        val mapped = savedYouTubeItems.map { entity ->
                                            WatchLaterItem(
                                                id = entity.id,
                                                title = entity.title,
                                                streamUrl = entity.streamUrl,
                                                pageUrl = entity.pageUrl,
                                                headers = HeaderJsonCodec.decode(entity.headersJson),
                                                protocol = entity.protocol,
                                                resolution = entity.resolution,
                                                playlistName = entity.playlistName,
                                                addedAtMillis = entity.addedAtMillis,
                                                platform = entity.platform,
                                                durationSeconds = entity.durationSeconds
                                            )
                                        }
                                        viewModel.openExternalYouTubeQueue(mapped, index)
                                    },
                                    onDeleteItem = viewModel::deleteSavedYouTubeItem
                                )
                            }

                            uiState.drawerSection == YouTubeHubDrawerSection.HISTORY -> {
                                YouTubeHubHistorySectionView(
                                    history = watchHistory,
                                    hasMiniPlayer = hubPlaybackState.nowPlaying != null,
                                    onPlayEntry = { entry ->
                                        val item = ShortVideoItem(
                                            sourceUrl = entry.sourceUrl,
                                            title = entry.title,
                                            author = entry.author,
                                            thumbnailUrl = entry.thumbnailUrl,
                                            durationSeconds = entry.durationSeconds,
                                            isShort = entry.isShort
                                        )
                                        if (entry.isShort) {
                                            val wl = WatchLaterItem(
                                                id = entry.sourceUrl,
                                                title = entry.title,
                                                streamUrl = entry.sourceUrl,
                                                pageUrl = entry.sourceUrl,
                                                headers = emptyMap(),
                                                protocol = "YouTube Hub",
                                                resolution = null,
                                                playlistName = "Historial",
                                                addedAtMillis = entry.watchedAtMillis,
                                                platform = "YOUTUBE",
                                                durationSeconds = entry.durationSeconds
                                            )
                                            viewModel.openExternalYouTubeQueue(listOf(wl), 0)
                                        } else {
                                            viewModel.selectDrawerSection(YouTubeHubDrawerSection.VIDEOS)
                                            viewModel.selectVideo(item)
                                        }
                                    },
                                    onClearHistory = viewModel::clearWatchHistory
                                )
                            }

                            uiState.isLoading &&
                                uiState.selectedVideo == null &&
                                uiState.pendingShortPageUrl == null -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(color = PlexohColors.ElectricCyan)
                                    Text(
                                        text = uiState.activeChannelName?.let { "Cargando $it..." }
                                            ?: "Abriendo YouTube Hub...",
                                        color = Color.White
                                    )
                                }
                            }

                            uiState.items.isEmpty() -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = uiState.errorMessage ?: "Sin resultados",
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = {
                                            val chUrl = uiState.activeChannelUrl
                                            val chName = uiState.activeChannelName
                                            if (chUrl != null && chName != null) {
                                                viewModel.loadFollowedChannel(FollowedYouTubeChannel(chUrl, chName))
                                            } else {
                                                viewModel.loadCategory(uiState.selectedQuery)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PlexohColors.ElectricCyan)
                                    ) {
                                        Text("Reintentar", color = PlexohColors.OnCyan)
                                    }
                                }
                            }

                            else -> {
                                if (uiState.selectedTab == YouTubeHubTab.VIDEOS) {
                                    val selectedVideo = uiState.selectedVideo
                                    val selectedSources = selectedVideo?.let {
                                        uiState.resolvedSources[it.sourceUrl]
                                    }
                                    val selectedVariant = selectedSources?.let { sources ->
                                        uiState.selectedPlaybackVariant
                                            ?: preferredYouTubeVariant(
                                                sources = sources,
                                                quality = uiState.hubSettings.playbackQuality,
                                                preferAvc = preferAvcPlayback
                                            )
                                    }
                                    val activeAudioTrack = selectedVideo?.let { video ->
                                        selectedSources?.let { sources ->
                                            viewModel.resolveActiveAudioTrack(video.sourceUrl, sources, uiState)
                                        }
                                    }
                                    val activeUrl = selectedVariant?.videoUrl ?: selectedSources?.videoUrl

                                    LaunchedEffect(selectedVideo?.sourceUrl, activeUrl, activeAudioTrack?.id) {
                                        if (selectedVideo == null) {
                                            return@LaunchedEffect
                                        }
                                        isPausedByUser = false
                                        if (activeUrl == null) {
                                            if (hubPlaybackState.nowPlaying?.sourceUrl != selectedVideo.sourceUrl) {
                                                exoPlayer.pause()
                                            }
                                        } else {
                                            selectedSources?.let { sources ->
                                                val livePositionMs = if (hubPlaybackState.nowPlaying?.sourceUrl == selectedVideo.sourceUrl) {
                                                    exoPlayer.currentPosition.coerceAtLeast(0L)
                                                } else {
                                                    0L
                                                }
                                                viewModel.playHubVideo(
                                                    item = selectedVideo,
                                                    sources = sources,
                                                    variant = selectedVariant,
                                                    positionMillis = livePositionMs,
                                                    preservePositionForSameVideo = true
                                                )
                                            }
                                        }
                                    }

                                    if (selectedVideo == null) {
                                        val continueWatching = remember(watchHistory) {
                                            watchHistory.filterNot { it.isShort }.take(12)
                                        }
                                        VideoResultsList(
                                            items = uiState.items,
                                            continueWatching = continueWatching,
                                            topContentPadding = 0.dp,
                                            hasMiniPlayer = hubPlaybackState.nowPlaying != null,
                                            directQualityLabel = directQualityLabel,
                                            preparingDownloadUrls = uiState.preparingDownloadUrls,
                                            showLikes = uiState.hubSettings.showLikesInVideos,
                                            showComments = uiState.hubSettings.showCommentsInVideos,
                                            showShare = uiState.hubSettings.showShareInVideos,
                                            onSelect = viewModel::selectVideo,
                                            onSelectHistory = { entry ->
                                                viewModel.selectVideo(
                                                    ShortVideoItem(
                                                        sourceUrl = entry.sourceUrl,
                                                        title = entry.title,
                                                        author = entry.author,
                                                        thumbnailUrl = entry.thumbnailUrl,
                                                        durationSeconds = entry.durationSeconds,
                                                        isShort = entry.isShort
                                                    )
                                                )
                                            },
                                            onClearHistory = viewModel::clearWatchHistory,
                                            onVisibleStartChanged = viewModel::ensureVideoFeedItemsPreloaded,
                                            onReachEnd = viewModel::maybeLoadNextVideoPage,
                                            onDownload = viewModel::handleDownloadClick,
                                            onOpenDownloadOptions = viewModel::openDownloadOptions,
                                            onSave = viewModel::openPlaylistDialog,
                                            onOpenDetails = { item, tab -> viewModel.openDetailsSheet(item, tab) },
                                            onShare = { item -> shareVideo(context, item, viewModel::notifyMessage) }
                                        )
                                    } else {
                                        val isFollowing = selectedSources?.uploaderUrl?.let { chUrl ->
                                            uiState.hubSettings.followedChannels.any {
                                                it.url.equals(chUrl, ignoreCase = true)
                                            }
                                        } ?: false
                                        VideoPlaybackContent(
                                            item = selectedVideo,
                                            sources = selectedSources,
                                            selectedVariant = selectedVariant,
                                            activeAudioTrack = activeAudioTrack,
                                            activeSubtitleLanguage = uiState.selectedSubtitleLanguages[selectedVideo.sourceUrl]
                                                ?: hubPlaybackState.activeSubtitleLanguage,
                                            isResolving = selectedVideo.sourceUrl in uiState.resolvingUrls,
                                            isEnrichingSources = selectedVideo.sourceUrl in uiState.enrichingUrls,
                                            isBuffering = hubPlaybackState.isBuffering,
                                            playbackState = hubPlaybackState.playbackState,
                                            isPlaying = hubPlaybackState.isPlaying,
                                            playbackError = uiState.playbackErrors[selectedVideo.sourceUrl],
                                            isSpeedBoostActive = isHoldSpeedBoost,
                                            items = uiState.items,
                                            player = exoPlayer,
                                            playbackManager = viewModel.youtubeHubPlaybackManager,
                                            playbackSpeed = uiState.playbackSpeed,
                                            sponsorSegments = uiState.sponsorSegments[selectedVideo.sourceUrl].orEmpty(),
                                            subtitlesEnabled = uiState.hubSettings.subtitlesEnabled,
                                            isMuted = hubPlaybackState.isMuted,
                                            isFollowingChannel = isFollowing,
                                            directQualityLabel = directQualityLabel,
                                            preparingDownloadUrls = uiState.preparingDownloadUrls,
                                            onBack = viewModel::closeSelectedVideo,
                                            onRetry = { viewModel.retryShortPlayback(selectedVideo.sourceUrl) },
                                            onSelectRelated = viewModel::selectVideo,
                                            onSelectVariant = viewModel::selectPlaybackVariant,
                                            onSelectAudioTrack = { track ->
                                                viewModel.selectAudioTrack(selectedVideo.sourceUrl, track)
                                            },
                                            onEnrichSources = {
                                                viewModel.enrichAudioTracksAndVariants(selectedVideo.sourceUrl)
                                            },
                                            onSelectSubtitleLanguage = { lang ->
                                                viewModel.selectSubtitleLanguage(selectedVideo.sourceUrl, lang)
                                            },
                                            onSpeedChange = viewModel::setPlaybackSpeed,
                                            onHoldSpeedChange = { boosted ->
                                                isHoldSpeedBoost = boosted
                                                viewModel.setTemporarySpeedBoost(boosted)
                                            },
                                            onToggleSubtitles = {
                                                viewModel.setSubtitlesEnabled(!uiState.hubSettings.subtitlesEnabled)
                                            },
                                            onToggleMute = viewModel::toggleMute,
                                            onOpenOptions = { optionsTarget = selectedVideo },
                                            onPlayNext = {
                                                if (!viewModel.playNextRelatedVideo()) {
                                                    viewModel.notifyMessage("No hay más videos en la cola")
                                                }
                                            },
                                            onToggleFollow = {
                                                viewModel.toggleFollowChannel(
                                                    channelUrl = selectedSources?.uploaderUrl,
                                                    channelName = selectedVideo.author,
                                                    avatarUrl = selectedVideo.authorAvatarUrl
                                                )
                                            },
                                            onOpenDetails = { tab ->
                                                viewModel.openDetailsSheet(selectedVideo, tab)
                                            },
                                            allowPictureInPicture = uiState.hubSettings.pictureInPicture || globalPipEnabled,
                                            gesturesEnabled = uiState.hubSettings.playerGestures,
                                            isMusicContent = !selectedVideo.isShort &&
                                                (selectedVideo.isMusicContent || selectedSources?.isMusicContent == true),
                                            showLikes = uiState.hubSettings.showLikesInVideos,
                                            showComments = uiState.hubSettings.showCommentsInVideos,
                                            showShare = uiState.hubSettings.showShareInVideos,
                                            onSwitchToHeadphonesMode = {
                                                viewModel.switchToAudioOnlyHeadphonesMode(selectedVideo)
                                            },
                                            onEnterPictureInPicture = { activityCoordinator?.requestEnterPip() },
                                            onDownload = viewModel::handleDownloadClick,
                                            onOpenDownloadOptions = viewModel::openDownloadOptions,
                                            onSave = viewModel::openPlaylistDialog,
                                            onOpenExternal = { url -> openYouTubeAction(context, url, viewModel::notifyMessage) },
                                            onShare = { item -> shareVideo(context, item, viewModel::notifyMessage) }
                                        )
                                    }
                                } else {
                                    val pagerState = rememberPagerState(pageCount = { uiState.items.size })
                                    val coroutineScope = rememberCoroutineScope()
                                    var skipNextAutoPlayForUrl by remember { mutableStateOf<String?>(null) }
                                    val currentItem = uiState.items.getOrNull(pagerState.currentPage)
                                    val currentSources = currentItem?.let { uiState.resolvedSources[it.sourceUrl] }
                                    val currentActiveAudio = currentItem?.let { item ->
                                        currentSources?.let { sources ->
                                            viewModel.resolveActiveAudioTrack(item.sourceUrl, sources, uiState)
                                        }
                                    }
                                    val preferredShortVariant = currentItem?.let { item ->
                                        currentSources?.let { sources ->
                                            uiState.selectedShortVariants[item.sourceUrl]
                                                ?: preferredYouTubeVariant(
                                                    sources = sources,
                                                    quality = uiState.hubSettings.playbackQuality,
                                                    preferMuxedForInstantStart = currentActiveAudio == null || currentActiveAudio.isOriginal,
                                                    preferAvc = preferAvcPlayback
                                                )
                                        }
                                    }

                                    SideEffect {
                                        onShortEndedHandler = {
                                            val nextPage = pagerState.currentPage + 1
                                            if (nextPage < uiState.items.size) {
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(nextPage)
                                                }
                                            }
                                        }
                                    }

                                    DisposableEffect(Unit) {
                                        onDispose { onShortEndedHandler = null }
                                    }

                                    LaunchedEffect(uiState.pendingShortPageUrl, uiState.items) {
                                        val pendingUrl = uiState.pendingShortPageUrl ?: return@LaunchedEffect
                                        val targetIndex = uiState.items.indexOfFirst { it.sourceUrl == pendingUrl }
                                        if (targetIndex in uiState.items.indices) {
                                            if (hubPlaybackState.nowPlaying?.sourceUrl == pendingUrl) {
                                                skipNextAutoPlayForUrl = pendingUrl
                                            }
                                            if (targetIndex != pagerState.currentPage) {
                                                pagerState.scrollToPage(targetIndex)
                                            }
                                        }
                                        viewModel.consumePendingShortPage()
                                    }

                                    LaunchedEffect(pagerState.currentPage, uiState.items.size) {
                                        isPausedByUser = false
                                        isHoldSpeedBoost = false
                                        viewModel.setTemporarySpeedBoost(false)
                                        viewModel.ensureResolvedForPage(pagerState.currentPage)
                                    }

                                    LaunchedEffect(
                                        currentItem?.sourceUrl,
                                        currentSources,
                                        preferredShortVariant?.videoUrl,
                                        currentActiveAudio?.id
                                    ) {
                                        if (currentItem != null && skipNextAutoPlayForUrl == currentItem.sourceUrl) {
                                            skipNextAutoPlayForUrl = null
                                        } else if (currentSources == null) {
                                            if (hubPlaybackState.nowPlaying?.sourceUrl != currentItem?.sourceUrl) {
                                                exoPlayer.pause()
                                            }
                                        } else {
                                            currentItem?.let { item ->
                                                val isSamePlaying = hubPlaybackState.nowPlaying?.sourceUrl == item.sourceUrl &&
                                                    exoPlayer.playbackState != Player.STATE_ENDED
                                                viewModel.playHubVideo(
                                                    item = item,
                                                    sources = currentSources,
                                                    variant = preferredShortVariant,
                                                    positionMillis = if (isSamePlaying) {
                                                        exoPlayer.currentPosition.coerceAtLeast(0L)
                                                    } else {
                                                        0L
                                                    },
                                                    preservePositionForSameVideo = isSamePlaying
                                                )
                                            }
                                            if (isPausedByUser) exoPlayer.pause()
                                        }
                                    }

                                    VerticalPager(
                                        state = pagerState,
                                        beyondViewportPageCount = 1,
                                        modifier = Modifier.fillMaxSize()
                                    ) { page ->
                                        val item = uiState.items[page]
                                        val pageSources = uiState.resolvedSources[item.sourceUrl]
                                        val pageAudioTrack = pageSources?.let { sources ->
                                            viewModel.resolveActiveAudioTrack(item.sourceUrl, sources, uiState)
                                        }
                                        val pageVariant = pageSources?.let { sources ->
                                            uiState.selectedShortVariants[item.sourceUrl]
                                                ?: preferredYouTubeVariant(
                                                    sources = sources,
                                                    quality = uiState.hubSettings.playbackQuality,
                                                    preferMuxedForInstantStart = pageAudioTrack == null || pageAudioTrack.isOriginal,
                                                    preferAvc = preferAvcPlayback
                                                )
                                        }
                                        val isFollowing = pageSources?.uploaderUrl?.let { chUrl ->
                                            uiState.hubSettings.followedChannels.any {
                                                it.url.equals(chUrl, ignoreCase = true)
                                            }
                                        } ?: false
                                        ShortPageContent(
                                            item = item,
                                            isCurrentPage = page == pagerState.currentPage,
                                            isInPipMode = isInPipMode,
                                            exoPlayer = exoPlayer,
                                            resolvedSources = pageSources,
                                            activeVariant = pageVariant,
                                            activeAudioTrack = pageAudioTrack,
                                            firstFrameRenderedForUrl = hubPlaybackState.firstFrameRenderedForUrl,
                                            videoAspectRatio = hubPlaybackState.videoAspectRatio,
                                            isResolving = item.sourceUrl in uiState.resolvingUrls,
                                            isEnrichingSources = item.sourceUrl in uiState.enrichingUrls,
                                            isPreparingDownload = item.sourceUrl in uiState.preparingDownloadUrls,
                                            isBuffering = hubPlaybackState.isBuffering,
                                            playbackState = hubPlaybackState.playbackState,
                                            playbackError = uiState.playbackErrors[item.sourceUrl],
                                            isPaused = isPausedByUser,
                                            isMuted = hubPlaybackState.isMuted,
                                            subtitlesEnabled = uiState.hubSettings.subtitlesEnabled,
                                            autoAdvanceShorts = uiState.hubSettings.autoAdvanceShorts,
                                            playbackSpeed = uiState.playbackSpeed,
                                            isSpeedBoostActive = isHoldSpeedBoost,
                                            isFollowingChannel = isFollowing,
                                            playbackManager = viewModel.youtubeHubPlaybackManager,
                                            directQualityLabel = directQualityLabel,
                                            gesturesEnabled = uiState.hubSettings.playerGestures,
                                            showLikes = uiState.hubSettings.showLikesInShorts,
                                            showComments = uiState.hubSettings.showCommentsInShorts,
                                            showShare = uiState.hubSettings.showShareInShorts,
                                            allowPictureInPicture = uiState.hubSettings.pictureInPicture || globalPipEnabled,
                                            onEnterPictureInPicture = { activityCoordinator?.requestEnterPip() },
                                            onTogglePause = {
                                                isPausedByUser = !isPausedByUser
                                                if (isPausedByUser) exoPlayer.pause() else exoPlayer.play()
                                            },
                                            onToggleMute = viewModel::toggleMute,
                                            onToggleSubtitles = {
                                                viewModel.setSubtitlesEnabled(!uiState.hubSettings.subtitlesEnabled)
                                            },
                                            onToggleAutoAdvanceShorts = viewModel::setAutoAdvanceShorts,
                                            onToggleFollow = {
                                                viewModel.toggleFollowChannel(
                                                    channelUrl = pageSources?.uploaderUrl,
                                                    channelName = item.author,
                                                    avatarUrl = item.authorAvatarUrl
                                                )
                                            },
                                            onSelectVariant = { variant ->
                                                viewModel.selectShortVariant(item.sourceUrl, variant)
                                            },
                                            onSelectAudioTrack = { track ->
                                                viewModel.selectAudioTrack(item.sourceUrl, track)
                                            },
                                            onEnrichSources = {
                                                viewModel.enrichAudioTracksAndVariants(item.sourceUrl)
                                            },
                                            onOpenOptions = { optionsTarget = item },
                                            onCast = {
                                                val castVariant = pageVariant?.takeIf { !it.videoOnly }
                                                    ?: pageSources?.availableVariants?.firstOrNull { !it.videoOnly }
                                                val castUrl = castVariant?.videoUrl
                                                    ?: pageSources?.takeIf { !it.videoOnly }?.videoUrl
                                                val castMime = castVariant?.mimeType
                                                    ?: castUrl?.let { MediaMimeResolver.inferMimeType(it) }
                                                    ?: "video/mp4"
                                                val castHeaders = castVariant?.httpHeaders
                                                    ?.takeIf { it.isNotEmpty() }
                                                    ?: pageSources?.httpHeaders.orEmpty()
                                                val unsupportedReason = castUrl?.let {
                                                    GoogleDlnaScreencastProvider.validateCastRequest(
                                                        streamUrl = it,
                                                        mimeType = castMime,
                                                        headers = castHeaders
                                                    )
                                                }
                                                val pageCanCast = pageSources != null &&
                                                    castUrl != null &&
                                                    (pageAudioTrack == null || pageAudioTrack.isOriginal)
                                                if (unsupportedReason != null) {
                                                    viewModel.notifyMessage(unsupportedReason)
                                                } else if (castUrl != null && pageCanCast) {
                                                    activityCoordinator?.requestScreencast(
                                                        streamUrl = castUrl,
                                                        title = item.title,
                                                        mimeType = castMime,
                                                        headers = castHeaders
                                                    )
                                                } else {
                                                    viewModel.notifyMessage(
                                                        "Este stream no tiene una pista de audio compatible para transmitir."
                                                    )
                                                }
                                            },
                                            onHoldSpeedChange = { boosted ->
                                                isHoldSpeedBoost = boosted
                                                viewModel.setTemporarySpeedBoost(boosted)
                                            },
                                            onSeekTo = { pos -> exoPlayer.seekTo(pos) },
                                            onRetry = { viewModel.retryShortPlayback(item.sourceUrl) },
                                            onDownload = { viewModel.handleDownloadClick(item) },
                                            onOpenDownloadOptions = { viewModel.openDownloadOptions(item) },
                                            onSave = { viewModel.openPlaylistDialog(item) },
                                            onOpenDetails = { tab -> viewModel.openDetailsSheet(item, tab) },
                                            onOpenExternal = { url -> openYouTubeAction(context, url, viewModel::notifyMessage) },
                                            onShare = { shareVideo(context, item, viewModel::notifyMessage) }
                                        )
                                    }
                                }
                            }
                        }

                        if (showTopHeader && isShortsFeedActive) {
                            Box(modifier = Modifier.align(Alignment.TopCenter)) {
                                YouTubeHubTopBar(
                                    isSolidBar = false,
                                    uiState = uiState,
                                    onOpenDrawer = { screenScope.launch { drawerState.open() } },
                                    onSearchQueryChange = viewModel::onSearchQueryChange,
                                    onSelectDrawerSection = viewModel::selectDrawerSection,
                                    onPerformSearch = viewModel::performSearch,
                                    onLoadCategory = viewModel::loadCategory
                                )
                            }
                        }
                    }
                }

                val activeMiniNowPlaying = hubPlaybackState.nowPlaying
                AnimatedVisibility(
                    visible = !isInPipMode &&
                        uiState.drawerSection != YouTubeHubDrawerSection.SHORTS &&
                        uiState.selectedVideo == null &&
                        activeMiniNowPlaying != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    activeMiniNowPlaying?.let { activeItem ->
                        YouTubeHubMiniBar(
                            nowPlaying = activeItem,
                            isPlaying = hubPlaybackState.isPlaying,
                            allowPictureInPicture = uiState.hubSettings.pictureInPicture || globalPipEnabled,
                            onExpand = viewModel::restoreActivePlayback,
                            onTogglePlayPause = viewModel.youtubeHubPlaybackManager::togglePlayback,
                            onEnterPictureInPicture = { activityCoordinator?.requestEnterPip() },
                            onClose = viewModel::stopBackgroundPlayback
                        )
                    }
                }
            }
        }
    }

    YouTubeHubDialogsAndSheetsHost(
        uiState = uiState,
        playlistNames = playlistNames,
        optionsTarget = optionsTarget,
        preferAvcPlayback = preferAvcPlayback,
        activeSubtitleLanguage = hubPlaybackState.activeSubtitleLanguage,
        showBackgroundPlayExitDialog = showBackgroundPlayExitDialog,
        viewModel = viewModel,
        onDismissOptions = { optionsTarget = null },
        onSeekTo = { pos -> exoPlayer.seekTo(pos) },
        onOpenExternal = { url -> openYouTubeAction(context, url, viewModel::notifyMessage) },
        onDismissBackgroundPlayExit = { showBackgroundPlayExitDialog = false },
        onConfirmBackgroundPlayExit = { keepPlaying -> executeExit(keepPlaying) }
    )
}
