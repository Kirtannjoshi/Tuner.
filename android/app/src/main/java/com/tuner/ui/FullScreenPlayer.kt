package com.tuner.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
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
@Suppress("UNUSED_PARAMETER")
@Composable
fun FullScreenPlayer(
    stations: List<Station>,
    initialStationId: String,
    isPlaying: Boolean,
    favorites: Set<String>,
    audioOutput: String = "SPEAKER",
    sessionDuration: Long = 0L,
    onPlayPause: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMinimize: () -> Unit,
    onStationSelected: (Station) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    BackHandler {
        if (activity?.resources?.configuration?.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            onMinimize()
        }
    }

    val configuration = LocalConfiguration.current
    val isDevicePortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    var showInfoSplit by remember { mutableStateOf(false) }

    val initialIndex = remember { stations.indexOfFirst { it.stationuuid == initialStationId }.coerceAtLeast(0) }
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { stations.size }
    )

    var lastPage by remember { mutableIntStateOf(initialIndex) }
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != lastPage) {
            lastPage = pagerState.currentPage
            onStationSelected(stations[pagerState.currentPage])
        }
    }

    val currentStation = stations.getOrNull(pagerState.currentPage) ?: return

    val toggleOrientation: () -> Unit = {
        if (isDevicePortrait) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BgBase)) {
        if (!isDevicePortrait) {
            // Landscape
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize().graphicsLayer { clip = true }
            ) { page ->
                val pageStation = stations[page]
                PlayerVisuals(
                    station = pageStation,
                    isPlaying = (pagerState.currentPage == page) && isPlaying,
                    isFavorite = favorites.contains(pageStation.stationuuid),
                    isPortrait = false,
                    isSplitView = false,
                    onMinimize = onMinimize,
                    onToggleInfo = {},
                    onToggleOrientation = toggleOrientation,
                    onPlayPause = onPlayPause,
                    onToggleFavorite = { onToggleFavorite(pageStation.stationuuid) }
                )
            }
        } else if (!showInfoSplit) {
            // Portrait Full
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize().graphicsLayer { clip = true }
            ) { page ->
                val pageStation = stations[page]
                PlayerVisuals(
                    station = pageStation,
                    isPlaying = (pagerState.currentPage == page) && isPlaying,
                    isFavorite = favorites.contains(pageStation.stationuuid),
                    isPortrait = true,
                    isSplitView = false,
                    onMinimize = onMinimize,
                    onToggleInfo = { showInfoSplit = true },
                    onToggleOrientation = toggleOrientation,
                    onPlayPause = onPlayPause,
                    onToggleFavorite = { onToggleFavorite(pageStation.stationuuid) }
                )
            }
        } else {
            // Portrait Split (35% Player / 65% Info)
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(0.35f).fillMaxWidth()) {
                    VerticalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize().graphicsLayer { clip = true }
                    ) { page ->
                        val pageStation = stations[page]
                        PlayerVisuals(
                            station = pageStation,
                            isPlaying = (pagerState.currentPage == page) && isPlaying,
                            isFavorite = favorites.contains(pageStation.stationuuid),
                            isPortrait = true,
                            isSplitView = true,
                            onMinimize = onMinimize,
                            onToggleInfo = { showInfoSplit = false },
                            onToggleOrientation = toggleOrientation,
                            onPlayPause = onPlayPause,
                            onToggleFavorite = { onToggleFavorite(pageStation.stationuuid) }
                        )
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                Box(
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxWidth()
                        .background(BgDeepest)
                ) {
                    SidePanelInfo(
                        currentStation = currentStation,
                        stations = stations,
                        isPlaying = isPlaying,
                        isFavorite = favorites.contains(currentStation.stationuuid),
                        sessionDuration = sessionDuration,
                        onPlayPause = onPlayPause,
                        onToggleFavorite = { onToggleFavorite(currentStation.stationuuid) },
                        onStationSelected = { st -> onStationSelected(st) },
                        onCloseInfo = { showInfoSplit = false }
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerVisuals(
    station: Station,
    isPlaying: Boolean,
    isFavorite: Boolean,
    isPortrait: Boolean,
    isSplitView: Boolean,
    onMinimize: () -> Unit,
    onToggleInfo: () -> Unit,
    onToggleOrientation: () -> Unit,
    onPlayPause: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(BgSurface)
                ) {
                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Minimize", tint = TextSecondary)
                }
                if (!isSplitView) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isPortrait) {
                            IconButton(
                                onClick = onToggleInfo,
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(BgSurface)
                            ) {
                                Icon(Icons.Outlined.Info, contentDescription = "Details", tint = TextSecondary, modifier = Modifier.size(20.dp))
                            }
                        }
                        IconButton(
                            onClick = onToggleOrientation,
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(BgSurface)
                        ) {
                            Icon(
                                imageVector = if (isPortrait) Icons.Outlined.ScreenRotation else Icons.Outlined.Smartphone,
                                contentDescription = "Toggle orientation",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Surface(
                modifier = Modifier
                    .fillMaxHeight(if (isSplitView) 0.56f else 0.38f)
                    .aspectRatio(1f),
                shape = RoundedCornerShape(16.dp),
                color = BgSurface,
                border = BorderStroke(1.dp, Hairline)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(station.favicon)
                        .crossfade(true)
                        .build(),
                    contentDescription = station.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = station.name,
                color = TextPrimary,
                fontSize = if (isSplitView) 18.sp else 24.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!isSplitView) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isPlaying) {
                        Box(modifier = Modifier.size(6.dp).background(AccentPrimary, CircleShape))
                    }
                    val firstTag = station.tags?.split(",")?.firstOrNull()?.trim()?.replaceFirstChar { it.uppercase() } ?: "Radio"
                    Text(
                        text = if (isPlaying) "Live · $firstTag" else firstTag,
                        color = if (isPlaying) AccentPrimary else TextSecondary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (!isSplitView) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) AccentPrimary else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(TextPrimary)
                            .clickable(onClick = onPlayPause)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = BgDeepest,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    IconButton(onClick = onToggleOrientation) {
                        Icon(
                            imageVector = Icons.Outlined.Fullscreen,
                            contentDescription = "Fullscreen",
                            tint = TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SidePanelInfo(
    currentStation: Station,
    stations: List<Station>,
    isPlaying: Boolean,
    isFavorite: Boolean,
    sessionDuration: Long,
    onPlayPause: () -> Unit,
    onToggleFavorite: () -> Unit,
    onStationSelected: (Station) -> Unit,
    onCloseInfo: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Text(
                "Station details",
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onCloseInfo, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.Close, contentDescription = "Close", tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }

        Surface(
            color = BgSurface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Hairline),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val progress = (sessionDuration % 60) / 60f
                val minutes = sessionDuration / 60
                val seconds = sessionDuration % 60

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = String.format("%02d:%02d", minutes, seconds), color = TextSecondary, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (isPlaying) {
                            Box(modifier = Modifier.size(6.dp).background(AccentPrimary, CircleShape))
                        }
                        Text(
                            text = if (isPlaying) "Live" else "Paused",
                            color = if (isPlaying) AccentPrimary else TextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                    color = AccentPrimary,
                    trackColor = BgRaised
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) AccentPrimary else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(TextPrimary)
                            .clickable(onClick = onPlayPause)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = BgDeepest,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        Text("Up next", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(stations.filter { it.stationuuid != currentStation.stationuuid }.take(20)) { st ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onStationSelected(st) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = st.favicon,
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
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
