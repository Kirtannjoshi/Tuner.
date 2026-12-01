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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuner.BuildConfig
import com.tuner.ui.theme.*
import com.tuner.viewmodel.RadioViewModel

@Composable
fun SettingsScreen(viewModel: RadioViewModel, onNavigateBack: () -> Unit) {
    val preferredCountries by viewModel.preferredCountry.collectAsState()
    val preferredLanguage by viewModel.preferredLanguage.collectAsState()
    val updateAvailableUrl by viewModel.updateAvailableUrl.collectAsState()
    val updateStatus by viewModel.updateStatus.collectAsState()
    val isAdminModeEnabled by viewModel.isAdminModeEnabled.collectAsState()
    val apiLatency by viewModel.apiLatency.collectAsState()
    var tapCount by remember { mutableIntStateOf(0) }

    val countries = listOf(
        "" to "Global",
        "US" to "United States",
        "GB" to "United Kingdom",
        "IN" to "India",
        "CA" to "Canada",
        "AU" to "Australia",
        "DE" to "Germany",
        "FR" to "France"
    )
    val languages = listOf(
        "" to "Any language",
        "english" to "English",
        "spanish" to "Spanish",
        "hindi" to "Hindi",
        "french" to "French",
        "german" to "German"
    )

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
            // Regions
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Preferred regions", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(countries) { (code, name) ->
                        val isSelected = if (code.isEmpty()) preferredCountries.isEmpty() else preferredCountries.contains(code)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) BgRaised else BgSurface,
                            border = BorderStroke(1.dp, if (isSelected) AccentPrimary.copy(alpha = 0.5f) else Hairline),
                            modifier = Modifier.height(36.dp).clickable {
                                if (code.isEmpty()) {
                                    preferredCountries.forEach { viewModel.setPreferences(it, "") }
                                } else {
                                    viewModel.setPreferences(code, "")
                                }
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    name,
                                    color = if (isSelected) TextPrimary else TextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // Languages
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Preferred languages", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(languages) { (code, name) ->
                        val isSelected = if (code.isEmpty()) preferredLanguage.isEmpty() else preferredLanguage.contains(code)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) BgRaised else BgSurface,
                            border = BorderStroke(1.dp, if (isSelected) AccentPrimary.copy(alpha = 0.5f) else Hairline),
                            modifier = Modifier.height(36.dp).clickable {
                                if (code.isEmpty()) {
                                    preferredLanguage.forEach { viewModel.setPreferences("", it) }
                                } else {
                                    viewModel.setPreferences("", code)
                                }
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    name,
                                    color = if (isSelected) TextPrimary else TextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                                )
                            }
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
                            Spacer(Modifier.height(16.dp))

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BgDeepest,
                                border = BorderStroke(1.dp, Hairline)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Update available", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Installing the update replaces the current app while keeping your saved stations and preferences.",
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }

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
                            Spacer(Modifier.height(10.dp))
                            Text("You are on the latest version", color = SemanticPositive, fontSize = 13.sp)
                        } else if (updateStatus == RadioViewModel.UpdateStatus.ERROR) {
                            Spacer(Modifier.height(10.dp))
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(BgRaised),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Radio, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tuner directory", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "Streaming 40,000+ public AM, FM, and internet radio stations.",
                                color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BgSurface,
                    border = BorderStroke(1.dp, Hairline),
                    modifier = Modifier.fillMaxWidth()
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
                            Icon(Icons.Outlined.Language, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Open broadcasts", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "Powered by the Radio-Browser public directory with zero accounts required.",
                                color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp
                            )
                        }
                    }
                }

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
                        Column {
                            val hasUpdate by viewModel.hasUpdateBadge.collectAsState()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Version", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                                if (hasUpdate) {
                                    Spacer(Modifier.width(8.dp))
                                    Box(modifier = Modifier.size(6.dp).background(AccentPrimary, CircleShape))
                                }
                            }
                            Text("Tuner Android", color = TextMuted, fontSize = 12.sp)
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
}
