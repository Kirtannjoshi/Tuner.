package com.tuner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tuner.model.TVChannel
import com.tuner.ui.theme.*
import com.tuner.viewmodel.RadioViewModel

@Composable
fun ExtraScreen(viewModel: RadioViewModel, onPlayChannel: (TVChannel) -> Unit) {
    val channels by viewModel.tvChannels.collectAsState()
    var selectedCategory by remember { mutableStateOf("ALL") }

    val categories = listOf(
        "ALL" to "All",
        "NEWS" to "News",
        "SCIENCE" to "Science",
        "ENTERTAINMENT" to "Entertainment"
    )

    val filteredChannels = remember(selectedCategory, channels) {
        if (selectedCategory == "ALL") channels else channels.filter { it.category == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize().background(BgBase)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Live TV",
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${filteredChannels.size} channels",
                color = TextMuted,
                fontSize = 12.sp
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (key, label) ->
                val isSelected = selectedCategory == key
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) BgRaised else BgSurface,
                    border = BorderStroke(1.dp, if (isSelected) AccentPrimary.copy(alpha = 0.5f) else Hairline),
                    modifier = Modifier.height(34.dp).clickable { selectedCategory = key }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = label,
                            color = if (isSelected) TextPrimary else TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Hairline))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredChannels, key = { it.id }) { channel ->
                TVChannelCard(channel = channel, onClick = { onPlayChannel(channel) })
            }
        }
    }
}

@Composable
fun TVChannelCard(channel: TVChannel, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = BgSurface,
        border = BorderStroke(1.dp, Hairline),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.1f)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = channel.thumbnail,
                contentDescription = channel.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, BgDeepest.copy(alpha = 0.92f)),
                        startY = 0.35f
                    )
                )
            )

            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).background(AccentPrimary, CircleShape))
                    Text(
                        text = "Live",
                        color = AccentPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = channel.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = channel.category.lowercase().replaceFirstChar { it.uppercase() },
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}
