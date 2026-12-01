package com.tuner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.tuner.viewmodel.RadioViewModel

@Composable
fun LibraryScreen(viewModel: RadioViewModel, onPlayStation: (Station) -> Unit) {
    val likedStations by viewModel.favoriteStations.collectAsState()
    val currentStation by viewModel.currentStation.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgBase)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Library",
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${likedStations.size} saved",
                fontSize = 12.sp,
                color = TextMuted
            )
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Hairline))

        if (likedStations.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = TunerIcons.HeartOutline,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("No saved stations", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Tap the heart on any station to save it here", color = TextMuted, fontSize = 13.sp)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(likedStations, key = { it.stationuuid }, contentType = { "station" }) { station ->
                    LibraryStationCard(
                        station = station,
                        isActive = currentStation?.stationuuid == station.stationuuid,
                        onClick = { onPlayStation(station) },
                        onUnlike = { viewModel.toggleFavorite(station.stationuuid) }
                    )
                }
            }
        }
    }
}

@Composable
fun LibraryStationCard(
    station: Station,
    isActive: Boolean,
    onClick: () -> Unit,
    onUnlike: () -> Unit
) {
    val context = LocalContext.current
    val imageRequest = remember(station.favicon) {
        ImageRequest.Builder(context)
            .data(station.favicon)
            .size(128)
            .crossfade(false)
            .build()
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) BgRaised else BgSurface,
        border = BorderStroke(
            1.dp,
            if (isActive) AccentPrimary.copy(alpha = 0.45f) else Hairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BgRaised)
                )
                TactileIconButton(onClick = onUnlike, size = 32.dp) {
                    AnimatedHeartIcon(isFavorite = true, size = 18.dp)
                }
            }
            Column {
                Text(
                    text = station.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isActive) {
                        Box(modifier = Modifier.size(6.dp).background(AccentPrimary, CircleShape))
                    }
                    val tag = remember(station.tags) {
                        station.tags?.split(",")?.firstOrNull()?.trim()?.replaceFirstChar { it.uppercase() }
                    }
                    val location = station.countrycode?.takeIf { it.isNotBlank() } ?: "INTL"
                    Text(
                        text = if (tag.isNullOrEmpty()) location else "$location · $tag",
                        color = if (isActive) AccentPrimary else TextMuted,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
