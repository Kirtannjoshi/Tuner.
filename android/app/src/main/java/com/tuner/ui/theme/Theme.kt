package com.tuner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDeepest = Color(0xFF0F0F10)
val BgBase = Color(0xFF141415)
val BgSurface = Color(0xFF19191B)
val BgRaised = Color(0xFF232325)
val Hairline = Color(0x14EDEDED)
val HairlineStrong = Color(0x24EDEDED)

val AccentPrimary = Color(0xFFEC4899)
val AccentOn = Color(0xFF0F0F10)
val SemanticPositive = Color(0xFF4CC38A)
val SemanticNegative = Color(0xFFE5484D)

val TextPrimary = Color(0xFFEDEDED)
val TextSecondary = Color(0xFFA1A1A6)
val TextMuted = Color(0xFF85858B)

private val DarkColors = darkColorScheme(
    primary = AccentPrimary,
    secondary = TextPrimary,
    background = BgBase,
    surface = BgSurface,
    surfaceVariant = BgRaised,
    onPrimary = AccentOn,
    onSecondary = BgDeepest,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = Hairline
)

@Composable
fun TunerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
