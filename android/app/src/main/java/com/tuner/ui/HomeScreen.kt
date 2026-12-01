package com.tuner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tuner.model.Station
import com.tuner.ui.theme.*
import com.tuner.viewmodel.RadioViewModel

private data class NetworkFilter(val name: String, val label: String)

private val NETWORK_FILTERS = listOf(
    NetworkFilter("BBC", "BBC Radio"),
    NetworkFilter("Capital FM", "Capital FM"),
    NetworkFilter("NPR", "NPR"),
    NetworkFilter("Heart", "Heart UK"),
    NetworkFilter("Kiss", "KISS"),
    NetworkFilter("Classical", "Classical")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: RadioViewModel,
    onPlayStation: (Station) -> Unit,
    onNavigateSettings: () -> Unit
) {
    val stations by viewModel.stations.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val currentStation by viewModel.currentStation.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val currentFeed by viewModel.currentFeed.collectAsState()
    val preferredCountries by viewModel.preferredCountry.collectAsState()
    val preferredLanguages by viewModel.preferredLanguage.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedNetwork by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(BgBase)) {
                TopAppBar(
                    title = {
                        AsyncImage(
                            model = "file:///android_asset/logo.svg",
                            contentDescription = "Tuner",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.height(22.dp)
                        )
                    },
                    actions = {
                        val hasUpdate by viewModel.hasUpdateBadge.collectAsState()
                        val hasFilters = preferredCountries.isNotEmpty() || preferredLanguages.isNotEmpty()
                        if (hasFilters) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BgSurface,
                                border = BorderStroke(1.dp, Hairline),
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .clickable(onClick = onNavigateSettings)
                            ) {
                                Text(
                                    text = (preferredCountries + preferredLanguages).take(2).joinToString(" · "),
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        TactileIconButton(onClick = onNavigateSettings, size = 40.dp) {
                            Box {
                                Icon(
                                    imageVector = TunerIcons.Sliders,
                                    contentDescription = "Settings",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                if (hasUpdate) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .align(Alignment.TopEnd)
                                            .background(AccentPrimary, CircleShape)
                                            .border(1.5.dp, BgBase, CircleShape)
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = BgBase)
                )

                // Search bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = BgSurface,
                        border = BorderStroke(1.dp, Hairline)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = TunerIcons.Search,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { q ->
                                    searchQuery = q
                                    selectedNetwork = null
                                    if (q.isBlank()) viewModel.fetchDiscover()
                                    else if (q.length >= 2) viewModel.fetchNetwork(q)
                                },
                                singleLine = true,
                                cursorBrush = SolidColor(AccentPrimary),
                                textStyle = TextStyle(
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                decorationBox = { innerTextField ->
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            "Search stations",
                                            color = TextMuted,
                                            fontSize = 14.sp
                                        )
                                    }
                                    innerTextField()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Hairline))
            }
        },
        containerColor = BgBase
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Feed selector
            item(span = { GridItemSpan(maxLineSpan) }, contentType = { "feed_bar" }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isGlobal = currentFeed == "GLOBAL" && selectedNetwork == null && searchQuery.isEmpty()
                    val isTrending = currentFeed == "TRENDING"
                    val isNews = currentFeed == "NEWS"

                    FeedChip(
                        label = "Global",
                        selected = isGlobal,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.fetchDiscover()
                            selectedNetwork = null
                            searchQuery = ""
                        }
                    )
                    FeedChip(
                        label = "Pop",
                        selected = isTrending,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.fetchByGenre("pop")
                            viewModel.setFeed("TRENDING")
                            selectedNetwork = null
                        }
                    )
                    FeedChip(
                        label = "News",
                        selected = isNews,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.fetchByGenre("news")
                            viewModel.setFeed("NEWS")
                            selectedNetwork = null
                        }
                    )
                }
            }

            // Network filter chips
            item(span = { GridItemSpan(maxLineSpan) }, contentType = { "network_bar" }) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(NETWORK_FILTERS, key = { it.name }) { network ->
                        val isSelected = selectedNetwork == network.name
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) BgRaised else BgSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) AccentPrimary.copy(alpha = 0.5f) else Hairline
                            ),
                            modifier = Modifier
                                .height(34.dp)
                                .clickable {
                                    selectedNetwork = if (isSelected) null else network.name
                                    searchQuery = ""
                                    if (isSelected) viewModel.fetchDiscover() else viewModel.fetchNetwork(network.name)
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = network.label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                                    color = if (isSelected) TextPrimary else TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Section title
            item(span = { GridItemSpan(maxLineSpan) }, contentType = { "section_header" }) {
                Text(
                    text = selectedNetwork ?: if (searchQuery.isNotBlank()) "Search results" else "Stations",
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Station grid
            if (isLoading) {
                items(8, contentType = { "skeleton" }) { SkeletonCard() }
            } else {
                items(stations, key = { it.stationuuid }, contentType = { "station" }) { station ->
                    StationCard(
                        station = station,
                        isActive = currentStation?.stationuuid == station.stationuuid,
                        isFavorite = favorites.contains(station.stationuuid),
                        onClick = { onPlayStation(station) },
                        onToggleFavorite = { viewModel.toggleFavorite(station.stationuuid) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) TextPrimary else BgSurface,
        border = if (selected) null else BorderStroke(1.dp, Hairline),
        modifier = modifier.height(36.dp).clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (selected) BgDeepest else TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun StationCard(
    station: Station,
    isActive: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = station.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BgRaised)
                )
                TactileIconButton(onClick = onToggleFavorite, size = 32.dp) {
                    AnimatedHeartIcon(isFavorite = isFavorite, size = 18.dp, inactiveTint = TextMuted)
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
                    val code = station.countrycode?.takeIf { it.isNotBlank() } ?: "INTL"
                    Text(
                        text = if (tag.isNullOrEmpty()) code else "$code · $tag",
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

@Composable
fun SkeletonCard() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = BgSurface,
        border = BorderStroke(1.dp, Hairline),
        modifier = Modifier.fillMaxWidth().height(148.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BgRaised)
            )
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BgRaised)
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BgRaised)
                )
            }
        }
    }
}
