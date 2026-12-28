package com.cdgapp.plexoh.ui.screens.shorts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdgapp.plexoh.data.engines.newpipe.ShortPlaybackSources
import com.cdgapp.plexoh.data.engines.newpipe.ShortVideoItem
import com.cdgapp.plexoh.data.engines.newpipe.YouTubeAudioTrack
import com.cdgapp.plexoh.data.preferences.YouTubeHubQuality
import com.cdgapp.plexoh.data.preferences.YouTubeHubTab
import com.cdgapp.plexoh.domain.model.AudioQualityFormat
import com.cdgapp.plexoh.domain.model.MediaCategory
import com.cdgapp.plexoh.domain.model.MediaFormatOption
import com.cdgapp.plexoh.ui.theme.PlexohColors

@Composable
internal fun YouTubeHubDialogsAndSheetsHost(
    uiState: ShortsUiState,
    playlistNames: List<String>,
    optionsTarget: ShortVideoItem?,
    preferAvcPlayback: Boolean,
    activeSubtitleLanguage: String?,
    showBackgroundPlayExitDialog: Boolean,
    viewModel: ShortsViewModel,
    onDismissOptions: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenExternal: (String) -> Unit,
    onDismissBackgroundPlayExit: () -> Unit,
    onConfirmBackgroundPlayExit: (Boolean) -> Unit
) {
    if (uiState.showSettings) {
        YouTubeHubSettingsSheet(
            uiState = uiState,
            onDismiss = viewModel::toggleSettings,
            onSetInitialTab = viewModel::setInitialTab,
            onSetDefaultDownloadQuality = viewModel::setDefaultDownloadQuality,
            onSetShowCategoryChips = viewModel::setShowCategoryChips,
            onSetStartupCategory = { query -> viewModel.setStartupCategory(query) },
            onAddCustomSuggestion = viewModel::addCustomSuggestion,
            onRemoveCustomSuggestion = viewModel::removeCustomSuggestion
        )
    }

    uiState.playlistTarget?.let { target ->
        ShortsPlaylistDialog(
            playlistNames = playlistNames,
            onDismiss = viewModel::dismissPlaylistDialog,
            onSelectPlaylist = { name -> viewModel.saveToPlaylist(target, name) }
        )
    }

    uiState.downloadTarget?.let { target ->
        val targetSources = uiState.resolvedSources[target.sourceUrl]
        val isLoadingFormats = target.sourceUrl in uiState.resolvingUrls ||
            target.sourceUrl in uiState.enrichingUrls
        val activeAudio = targetSources?.let { viewModel.resolveActiveAudioTrack(target.sourceUrl, it, uiState) }
        YouTubeHubDownloadDialog(
            item = target,
            resolvedSources = targetSources,
            isLoadingFormats = isLoadingFormats,
            activeAudioTrack = activeAudio,
            defaultQuality = viewModel.effectiveDirectDownloadQuality(uiState)
                ?: uiState.hubSettings.downloadQuality,
            onSelectAudioTrack = { track -> viewModel.selectAudioTrack(target.sourceUrl, track) },
            onEnrichSources = { viewModel.enrichAudioTracksAndVariants(target.sourceUrl) },
            onDismiss = viewModel::dismissDownloadDialog,
            onDownload = { format -> viewModel.enqueueHubDownload(target, format) }
        )
    }

    uiState.detailsTarget?.let { target ->
        val targetSources = uiState.resolvedSources[target.sourceUrl]
        val isFollowing = targetSources?.uploaderUrl?.let { chUrl ->
            uiState.hubSettings.followedChannels.any {
                it.url.equals(chUrl, ignoreCase = true)
            }
        } ?: false
        YouTubeHubDetailsSheet(
            item = target,
            sources = targetSources,
            commentsPage = uiState.commentsPage,
            isLoadingComments = uiState.isLoadingComments,
            commentsError = uiState.commentsError,
            isFollowingChannel = isFollowing,
            initialTabIndex = uiState.detailsInitialTab,
            onDismiss = viewModel::closeDetailsSheet,
            onRetryComments = { viewModel.loadComments(target.sourceUrl) },
            onToggleFollow = {
                viewModel.toggleFollowChannel(
                    channelUrl = targetSources?.uploaderUrl,
                    channelName = target.author,
                    avatarUrl = target.authorAvatarUrl
                )
            },
            onSeekToChapter = onSeekTo,
            onOpenExternal = onOpenExternal
        )
    }

    optionsTarget?.let { target ->
        val targetSources = uiState.resolvedSources[target.sourceUrl]
        val isShortsItem = uiState.selectedTab == YouTubeHubTab.SHORTS
        val activeAudio = targetSources?.let { viewModel.resolveActiveAudioTrack(target.sourceUrl, it, uiState) }
        val currentVariant = if (isShortsItem) {
            uiState.selectedShortVariants[target.sourceUrl]
                ?: targetSources?.let {
                    preferredYouTubeVariant(
                        sources = it,
                        quality = uiState.hubSettings.playbackQuality,
                        preferMuxedForInstantStart = activeAudio == null || activeAudio.isOriginal,
                        preferAvc = preferAvcPlayback
                    )
                }
        } else {
            uiState.selectedPlaybackVariant
                ?: targetSources?.let {
                    preferredYouTubeVariant(
                        sources = it,
                        quality = uiState.hubSettings.playbackQuality,
                        preferAvc = preferAvcPlayback
                    )
                }
        }
        YouTubeHubOptionsSheet(
            item = target,
            sources = targetSources,
            activeAudioTrack = activeAudio,
            selectedVariant = currentVariant,
            subtitlesEnabled = uiState.hubSettings.subtitlesEnabled,
            activeSubtitleLanguage = uiState.selectedSubtitleLanguages[target.sourceUrl]
                ?: activeSubtitleLanguage,
            playbackSpeed = uiState.playbackSpeed,
            autoAdvanceShorts = uiState.hubSettings.autoAdvanceShorts,
            isShortsMode = isShortsItem,
            hubSettings = uiState.hubSettings,
            isEnrichingSources = target.sourceUrl in uiState.enrichingUrls,
            onDismiss = onDismissOptions,
            onSelectAudioTrack = { track, persist ->
                viewModel.selectAudioTrack(target.sourceUrl, track, persist)
            },
            onSelectVariant = { variant ->
                if (isShortsItem) {
                    viewModel.selectShortVariant(target.sourceUrl, variant)
                } else {
                    viewModel.selectPlaybackVariant(variant)
                }
            },
            onToggleSubtitles = viewModel::setSubtitlesEnabled,
            onSelectSubtitleLanguage = { lang -> viewModel.selectSubtitleLanguage(target.sourceUrl, lang) },
            onSelectSpeed = viewModel::setPlaybackSpeed,
            onSetAutoAdvanceShorts = viewModel::setAutoAdvanceShorts,
            onSetUseSponsorBlock = viewModel::setUseSponsorBlock,
            onSetBlockAdsAndTrackers = viewModel::setBlockAdsAndTrackers,
            onSetBackgroundPlayback = viewModel::setBackgroundPlayback,
            onSetPictureInPicture = viewModel::setPictureInPicture,
            onSetPlayerGestures = viewModel::setPlayerGestures,
            onSetAutoPlayNextVideo = viewModel::setAutoPlayNextVideo,
            onSetShowLikesInVideos = viewModel::setShowLikesInVideos,
            onSetShowCommentsInVideos = viewModel::setShowCommentsInVideos,
            onSetShowShareInVideos = viewModel::setShowShareInVideos,
            onSetShowLikesInShorts = viewModel::setShowLikesInShorts,
            onSetShowCommentsInShorts = viewModel::setShowCommentsInShorts,
            onSetShowShareInShorts = viewModel::setShowShareInShorts,
            onEnrichSources = { viewModel.enrichAudioTracksAndVariants(target.sourceUrl) }
        )
    }

    if (showBackgroundPlayExitDialog) {
        AlertDialog(
            onDismissRequest = onDismissBackgroundPlayExit,
            containerColor = Color(0xFF1C1C1C),
            title = { Text("Reproducción en segundo plano", color = Color.White) },
            text = { Text("¿Deseas mantener la reproducción en segundo plano al salir de YouTube Hub?", color = Color(0xFFDDDDDD)) },
            confirmButton = {
                Button(
                    onClick = { onConfirmBackgroundPlayExit(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = PlexohColors.ElectricCyan)
                ) {
                    Text("Sí, mantener", color = PlexohColors.OnCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { onConfirmBackgroundPlayExit(false) }) {
                    Text("No, detener", color = PlexohColors.ElectricCyan)
                }
            }
        )
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YouTubeHubSettingsSheet(
    uiState: ShortsUiState,
    onDismiss: () -> Unit,
    onSetInitialTab: (YouTubeHubTab) -> Unit,
    onSetDefaultDownloadQuality: (YouTubeHubQuality) -> Unit,
    onSetShowCategoryChips: (Boolean) -> Unit,
    onSetStartupCategory: (String) -> Unit,
    onAddCustomSuggestion: (String) -> Unit,
    onRemoveCustomSuggestion: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF141414),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ajustes de YouTube Hub",
                    style = MaterialTheme.typography.titleMedium,
                    color = PlexohColors.ElectricCyan,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onDismiss) {
                    Text("Listo", color = PlexohColors.ElectricCyan, fontWeight = FontWeight.SemiBold)
                }
            }

            HubSettingsSectionCard(title = "Inicio del Hub") {
                Text(
                    text = "Pestaña inicial",
                    color = PlexohColors.TextSecondary,
                    style = MaterialTheme.typography.labelMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    YouTubeHubTab.entries.forEach { tab ->
                        FilterChip(
                            selected = uiState.hubSettings.initialTab == tab,
                            onClick = { onSetInitialTab(tab) },
                            label = { Text(if (tab == YouTubeHubTab.VIDEOS) "Videos" else "Shorts") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PlexohColors.ElectricCyan,
                                selectedLabelColor = PlexohColors.OnCyan,
                                containerColor = Color(0xFF212121),
                                labelColor = Color.White
                            )
                        )
                    }
                }
            }

            HubSettingsSectionCard(title = "Descargas y Compartir") {
                HubShareDownloadQualitySetting(
                    selected = uiState.hubSettings.downloadQuality,
                    onSelect = onSetDefaultDownloadQuality
                )
            }

            HubSettingsSectionCard(title = "Feed y Sugerencias") {
                HubSettingItem("Categorías", uiState.hubSettings.showCategoryChips, onSetShowCategoryChips)
                HubStartupCategorySetting(
                    categories = uiState.availableCategories,
                    selectedStartup = uiState.hubSettings.startupCategory,
                    customSuggestions = uiState.hubSettings.customSuggestions,
                    onSelectStartup = onSetStartupCategory,
                    onAddCustom = onAddCustomSuggestion,
                    onRemoveCustom = onRemoveCustomSuggestion
                )
            }
        }
    }
}

