@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
package com.tuner.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import coil.Coil
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import com.tuner.ui.theme.*
import com.tuner.viewmodel.RadioViewModel
import dagger.hilt.android.AndroidEntryPoint

sealed class Screen {
    object Home : Screen()
    object Library : Screen()
    object Extra : Screen()
    object Settings : Screen()
}

private val EaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: RadioViewModel by viewModels()

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handled gracefully */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val imageLoader = ImageLoader.Builder(this)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
        Coil.setImageLoader(imageLoader)

        setContent {
            TunerTheme {
                TunerApp(
                    viewModel = viewModel,
                    onPlayStation = { station ->
                        val intent = viewModel.buildPlayIntent(station)
                        startForegroundService(intent)
                    }
                )
            }
        }
    }
}

@Composable
fun TunerApp(
    viewModel: RadioViewModel,
    onPlayStation: (com.tuner.model.Station) -> Unit
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var isFullScreenPlayerOpen by remember { mutableStateOf(false) }
    val currentStation by viewModel.currentStation.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val audioOutput by viewModel.audioOutput.collectAsState()
    val updateAvailableUrl by viewModel.updateAvailableUrl.collectAsState()
    val playerMode by viewModel.playerMode.collectAsState()
    val currentTVChannel by viewModel.currentTVChannel.collectAsState()
    val isTVPlaying by viewModel.isTVPlaying.collectAsState()
    val tvChannels by viewModel.tvChannels.collectAsState()

    var isFullScreenTVOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 720

    Box(modifier = Modifier.fillMaxSize().background(BgBase)) {
        // Update dialog
        updateAvailableUrl?.let { url ->
            AlertDialog(
                onDismissRequest = { viewModel.dismissUpdateDialog() },
                title = {
                    Text(
                        "Update available",
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Text(
                        "A newer version of Tuner is ready to install.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TextPrimary,
                            contentColor = BgDeepest
                        )
                    ) {
                        Text("Update", fontWeight = FontWeight.Medium)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissUpdateDialog() }) {
                        Text("Later", color = TextSecondary)
                    }
                },
                containerColor = BgSurface,
                shape = RoundedCornerShape(16.dp)
            )
        }

        Row(modifier = Modifier.fillMaxSize()) {
            // Wide-screen navigation rail (tablets / foldables / landscape)
            if (isWideScreen) {
                Surface(
                    color = BgDeepest,
                    modifier = Modifier.fillMaxHeight().width(84.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NavItem(
                            selected = currentScreen is Screen.Home,
                            icon = Icons.Outlined.Explore,
                            label = "Discover",
                            onClick = { currentScreen = Screen.Home }
                        )
                        NavItem(
                            selected = currentScreen is Screen.Library,
                            icon = Icons.AutoMirrored.Outlined.List,
                            label = "Library",
                            onClick = { currentScreen = Screen.Library }
                        )
                        NavItem(
                            selected = currentScreen is Screen.Extra,
                            icon = Icons.Outlined.LiveTv,
                            label = "TV",
                            onClick = { currentScreen = Screen.Extra }
                        )
                    }
                }
                Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Hairline))
            }

            Scaffold(
                containerColor = Color.Transparent,
                modifier = Modifier.weight(1f),
                bottomBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BgDeepest)
                            .navigationBarsPadding()
                    ) {
                        // Mini player bar
                        AnimatedVisibility(
                            visible = (playerMode != RadioViewModel.PlayerMode.NONE) && !isFullScreenPlayerOpen && !isFullScreenTVOpen,
                            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(220, easing = EaseOut)) + fadeIn(tween(180)),
                            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(180, easing = EaseOut)) + fadeOut(tween(140))
                        ) {
                            Column {
                                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                                FloatingMiniPlayer(
                                    mode = playerMode,
                                    station = currentStation,
                                    tvChannel = currentTVChannel,
                                    isPlaying = if (playerMode == RadioViewModel.PlayerMode.TV) isTVPlaying else isPlaying,
                                    onExpand = {
                                        if (playerMode == RadioViewModel.PlayerMode.TV) isFullScreenTVOpen = true
                                        else isFullScreenPlayerOpen = true
                                    },
                                    onClose = {
                                        if (playerMode == RadioViewModel.PlayerMode.TV) viewModel.stopTV()
                                    }
                                )
                            }
                        }

                        if (!isWideScreen) {
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NavItem(
                                    selected = currentScreen is Screen.Home,
                                    icon = Icons.Outlined.Explore,
                                    label = "Discover",
                                    onClick = { currentScreen = Screen.Home }
                                )
                                NavItem(
                                    selected = currentScreen is Screen.Library,
                                    icon = Icons.AutoMirrored.Outlined.List,
                                    label = "Library",
                                    onClick = { currentScreen = Screen.Library }
                                )
                                NavItem(
                                    selected = currentScreen is Screen.Extra,
                                    icon = Icons.Outlined.LiveTv,
                                    label = "TV",
                                    onClick = { currentScreen = Screen.Extra }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn(tween(180, easing = EaseOut)) togetherWith fadeOut(tween(120, easing = EaseOut))
                        },
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            is Screen.Home -> HomeScreen(
                                viewModel = viewModel,
                                onPlayStation = { station ->
                                    if (viewModel.selectStation(station)) {
                                        onPlayStation(station)
                                    }
                                },
                                onNavigateSettings = { currentScreen = Screen.Settings }
                            )
                            is Screen.Settings -> SettingsScreen(
                                viewModel = viewModel,
                                onNavigateBack = { currentScreen = Screen.Home }
                            )
                            is Screen.Library -> LibraryScreen(
                                viewModel = viewModel,
                                onPlayStation = { station ->
                                    if (viewModel.selectStation(station)) {
                                        onPlayStation(station)
                                    }
                                }
                            )
                            is Screen.Extra -> ExtraScreen(
                                viewModel = viewModel,
                                onPlayChannel = { channel ->
                                    viewModel.selectTVChannel(channel)
                                    isFullScreenTVOpen = true
                                }
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen radio player
        AnimatedVisibility(
            visible = isFullScreenPlayerOpen && currentStation != null,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(260, easing = EaseOut)) + fadeIn(tween(200)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200, easing = EaseOut)) + fadeOut(tween(150)),
            modifier = Modifier.fillMaxSize()
        ) {
            currentStation?.let { station ->
                val stationsList by viewModel.stations.collectAsState()
                val sessionDuration by viewModel.sessionDuration.collectAsState()
                FullScreenPlayer(
                    stations = stationsList,
                    initialStationId = station.stationuuid,
                    isPlaying = isPlaying,
                    favorites = favorites,
                    audioOutput = audioOutput,
                    sessionDuration = sessionDuration,
                    onPlayPause = { viewModel.togglePlayPause() },
                    onToggleFavorite = { uuid -> viewModel.toggleFavorite(uuid) },
                    onMinimize = { isFullScreenPlayerOpen = false },
                    onStationSelected = { s ->
                        if (viewModel.selectStation(s)) {
                            onPlayStation(s)
                        }
                    }
                )
            }
        }

        // Fullscreen TV player
        AnimatedVisibility(
            visible = isFullScreenTVOpen && currentTVChannel != null,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(260, easing = EaseOut)) + fadeIn(tween(200)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200, easing = EaseOut)) + fadeOut(tween(150))
        ) {
            currentTVChannel?.let { channel ->
                FullScreenTVPlayer(
                    channels = tvChannels,
                    initialIndex = tvChannels.indexOf(channel).coerceAtLeast(0),
                    onClose = { isFullScreenTVOpen = false }
                )
            }
        }
    }
}

