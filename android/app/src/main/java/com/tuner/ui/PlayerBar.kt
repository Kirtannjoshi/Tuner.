package com.tuner.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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

@Composable
fun PlayerBar(
    station: Station,
    isPlaying: Boolean,
    isFavorite: Boolean,
    audioOutput: String = "SPEAKER|Phone Speaker",
    onPlayPause: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenAudioOutput: () -> Unit,
    onExpand: () -> Unit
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
            .size(128)
            .crossfade(false)
            .build()
    }

    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.90f else 1f,
        animationSpec = tween(130, easing = TunerEaseOut),
        label = "mini_play_scale"
    )

    Surface(
        color = BgRaised,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HairlineStrong),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onExpand
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BgSurface)
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = station.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isPlaying) {
                        LiveEqualizerBars()
                    }
                    val subtitle = when {
                        outputType == "BLUETOOTH" -> deviceName
                        outputType == "WIRED" -> deviceName
                        isPlaying -> "Live"
                        else -> "Paused"
                    }
                    Text(
                        text = subtitle,
                        color = if (outputType == "BLUETOOTH" || isPlaying) AccentPrimary else TextMuted,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            TactileIconButton(onClick = onOpenAudioOutput, size = 36.dp) {
                Icon(
                    imageVector = outputIcon,
                    contentDescription = "Audio output",
                    tint = if (outputType == "BLUETOOTH") AccentPrimary else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            TactileIconButton(onClick = onToggleFavorite, size = 36.dp) {
                AnimatedHeartIcon(isFavorite = isFavorite, size = 18.dp, inactiveTint = TextSecondary)
            }

            Spacer(Modifier.width(4.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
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
                    transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(110)) },
                    label = "play_pause"
                ) { playing ->
                    Icon(
                        imageVector = if (playing) TunerIcons.Pause else TunerIcons.Play,
                        contentDescription = if (playing) "Pause" else "Play",
                        tint = BgDeepest,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
