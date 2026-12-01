package com.tuner.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuner.BuildConfig
import com.tuner.ui.theme.*
import com.tuner.viewmodel.RadioViewModel

private val ALL_COUNTRIES = listOf(
    "US" to "United States",
    "GB" to "United Kingdom",
    "IN" to "India",
    "CA" to "Canada",
    "AU" to "Australia",
    "DE" to "Germany",
    "FR" to "France",
    "JP" to "Japan",
    "BR" to "Brazil",
    "ES" to "Spain",
    "IT" to "Italy",
    "NL" to "Netherlands",
    "KR" to "South Korea",
    "MX" to "Mexico"
)

private val ALL_LANGUAGES = listOf(
    "english" to "English",
    "spanish" to "Spanish",
    "hindi" to "Hindi",
    "french" to "French",
    "german" to "German",
    "japanese" to "Japanese",
    "portuguese" to "Portuguese",
    "italian" to "Italian",
    "arabic" to "Arabic",
    "korean" to "Korean"
)

@Composable
fun SettingsScreen(viewModel: RadioViewModel, onNavigateBack: () -> Unit) {
    val preferredCountries by viewModel.preferredCountry.collectAsState()
    val preferredLanguage by viewModel.preferredLanguage.collectAsState()
    val updateAvailableUrl by viewModel.updateAvailableUrl.collectAsState()
    val updateStatus by viewModel.updateStatus.collectAsState()
    val isAdminModeEnabled by viewModel.isAdminModeEnabled.collectAsState()
    val apiLatency by viewModel.apiLatency.collectAsState()
    val audioOutput by viewModel.audioOutput.collectAsState()
    val audioDevices by viewModel.audioDevices.collectAsState()

    var tapCount by remember { mutableIntStateOf(0) }
    var filterText by remember { mutableStateOf("") }
    var showAudioSheet by remember { mutableStateOf(false) }

    val filteredCountries = remember(filterText) {
        if (filterText.isBlank()) ALL_COUNTRIES
        else ALL_COUNTRIES.filter { it.second.contains(filterText, ignoreCase = true) || it.first.equals(filterText, ignoreCase = true) }
    }
    val filteredLanguages = remember(filterText) {
        if (filterText.isBlank()) ALL_LANGUAGES
        else ALL_LANGUAGES.filter { it.second.contains(filterText, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgBase)
            .statusBarsPadding(),
        verticalArrangement = Arrangement.Top
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(
                "Settings",
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Hairline))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Fast filter for Regions & Languages
            Surface(
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(8.dp),
                color = BgSurface,
                border = BorderStroke(1.dp, Hairline)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Icon(TunerIcons.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = filterText,
                        onValueChange = { filterText = it },
                        singleLine = true,
                        cursorBrush = SolidColor(AccentPrimary),
                        textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                        decorationBox = { inner ->
                            if (filterText.isEmpty()) Text("Filter countries or languages", color = TextMuted, fontSize = 13.sp)
                            inner()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Regions
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Preferred regions", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    if (preferredCountries.isNotEmpty()) {
                        Text(
                            "Clear",
                            fontSize = 12.sp,
                            color = AccentPrimary,
                            modifier = Modifier.clickable { viewModel.clearCountries() }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        val isGlobal = preferredCountries.isEmpty()
                        FilterChipPill(
                            label = "Global",
                            selected = isGlobal,
                            onClick = { viewModel.clearCountries() }
                        )
                    }
                    items(filteredCountries, key = { it.first }) { (code, name) ->
                        val isSelected = preferredCountries.contains(code)
                        FilterChipPill(
                            label = name,
                            selected = isSelected,
                            onClick = { viewModel.setPreferences(code, "") }
                        )
                    }
                }
            }

            // Languages
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Preferred languages", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    if (preferredLanguage.isNotEmpty()) {
                        Text(
                            "Clear",
                            fontSize = 12.sp,
                            color = AccentPrimary,
                            modifier = Modifier.clickable { viewModel.clearLanguages() }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        val isAny = preferredLanguage.isEmpty()
                        FilterChipPill(
                            label = "Any language",
                            selected = isAny,
                            onClick = { viewModel.clearLanguages() }
                        )
                    }
                    items(filteredLanguages, key = { it.first }) { (code, name) ->
                        val isSelected = preferredLanguage.contains(code)
                        FilterChipPill(
                            label = name,
                            selected = isSelected,
                            onClick = { viewModel.setPreferences("", code) }
                        )
                    }
                }
            }

            // Audio Output / Bluetooth
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Audio output", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                val outputType = audioOutput.substringBefore("|", "SPEAKER")
                val deviceName = audioOutput.substringAfter("|", "Phone Speaker")
                val outputIcon = when (outputType) {
                    "BLUETOOTH" -> TunerIcons.Bluetooth
                    "WIRED" -> TunerIcons.Headphones
                    else -> TunerIcons.Speaker
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BgSurface,
                    border = BorderStroke(1.dp, Hairline),
                    modifier = Modifier.fillMaxWidth().clickable { showAudioSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(BgRaised),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = outputIcon,
                                contentDescription = null,
                                tint = if (outputType == "BLUETOOTH") AccentPrimary else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(deviceName, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                            Text("Tap to manage Bluetooth and audio devices", color = TextMuted, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Application Status
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Updates", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                val lastChecked by viewModel.lastCheckedTimestamp.collectAsState()

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BgSurface,
                    border = BorderStroke(1.dp, Hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Check for updates", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                                lastChecked?.let {
                                    Spacer(Modifier.height(2.dp))
                                    Text(it, color = TextMuted, fontSize = 12.sp)
                                }
                            }

                            if (updateStatus == RadioViewModel.UpdateStatus.CHECKING) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AccentPrimary, strokeWidth = 2.dp)
                            } else {
                                TextButton(onClick = { viewModel.notifyCheckForUpdatesManual() }) {
                                    Text("Check now", color = AccentPrimary, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                }
                            }
                        }

                        if (updateStatus == RadioViewModel.UpdateStatus.AVAILABLE && updateAvailableUrl != null) {
                            Spacer(Modifier.height(12.dp))
                            val context = LocalContext.current
                            Button(
                                onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(updateAvailableUrl))) },
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TextPrimary,
                                    contentColor = BgDeepest
                                )
                            ) {
                                Text("Download update", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        } else if (updateStatus == RadioViewModel.UpdateStatus.UP_TO_DATE) {
                            Spacer(Modifier.height(8.dp))
                            Text("You are on the latest version", color = SemanticPositive, fontSize = 13.sp)
                        } else if (updateStatus == RadioViewModel.UpdateStatus.ERROR) {
                            Spacer(Modifier.height(8.dp))
                            Text("Unable to reach update server", color = SemanticNegative, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Developer Dashboard
            AnimatedVisibility(visible = isAdminModeEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Diagnostics", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AccentPrimary)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BgSurface,
                        border = BorderStroke(1.dp, Hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Memory heap", color = TextPrimary, fontSize = 13.sp)
                                Text(viewModel.getMemoryUsage(), color = TextSecondary, fontSize = 13.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("API latency", color = TextPrimary, fontSize = 13.sp)
                                Text("${apiLatency} ms", color = TextSecondary, fontSize = 13.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("ABI", color = TextPrimary, fontSize = 13.sp)
                                Text(Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown", color = TextSecondary, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // About
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("About", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BgSurface,
                    border = BorderStroke(1.dp, Hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BgRaised),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(TunerIcons.RadioWave, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                val hasUpdate by viewModel.hasUpdateBadge.collectAsState()
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Tuner Android", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                                    if (hasUpdate) {
                                        Spacer(Modifier.width(8.dp))
                                        Box(modifier = Modifier.size(6.dp).background(AccentPrimary, CircleShape))
                                    }
                                }
                                Text("40,000+ public AM/FM stations", color = TextMuted, fontSize = 12.sp)
                            }
                        }
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            color = TextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable {
                                tapCount++
                                if (tapCount >= 7) {
                                    viewModel.toggleAdminMode()
                                    tapCount = 0
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showAudioSheet) {
        AudioOutputSheet(
            devices = audioDevices,
            onRefresh = { viewModel.updateAudioOutput() },
            onDismiss = { showAudioSheet = false }
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) BgRaised else BgSurface,
        border = BorderStroke(1.dp, if (selected) AccentPrimary.copy(alpha = 0.5f) else Hairline),
        modifier = Modifier.height(36.dp).clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = label,
                color = if (selected) TextPrimary else TextSecondary,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
            )
        }
    }
}
