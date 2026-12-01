@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
package com.tuner.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tuner.util.rememberDominantColor
import com.tuner.model.TVChannel

@androidx.compose.foundation.ExperimentalFoundationApi
@Composable
fun TVPlayerView(
    channel: TVChannel,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val loadControl = remember {
        androidx.media3.exoplayer.DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                500, // min buffer ms heavily optimized for Instant Load
                50000, // max buffer ms
                500, // buffer for playback ms
                500 // buffer for playback after rebuffer ms
            )
            .build()
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).setLoadControl(loadControl).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
            addListener(object : Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    android.util.Log.e("TVPlayer", "Playback error: ${error.message}", error)
                }
            })
        }
    }

    LaunchedEffect(channel.url) {
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15000)
            .setReadTimeoutMs(15000)
            
        val hlsMediaSource = HlsMediaSource.Factory(dataSourceFactory)
            .createMediaSource(MediaItem.fromUri(channel.url))
            
        exoPlayer.setMediaSource(hlsMediaSource)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = isPlaying
    }

    LaunchedEffect(isPlaying) {
        exoPlayer.playWhenReady = isPlaying
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        modifier = modifier.fillMaxSize()
    )
}

@androidx.compose.foundation.ExperimentalFoundationApi
@Composable
fun FullScreenTVPlayer(
    channels: List<TVChannel>,
    initialIndex: Int,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    
    val configuration = LocalConfiguration.current
    val isDevicePortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

    var showInfoSplit by remember { mutableStateOf(false) }

    val pagerState = androidx.compose.foundation.pager.rememberPagerState(
        initialPage = initialIndex,
        pageCount = { channels.size }
    )

    androidx.activity.compose.BackHandler {
        if (!isDevicePortrait) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            onClose()
        }
    }

    val toggleOrientation: () -> Unit = {
        if (isDevicePortrait) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    val currentChannel = channels[pagerState.currentPage]

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Shared Background Plate (Same aesthetic as Radio Player)
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(currentChannel.thumbnail)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(80.dp)
                    .background(Color.Black.copy(alpha = 0.6f))
            )
            Box(Modifier.fillMaxSize().background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xFF18181B).copy(alpha=0.9f))
                )
            ))
        }

        if (!isDevicePortrait) {
            // STATE 3: LANDSCAPE (100% Horizontal Cinema)
            Box(modifier = Modifier.fillMaxSize()) {
                androidx.compose.foundation.pager.VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize().graphicsLayer { clip = true }
                ) { page ->
                    val pageChannel = channels[page]
                    TVPlayerVisuals(
                        channel = pageChannel,
                        isPlaying = pagerState.currentPage == page,
                        isFavorite = false,
                        isPortrait = false,
                        isSplitView = false,
                        onMinimize = onClose,
                        onToggleInfo = {},
                        onToggleOrientation = toggleOrientation,
                        onPlayPause = {}, // Handled by ExoPlayer internally
                        onToggleFavorite = {}
                    )
                }
            }
        } else {
            if (!showInfoSplit) {
                // STATE 1: TIKTOK (100% Vertical Immersive)
                Box(modifier = Modifier.fillMaxSize()) {
                    androidx.compose.foundation.pager.VerticalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize().graphicsLayer { clip = true }
                    ) { page ->
                        val pageChannel = channels[page]
                        TVPlayerVisuals(
                            channel = pageChannel,
                            isPlaying = pagerState.currentPage == page,
                            isFavorite = false,
                            isPortrait = true,
                            isSplitView = false,
                            onMinimize = onClose,
                            onToggleInfo = { showInfoSplit = true },
                            onToggleOrientation = toggleOrientation,
                            onPlayPause = {}, // Handled natively by ExoPlayer auto-play on focus
                            onToggleFavorite = {}
                        )
                    }
                }
            } else {
                // STATE 2: YOUTUBE (35% Player / 65% Details Split)
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(0.35f).fillMaxWidth()) {
                        androidx.compose.foundation.pager.VerticalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize().graphicsLayer { clip = true }
                        ) { page ->
                            val pageChannel = channels[page]
                            TVPlayerVisuals(
                                channel = pageChannel,
                                isPlaying = pagerState.currentPage == page,
                                isFavorite = false,
                                isPortrait = true,
                                isSplitView = true,
                                onMinimize = onClose,
                                onToggleInfo = { showInfoSplit = false },
                                onToggleOrientation = toggleOrientation,
                                onPlayPause = {}, // Not strictly handled for Live streams
                                onToggleFavorite = {}
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.weight(0.65f).fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .background(Color(0xFF18181B).copy(alpha=0.95f))
                    ) {
                        TVSidePanelInfo(
                            currentChannel = currentChannel,
                            channels = channels,
                            onCloseInfo = { showInfoSplit = false }
                        )
                    }
                }
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun TVPlayerVisuals(
    channel: TVChannel,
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
    val artScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.95f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "art_scale"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Main Centered Content (Video Player)
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Minimize button
            if (isPortrait) {
                Row(modifier = Modifier.fillMaxWidth().padding(end = 48.dp), horizontalArrangement = Arrangement.Start) {
                    IconButton(
                        onClick = onMinimize,
                        modifier = Modifier.background(Color.Black.copy(alpha=0.4f), CircleShape)
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minimize", tint = Color.White)
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))

            // The actual visual box for the TV Player
            Surface(
                modifier = Modifier
                    .fillMaxWidth(if(isSplitView) 1f else 0.95f)
                    .aspectRatio(16f/9f) 
                    .scale(artScale),
                shape = RoundedCornerShape(16.dp),
                color = Color.Black,
                shadowElevation = 20.dp
            ) {
                // Instantiates the ExoPlayer composable specifically for this tile
                TVPlayerView(channel = channel, isPlaying = isPlaying)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (!isSplitView) {
                Text(
                    text = channel.name,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = channel.category.uppercase(),
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            
            if (!isSplitView) {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Overlay Action Buttons (Identical visual language to Radio Player)
        if (!isSplitView) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 24.dp, bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Info / Description Action (Switches to YouTube State)
                if (isPortrait) {
                    IconButton(onClick = onToggleInfo, modifier = Modifier.background(Color.Black.copy(0.4f), CircleShape)) {
                        Icon(Icons.Default.Info, contentDescription = "Information", tint = Color.White)
                    }
                }

                // Landscape Toggle Action
                IconButton(onClick = onToggleOrientation, modifier = Modifier.background(Color.Black.copy(0.4f), CircleShape)) {
                    Icon(
                        imageVector = if (isPortrait) Icons.Default.ScreenRotation else Icons.Default.Smartphone, 
                        contentDescription = "Toggle Orientation", 
                        tint = Color.White
                    )
                }
            }
        } else {
            // For Split View, we only overlay the Orientation button
            Box(modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
                IconButton(onClick = onToggleOrientation, modifier = Modifier.background(Color.Black.copy(0.4f), CircleShape).size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen, 
                        contentDescription = "Fullscreen", 
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TVSidePanelInfo(
    currentChannel: TVChannel,
    channels: List<TVChannel>,
    onCloseInfo: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
            Icon(Icons.Default.Info, contentDescription = "Info", tint = Color.White.copy(alpha=0.7f), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Channel Details", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier=Modifier.weight(1f))
            IconButton(onClick = onCloseInfo, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }
        
        // About Block
        Surface(
            color = Color(0xFF27272A).copy(alpha=0.8f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFEC4899)) {
                        Text("LIVE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(currentChannel.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                
                Text(
                    currentChannel.description,
                    color = Color.White.copy(alpha=0.8f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
        
        Text("OTHER CHANNELS", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing=1.sp)
        Spacer(Modifier.height(12.dp))
        
        // List of Stations
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(channels.filter { it.url != currentChannel.url }) { st ->
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = st.thumbnail, contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(Color.Black)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(st.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow=TextOverflow.Ellipsis)
                        Text(st.category.uppercase(), color = Color.White.copy(alpha=0.6f), fontSize = 11.sp)
                    }
                }
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}
