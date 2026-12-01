package com.tuner.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuner.ui.theme.*
import com.tuner.viewmodel.AudioDeviceOption

val TunerEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

object TunerIcons {
    private fun strokeIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    val Compass: ImageVector by lazy {
        strokeIcon("TunerCompass") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                arcTo(10f, 10f, 0f, true, true, 11.99f, 2f)
                close()
                moveTo(16.24f, 7.76f)
                lineTo(14.12f, 14.12f)
                lineTo(7.76f, 16.24f)
                lineTo(9.88f, 9.88f)
                close()
            }
        }
    }

    val Bookmark: ImageVector by lazy {
        strokeIcon("TunerBookmark") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 21f)
                lineTo(12f, 17f)
                lineTo(5f, 21f)
                verticalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 7f, 3f)
                horizontalLineTo(17f)
                arcTo(2f, 2f, 0f, false, true, 19f, 5f)
                close()
            }
        }
    }

    val Sliders: ImageVector by lazy {
        strokeIcon("TunerSliders") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f); horizontalLineTo(10f)
                moveTo(14f, 7f); horizontalLineTo(20f)
                moveTo(12f, 4.5f); verticalLineTo(9.5f)
                moveTo(4f, 17f); horizontalLineTo(14f)
                moveTo(18f, 17f); horizontalLineTo(20f)
                moveTo(16f, 14.5f); verticalLineTo(19.5f)
            }
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("TunerSearch") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 3f)
                arcTo(8f, 8f, 0f, true, true, 10.99f, 3f)
                close()
                moveTo(21f, 21f)
                lineTo(16.65f, 16.65f)
            }
        }
    }

    val HeartOutline: ImageVector by lazy {
        strokeIcon("TunerHeartOutline") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 14f)
                curveTo(20.49f, 12.54f, 22f, 10.79f, 22f, 8.5f)
                curveTo(22f, 5.46f, 19.54f, 3f, 16.5f, 3f)
                curveTo(14.74f, 3f, 13.5f, 3.5f, 12f, 5f)
                curveTo(10.5f, 3.5f, 9.26f, 3f, 7.5f, 3f)
                curveTo(4.46f, 3f, 2f, 5.46f, 2f, 8.5f)
                curveTo(2f, 10.8f, 3.5f, 12.55f, 5f, 14f)
                lineTo(12f, 21f)
                close()
            }
        }
    }

    val HeartFilled: ImageVector by lazy {
        strokeIcon("TunerHeartFilled") {
            path(fill = SolidColor(Color.White)) {
                moveTo(19f, 14f)
                curveTo(20.49f, 12.54f, 22f, 10.79f, 22f, 8.5f)
                curveTo(22f, 5.46f, 19.54f, 3f, 16.5f, 3f)
                curveTo(14.74f, 3f, 13.5f, 3.5f, 12f, 5f)
                curveTo(10.5f, 3.5f, 9.26f, 3f, 7.5f, 3f)
                curveTo(4.46f, 3f, 2f, 5.46f, 2f, 8.5f)
                curveTo(2f, 10.8f, 3.5f, 12.55f, 5f, 14f)
                lineTo(12f, 21f)
                close()
            }
        }
    }

    val Play: ImageVector by lazy {
        strokeIcon("TunerPlay") {
            path(fill = SolidColor(Color.White)) {
                moveTo(7f, 5.25f)
                curveTo(7f, 4.65f, 7.66f, 4.28f, 8.17f, 4.6f)
                lineTo(19.67f, 11.35f)
                curveTo(20.17f, 11.64f, 20.17f, 12.36f, 19.67f, 12.65f)
                lineTo(8.17f, 19.4f)
                curveTo(7.66f, 19.72f, 7f, 19.35f, 7f, 18.75f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        strokeIcon("TunerPause") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6.5f, 5f); horizontalLineTo(10f); verticalLineTo(19f); horizontalLineTo(6.5f); close()
                moveTo(14f, 5f); horizontalLineTo(17.5f); verticalLineTo(19f); horizontalLineTo(14f); close()
            }
        }
    }

    val Bluetooth: ImageVector by lazy {
        strokeIcon("TunerBluetooth") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 7f)
                lineTo(17f, 17f)
                lineTo(12f, 22f)
                verticalLineTo(2f)
                lineTo(17f, 7f)
                lineTo(7f, 17f)
            }
        }
    }

    val Headphones: ImageVector by lazy {
        strokeIcon("TunerHeadphones") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 18f)
                verticalLineTo(12f)
                arcTo(9f, 9f, 0f, false, true, 21f, 12f)
                verticalLineTo(18f)
                moveTo(3f, 16f)
                horizontalLineTo(6f)
                verticalLineTo(20f)
                horizontalLineTo(4f)
                arcTo(1f, 1f, 0f, false, true, 3f, 19f)
                close()
                moveTo(18f, 16f)
                horizontalLineTo(21f)
                verticalLineTo(19f)
                arcTo(1f, 1f, 0f, false, true, 20f, 20f)
                horizontalLineTo(18f)
                close()
            }
        }
    }

    val Speaker: ImageVector by lazy {
        strokeIcon("TunerSpeaker") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 5f)
                lineTo(6f, 9f)
                horizontalLineTo(2f)
                verticalLineTo(15f)
                horizontalLineTo(6f)
                lineTo(11f, 19f)
                close()
                moveTo(15.54f, 8.46f)
                arcTo(5f, 5f, 0f, false, true, 15.54f, 15.54f)
                moveTo(18.5f, 5.5f)
                arcTo(9.2f, 9.2f, 0f, false, true, 18.5f, 18.5f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        strokeIcon("TunerChevronDown") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }
    }

    val ListQueue: ImageVector by lazy {
        strokeIcon("TunerListQueue") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6f); horizontalLineTo(20f)
                moveTo(4f, 12f); horizontalLineTo(14f)
                moveTo(4f, 18f); horizontalLineTo(14f)
                moveTo(18f, 14f); verticalLineTo(19f)
                moveTo(18f, 19f); lineTo(20.5f, 16.5f)
            }
        }
    }

    val RadioWave: ImageVector by lazy {
        strokeIcon("TunerRadioWave") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.9f, 19.1f)
                arcTo(10f, 10f, 0f, false, true, 4.9f, 4.9f)
                moveTo(7.8f, 16.2f)
                arcTo(6f, 6f, 0f, false, true, 7.8f, 7.8f)
                moveTo(16.2f, 7.8f)
                arcTo(6f, 6f, 0f, false, true, 16.2f, 16.2f)
                moveTo(19.1f, 4.9f)
                arcTo(10f, 10f, 0f, false, true, 19.1f, 19.1f)
                moveTo(12f, 10.5f)
                arcTo(1.5f, 1.5f, 0f, true, true, 11.99f, 10.5f)
                close()
            }
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("TunerCheck") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f)
                lineTo(9.5f, 17f)
                lineTo(19f, 7.5f)
            }
        }
    }
}