@Composable
fun NavItem(selected: Boolean, icon: ImageVector, label: String, onClick: () -> Unit) {
    val tint = if (selected) AccentPrimary else TextMuted
    val textColor = if (selected) TextPrimary else TextMuted

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
fun FloatingMiniPlayer(
    mode: RadioViewModel.PlayerMode,
    station: com.tuner.model.Station?,
    tvChannel: com.tuner.model.TVChannel?,
    isPlaying: Boolean,
    onExpand: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(BgDeepest)
            .clickable(onClick = onExpand)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val thumbnail = if (mode == RadioViewModel.PlayerMode.TV) tvChannel?.thumbnail else station?.favicon
        val title = if (mode == RadioViewModel.PlayerMode.TV) tvChannel?.name else station?.name

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(BgSurface)
        ) {
            if (mode == RadioViewModel.PlayerMode.TV && tvChannel != null) {
                TVPlayerView(channel = tvChannel, isPlaying = isPlaying)
            } else {
                AsyncImage(
                    model = thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title ?: "Station",
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isPlaying) {
                    Box(modifier = Modifier.size(6.dp).background(AccentPrimary, CircleShape))
                }
                Text(
                    text = if (mode == RadioViewModel.PlayerMode.TV) "Live TV" else if (isPlaying) "Live" else "Paused",
                    color = if (isPlaying) AccentPrimary else TextMuted,
                    fontSize = 12.sp
                )
            }
        }

        if (mode == RadioViewModel.PlayerMode.TV) {
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, contentDescription = "Close", tint = TextSecondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}
