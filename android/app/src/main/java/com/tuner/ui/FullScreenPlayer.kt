package com.tuner.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tuner.model.Station
import com.tuner.ui.theme.*

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun FullScreenPlayer(
    stations: List<Station>,
    initialStationId: String,
    isPlaying: Boolean,
    favorites: Set<String>,
    audioOutput: String = "SPEAKER|Phone Speaker",
    sessionDuration: Long = 0L,
    onPlayPause: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenAudioOutput: () -> Unit,
    onMinimize: () -> Unit,
    onStationSelected: (Station) -> Unit
) {
    BackHandler { onMinimize() }

    var showUpNext by remember { mutableStateOf(false) }

    val initialIndex = remember {
        stations.indexOfFirst { it.stationuuid == initialStationId }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { stations.size.coerceAtLeast(1) }
    )

    var lastPage by remember { mutableIntStateOf(initialIndex) }
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != lastPage && pagerState.currentPage in stations.indices) {
            lastPage = pagerState.currentPage
            onStationSelected(stations[pagerState.currentPage])
        }
    }

    val currentStation = stations.getOrNull(pagerState.currentPage) ?: return

    Box(modifier = Modifier.fillMaxSize().background(BgBase)) {
        if (!showUpNext) {
            // TikTok-inspired vertical swipe between stations
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize().graphicsLayer { clip = true }
            ) { page ->
                val pageStation = stations.getOrNull(page) ?: currentStation
                val pagePlaying = (pagerState.currentPage == page) && isPlaying
                PlayerStage(
                    station = pageStation,
                    isPlaying = pagePlaying,
                    isFavorite = favorites.contains(pageStation.stationuuid),
                    audioOutput = audioOutput,
                    sessionDuration = if (pagerState.currentPage == page) sessionDuration else 0L,
                    onMinimize = onMinimize,
                    onOpenQueue = { showUpNext = true },
                    onOpenAudioOutput = onOpenAudioOutput,
                    onPlayPause = onPlayPause,
                    onToggleFavorite = { onToggleFavorite(pageStation.stationuuid) }
                )
            }
        } else {
            // Split view: compact player + Up Next queue
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TactileIconButton(onClick = { showUpNext = false }, containerColor = BgSurface) {
                        Icon(TunerIcons.ChevronDown, contentDescription = "Back to player", tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(currentStation.name, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (isPlaying) "Live" else "Paused", color = if (isPlaying) AccentPrimary else TextMuted, fontSize = 12.sp)
                    }
                    TactileIconButton(onClick = onOpenAudioOutput, containerColor = BgSurface) {
                        Icon(TunerIcons.Bluetooth, contentDescription = "Audio output", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                UpNextPanel(
                    currentStation = currentStation,
                    stations = stations,
                    onStationSelected = { st ->
                        onStationSelected(st)
                        showUpNext = false
                    }
                )
            }
        }
    }
}

@Composable
private fun PlayerStage(
    station: Station,
    isPlaying: Boolean,
    isFavorite: Boolean,
    audioOutput: String,
    sessionDuration: Long,
    onMinimize: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenAudioOutput: () -> Unit,
    onPlayPause: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val context = LocalContext.current
    val outputType = audioOutput.substringBefore("|", "SPEAKER")
    val deviceName = audioOutput.substringAfter("|", "Phone Speaker")
    val outputIcon = when (outputType) {
        "BLUETOOTH" -> TunerIcons.Bluetooth
        "WIRED" -> TunerIcons.Headphones
        else -> TunerIcons.Speaker
    }

    val imageRequest = remember(station.favicon) {
        ImageRequest.Builder(context)
            .data(station.favicon)
            .size(512)
            .crossfade(true)
            .build()
    }

    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.92f else 1f,
        animationSpec = tween(140, easing = TunerEaseOut),
        label = "full_play_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TactileIconButton(onClick = onMinimize, containerColor = BgSurface) {
                Icon(TunerIcons.ChevronDown, contentDescription = "Minimize", tint = TextSecondary, modifier = Modifier.size(20.dp))
            }

            Text(
                text = "Swipe for next",
                color = TextMuted,
                fontSize = 12.sp
            )

            TactileIconButton(onClick = onOpenQueue, containerColor = BgSurface) {
                Icon(TunerIcons.ListQueue, contentDescription = "Up next", tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Studio Artwork
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .aspectRatio(1f),
            shape = RoundedCornerShape(16.dp),
            color = BgSurface,
            border = BorderStroke(1.dp, Hairline)
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = station.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Title & Live Metadata
        Text(
            text = station.name,
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isPlaying) {
                LiveEqualizerBars()
            }
            val firstTag = station.tags?.split(",")?.firstOrNull()?.trim()?.replaceFirstChar { it.uppercase() } ?: "Radio"
            val mins = sessionDuration / 60
            val secs = sessionDuration % 60
            Text(
                text = if (isPlaying) {
                    "Live · ${String.format("%02d:%02d", mins, secs)} · $firstTag"
                } else {
                    firstTag
                },
                color = if (isPlaying) AccentPrimary else TextSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Primary Controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TactileIconButton(onClick = onToggleFavorite, size = 44.dp) {
                AnimatedHeartIcon(isFavorite = isFavorite, size = 22.dp, inactiveTint = TextSecondary)
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .scale(playScale)
                    .clip(CircleShape)
                    .background(TextPrimary)
                    .clickable(
                        interactionSource = playInteraction,
                        indication = null,
                        onClick = onPlayPause
                    )
            ) {
                AnimatedContent(
                    targetState = isPlaying,
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                    label = "full_play_pause"
                ) { playing ->
                    Icon(
                        imageVector = if (playing) TunerIcons.Pause else TunerIcons.Play,
                        contentDescription = if (playing) "Pause" else "Play",
                        tint = BgDeepest,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            TactileIconButton(onClick = onOpenQueue, size = 44.dp) {
                Icon(TunerIcons.ListQueue, contentDescription = "Up next", tint = TextSecondary, modifier = Modifier.size(22.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Apple Music / Spotify Connect inspired Audio Output Pill
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = BgSurface,
            border = BorderStroke(
                1.dp,
                if (outputType == "BLUETOOTH") AccentPrimary.copy(alpha = 0.4f) else Hairline
            ),
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenAudioOutput)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = outputIcon,
                    contentDescription = "Audio output",
                    tint = if (outputType == "BLUETOOTH") AccentPrimary else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = deviceName,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun UpNextPanel(
    currentStation: Station,
    stations: List<Station>,
    onStationSelected: (Station) -> Unit
) {
    val context = LocalContext.current
    val upNextList = remember(stations, currentStation.stationuuid) {
        stations.filter { it.stationuuid != currentStation.stationuuid }.take(25)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Text(
                "Up next",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        items(upNextList, key = { it.stationuuid }, contentType = { "up_next_row" }) { st ->
            val req = remember(st.favicon) {
                ImageRequest.Builder(context).data(st.favicon).size(96).crossfade(false).build()
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onStationSelected(st) }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = req,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(BgSurface)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(st.name, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        st.tags?.split(",")?.firstOrNull()?.trim()?.replaceFirstChar { it.uppercase() } ?: "Radio",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