@Composable
fun TactileIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
    size: Dp = 40.dp,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = tween(140, easing = TunerEaseOut),
        label = "tactile_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        content()
    }
}

@Composable
fun AnimatedHeartIcon(
    isFavorite: Boolean,
    size: Dp = 18.dp,
    inactiveTint: Color = TextMuted
) {
    val tint by animateColorAsState(
        targetValue = if (isFavorite) AccentPrimary else inactiveTint,
        animationSpec = tween(160, easing = TunerEaseOut),
        label = "heart_tint"
    )
    val scale by animateFloatAsState(
        targetValue = if (isFavorite) 1.12f else 1f,
        animationSpec = tween(180, easing = TunerEaseOut),
        label = "heart_scale"
    )

    Icon(
        imageVector = if (isFavorite) TunerIcons.HeartFilled else TunerIcons.HeartOutline,
        contentDescription = if (isFavorite) "Remove from library" else "Save to library",
        tint = tint,
        modifier = Modifier.size(size).scale(scale)
    )
}

@Composable
fun LiveEqualizerBars(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "eq")
    val b1 by transition.animateFloat(0.3f, 1f, infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse), label = "b1")
    val b2 by transition.animateFloat(0.9f, 0.25f, infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse), label = "b2")
    val b3 by transition.animateFloat(0.4f, 0.95f, infiniteRepeatable(tween(480, easing = LinearEasing), RepeatMode.Reverse), label = "b3")

    Row(
        modifier = modifier.height(12.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Box(Modifier.width(2.dp).fillMaxHeight(b1).clip(RoundedCornerShape(1.dp)).background(AccentPrimary))
        Box(Modifier.width(2.dp).fillMaxHeight(b2).clip(RoundedCornerShape(1.dp)).background(AccentPrimary))
        Box(Modifier.width(2.dp).fillMaxHeight(b3).clip(RoundedCornerShape(1.dp)).background(AccentPrimary))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioOutputSheet(
    devices: List<AudioDeviceOption>,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { onRefresh() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BgSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(HairlineStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Audio output",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            devices.forEach { device ->
                val icon = when (device.kind) {
                    "BLUETOOTH" -> TunerIcons.Bluetooth
                    "WIRED" -> TunerIcons.Headphones
                    else -> TunerIcons.Speaker
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (device.isActive) BgRaised else BgDeepest,
                    border = BorderStroke(
                        1.dp,
                        if (device.isActive) AccentPrimary.copy(alpha = 0.45f) else Hairline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (device.isActive) AccentPrimary else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = device.name,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = if (device.isActive) FontWeight.Medium else FontWeight.Normal
                            )
                            Text(
                                text = when (device.kind) {
                                    "BLUETOOTH" -> "Bluetooth"
                                    "WIRED" -> "Wired audio"
                                    else -> "Device speaker"
                                },
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                        if (device.isActive) {
                            Icon(
                                imageVector = TunerIcons.Check,
                                contentDescription = "Active",
                                tint = AccentPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                    onDismiss()
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TextPrimary,
                    contentColor = BgDeepest
                ),
                modifier = Modifier.fillMaxWidth().height(44.dp)
            ) {
                Icon(TunerIcons.Bluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Connect Bluetooth device", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