@Composable
private fun HubSettingsSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF1B1B1B),
        border = BorderStroke(1.dp, Color(0xFF2B2B2B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = PlexohColors.ElectricCyan,
                fontWeight = FontWeight.SemiBold
            )
            content()
        }
    }
}

@Composable
private fun HubSettingItem(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = PlexohColors.ElectricCyan)
        )
    }
}

@Composable
private fun HubShareDownloadQualitySetting(
    selected: YouTubeHubQuality,
    onSelect: (YouTubeHubQuality) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val displayLabel: (YouTubeHubQuality) -> String = { quality ->
        if (quality == YouTubeHubQuality.AUTO) "Preguntar siempre" else quality.label
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Descargar con Plexoh",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            Box {
                TextButton(onClick = { expanded = true }) {
                    Text(displayLabel(selected), color = PlexohColors.ElectricCyan)
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    containerColor = Color(0xFF212121)
                ) {
                    YouTubeHubQuality.entries.forEach { quality ->
                        DropdownMenuItem(
                            text = { Text(displayLabel(quality), color = Color.White) },
                            onClick = {
                                onSelect(quality)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
        Text(
            text = "Si eliges una calidad fija (ej. 1080p) y no está disponible al compartir un enlace, se guardará automáticamente en Cola de Captura.",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF9E9E9E)
        )
    }
}

@Composable
private fun HubStartupCategorySetting(
    categories: List<ShortsCategory>,
    selectedStartup: String,
    customSuggestions: List<String>,
    onSelectStartup: (String) -> Unit,
    onAddCustom: (String) -> Unit,
    onRemoveCustom: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var newSuggestionText by remember { mutableStateOf("") }
    val selectedLabel = categories.firstOrNull { it.query.equals(selectedStartup, ignoreCase = true) }?.label
        ?: selectedStartup.ifBlank { "Tendencias" }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Sugerencia de inicio",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            Box {
                TextButton(onClick = { expanded = true }) {
                    Text(selectedLabel, color = PlexohColors.ElectricCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    containerColor = Color(0xFF212121)
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    cat.label,
                                    color = if (cat.query.equals(selectedStartup, ignoreCase = true)) {
                                        PlexohColors.ElectricCyan
                                    } else {
                                        Color.White
                                    }
                                )
                            },
                            onClick = {
                                onSelectStartup(cat.query)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = newSuggestionText,
                onValueChange = { newSuggestionText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Tema personalizado (ej. fútbol)", fontSize = 12.sp, color = Color(0xFFAAAAAA)) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 13.sp, color = Color.White)
            )
            Button(
                onClick = {
                    val clean = newSuggestionText.trim()
                    if (clean.isNotBlank()) {
                        onAddCustom(clean)
                        newSuggestionText = ""
                    }
                },
                enabled = newSuggestionText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PlexohColors.ElectricCyan),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("Fijar", color = PlexohColors.OnCyan, fontSize = 12.sp)
            }
        }
        if (customSuggestions.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(customSuggestions, key = { idx, topic -> "${topic.lowercase()}_$idx" }) { _, topic ->
                    InputChip(
                        selected = topic.equals(selectedStartup, ignoreCase = true),
                        onClick = { onSelectStartup(topic) },
                        label = { Text(topic, fontSize = 12.sp) },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = PlexohColors.ElectricCyan,
                            selectedLabelColor = PlexohColors.OnCyan,
                            containerColor = Color(0xFF212121),
                            labelColor = Color.White,
                            trailingIconColor = Color(0xFFAAAAAA)
                        ),
                        trailingIcon = {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Eliminar sugerencia $topic",
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { onRemoveCustom(topic) }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun ShortsPlaylistDialog(
    playlistNames: List<String>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (String) -> Unit
) {
    var createMode by remember { mutableStateOf(false) }
    var playlistName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlexohColors.SurfaceCard,
        title = { Text("Guardar en Playlist", color = PlexohColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!createMode) {
                    (listOf("Playlist (YouTube Hub)", "Playlist (Music Hub)") + playlistNames)
                        .distinct()
                        .forEach { name ->
                            TextButton(onClick = { onSelectPlaylist(name) }, modifier = Modifier.fillMaxWidth()) {
                                Text(name, color = PlexohColors.TextPrimary)
                            }
                        }
                    TextButton(onClick = { createMode = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("+ Crear playlist", color = PlexohColors.ElectricCyan)
                    }
                } else {
                    OutlinedTextField(
                        value = playlistName,
                        onValueChange = { playlistName = it },
                        singleLine = true,
                        label = { Text("Nombre de la playlist") }
                    )
                    Button(
                        onClick = { onSelectPlaylist(playlistName.trim()) },
                        enabled = playlistName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar")
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cerrar", color = PlexohColors.TextSecondary) } }
    )
}

@Composable
internal fun YouTubeHubDownloadDialog(
    item: ShortVideoItem,
    resolvedSources: ShortPlaybackSources?,
    isLoadingFormats: Boolean,
    activeAudioTrack: YouTubeAudioTrack?,
    defaultQuality: YouTubeHubQuality,
    onSelectAudioTrack: (YouTubeAudioTrack) -> Unit,
    onEnrichSources: () -> Unit,
    onDismiss: () -> Unit,
    onDownload: (MediaFormatOption) -> Unit
) {
    var category by remember(item.sourceUrl) { mutableStateOf(MediaCategory.VIDEO) }
    var audioFormat by remember(item.sourceUrl) { mutableStateOf(AudioQualityFormat.MP3) }

    val availableVariants = remember(resolvedSources) {
        resolvedSources?.availableVariants
            .orEmpty()
            .filter { it.height > 0 }
            .distinctBy { it.height }
            .sortedByDescending { it.height }
    }
    var selectedHeight by remember(item.sourceUrl, defaultQuality) {
        mutableStateOf<Int?>(defaultQuality.height)
    }
    LaunchedEffect(availableVariants) {
        val chosen = selectedHeight
        if (availableVariants.isNotEmpty() && chosen != null && availableVariants.none { it.height == chosen }) {
            selectedHeight = availableVariants.firstOrNull { it.height <= chosen }?.height
                ?: availableVariants.first().height
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlexohColors.SurfaceCard,
        title = { Text("Descargar video", color = PlexohColors.TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(item.title, color = PlexohColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = category == MediaCategory.VIDEO,
                        onClick = { category = MediaCategory.VIDEO },
                        label = { Text("Video MP4") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PlexohColors.ElectricCyan,
                            selectedLabelColor = PlexohColors.OnCyan,
                            containerColor = Color(0xFF212121),
                            labelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = category == MediaCategory.AUDIO,
                        onClick = { category = MediaCategory.AUDIO },
                        label = { Text("Audio") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PlexohColors.ElectricCyan,
                            selectedLabelColor = PlexohColors.OnCyan,
                            containerColor = Color(0xFF212121),
                            labelColor = Color.White
                        )
                    )
                }
                if (isLoadingFormats) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = PlexohColors.ElectricCyan
                        )
                        Text(
                            text = if (resolvedSources == null) {
                                "Extrayendo calidades y formatos disponibles..."
                            } else {
                                "Buscando más calidades y pistas..."
                            },
                            color = PlexohColors.ElectricCyan,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                if (category == MediaCategory.VIDEO) {
                    Text(
                        text = if (availableVariants.isNotEmpty()) "Calidades disponibles" else "Calidad",
                        color = PlexohColors.TextSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedHeight = null },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedHeight == null,
                                onClick = { selectedHeight = null },
                                colors = RadioButtonDefaults.colors(selectedColor = PlexohColors.ElectricCyan)
                            )
                            Text(
                                text = availableVariants.firstOrNull()?.let {
                                    "Automática (mejor: ${it.resolutionLabel})"
                                } ?: "Automática (mejor)",
                                color = PlexohColors.TextPrimary
                            )
                        }
                        if (availableVariants.isNotEmpty()) {
                            availableVariants.forEach { variant ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedHeight = variant.height },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedHeight == variant.height,
                                        onClick = { selectedHeight = variant.height },
                                        colors = RadioButtonDefaults.colors(selectedColor = PlexohColors.ElectricCyan)
                                    )
                                    Text(
                                        text = buildString {
                                            append(variant.resolutionLabel)
                                            append(" · MP4")
                                            if (variant.videoOnly) append(" (HD)")
                                        },
                                        color = PlexohColors.TextPrimary
                                    )
                                }
                            }
                            if ((availableVariants.maxOfOrNull { it.height } ?: 0) <= 360 && !isLoadingFormats) {
                                TextButton(onClick = onEnrichSources) {
                                    Text("Buscar más calidades HD", color = PlexohColors.ElectricCyan)
                                }
                            }
                        } else {
                            YouTubeHubQuality.entries
                                .filter { it != YouTubeHubQuality.AUTO }
                                .forEach { option ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedHeight = option.height },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selectedHeight == option.height,
                                            onClick = { selectedHeight = option.height },
                                            colors = RadioButtonDefaults.colors(selectedColor = PlexohColors.ElectricCyan)
                                        )
                                        Text(
                                            text = option.label,
                                            color = PlexohColors.TextPrimary
                                        )
                                    }
                                }
                        }
                    }
                    val audioTracks = resolvedSources?.availableAudioTracks.orEmpty()
                    if (audioTracks.size > 1) {
                        Text(
                            text = "Pista de audio",
                            color = PlexohColors.TextSecondary,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            audioTracks.forEach { track ->
                                val selected = activeAudioTrack?.id == track.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectAudioTrack(track) },
                                    label = { Text(track.displayName, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PlexohColors.ElectricCyan,
                                        selectedLabelColor = PlexohColors.OnCyan,
                                        containerColor = Color(0xFF212121),
                                        labelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                } else {
                    Text("Formato de audio", color = PlexohColors.TextSecondary, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(AudioQualityFormat.MP3, AudioQualityFormat.M4A).forEach { option ->
                            FilterChip(
                                selected = audioFormat == option,
                                onClick = { audioFormat = option },
                                label = { Text("${option.label} (${option.bitrateHint})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PlexohColors.ElectricCyan,
                                    selectedLabelColor = PlexohColors.OnCyan,
                                    containerColor = Color(0xFF212121),
                                    labelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val format = if (category == MediaCategory.VIDEO) {
                        val height = selectedHeight ?: availableVariants.firstOrNull()?.height ?: 4320
                        val label = selectedHeight?.let { "${it}p" }
                            ?: availableVariants.firstOrNull()?.resolutionLabel
                            ?: "Mejor disponible"
                        MediaFormatOption(
                            id = "youtube_hub_video_${height}p",
                            label = "$label MP4",
                            extension = "mp4",
                            category = MediaCategory.VIDEO,
                            resolution = "${height}p",
                            estimatedSizeBytes = 0L,
                            estimatedSizeLabel = label,
                            requiresMuxing = true
                        )
                    } else {
                        MediaFormatOption(
                            id = "youtube_hub_audio_${audioFormat.extension}",
                            label = audioFormat.label,
                            extension = audioFormat.extension,
                            category = MediaCategory.AUDIO,
                            resolution = audioFormat.bitrateHint,
                            estimatedSizeBytes = 0L,
                            estimatedSizeLabel = "Tamaño variable",
                            requiresMuxing = true
                        )
                    }
                    onDownload(format)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PlexohColors.ElectricCyan)
            ) {
                Text("Encolar descarga", color = PlexohColors.OnCyan)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = PlexohColors.TextSecondary) }
        }
    )
}
