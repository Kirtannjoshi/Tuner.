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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import coil.Coil
import coil.ImageLoader
import coil.decode.SvgDecoder
import com.tuner.ui.theme.*
import com.tuner.viewmodel.RadioViewModel
import dagger.hilt.android.AndroidEntryPoint

sealed class Screen {
    object Home : Screen()
    object Library : Screen()
    object Settings : Screen()
}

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
    var showAudioOutputSheet by remember { mutableStateOf(false) }

    val currentStation by viewModel.currentStation.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val audioOutput by viewModel.audioOutput.collectAsState()
    val audioDevices by viewModel.audioDevices.collectAsState()
    val updateAvailableUrl by viewModel.updateAvailableUrl.collectAsState()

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
            // Wide-screen navigation rail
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
                            icon = TunerIcons.Compass,
                            label = "Discover",
                            onClick = { currentScreen = Screen.Home }
                        )
                        NavItem(
                            selected = currentScreen is Screen.Library,
                            icon = TunerIcons.Bookmark,
                            label = "Library",
                            onClick = { currentScreen = Screen.Library }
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
                            .navigationBarsPadding()
                    ) {
                        // Floating Mini Player
                        AnimatedVisibility(
                            visible = currentStation != null && !isFullScreenPlayerOpen,
                            enter = slideInVertically(
                                initialOffsetY = { it / 2 },
                                animationSpec = tween(200, easing = TunerEaseOut)
                            ) + fadeIn(tween(160)),
                            exit = slideOutVertically(
                                targetOffsetY = { it / 2 },
                                animationSpec = tween(160, easing = TunerEaseOut)
                            ) + fadeOut(tween(120))
                        ) {
                            currentStation?.let { station ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    PlayerBar(
                                        station = station,
                                        isPlaying = isPlaying,
                                        isFavorite = favorites.contains(station.stationuuid),
                                        audioOutput = audioOutput,
                                        onPlayPause = { viewModel.togglePlayPause() },
                                        onToggleFavorite = { viewModel.toggleFavorite(station.stationuuid) },
                                        onOpenAudioOutput = { showAudioOutputSheet = true },
                                        onExpand = { isFullScreenPlayerOpen = true }
                                    )
                                }
                            }
                        }

                        if (!isWideScreen) {
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .background(BgDeepest),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NavItem(
                                    selected = currentScreen is Screen.Home,
                                    icon = TunerIcons.Compass,
                                    label = "Discover",
                                    onClick = { currentScreen = Screen.Home }
                                )
                                NavItem(
                                    selected = currentScreen is Screen.Library,
                                    icon = TunerIcons.Bookmark,
                                    label = "Library",
                                    onClick = { currentScreen = Screen.Library }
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
                            fadeIn(tween(160, easing = TunerEaseOut)) togetherWith fadeOut(tween(110, easing = TunerEaseOut))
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
                        }
                    }
                }
            }
        }

        // Fullscreen TikTok + Apple Music / Spotify inspired Player
        AnimatedVisibility(
            visible = isFullScreenPlayerOpen && currentStation != null,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(240, easing = TunerEaseOut)) + fadeIn(tween(180)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(180, easing = TunerEaseOut)) + fadeOut(tween(140)),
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
                    onOpenAudioOutput = { showAudioOutputSheet = true },
                    onMinimize = { isFullScreenPlayerOpen = false },
                    onStationSelected = { s ->
                        if (viewModel.selectStation(s)) {
                            onPlayStation(s)
                        }
                    }
                )
            }
        }

        if (showAudioOutputSheet) {
            AudioOutputSheet(
                devices = audioDevices,
                onRefresh = { viewModel.updateAudioOutput() },
                onDismiss = { showAudioOutputSheet = false }
            )
        }
    }
}

@Composable
fun NavItem(selected: Boolean, icon: ImageVector, label: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(130, easing = TunerEaseOut),
        label = "nav_scale"
    )
    val tint = if (selected) AccentPrimary else TextMuted
    val textColor = if (selected) TextPrimary else TextMuted

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
        )
    }
}
