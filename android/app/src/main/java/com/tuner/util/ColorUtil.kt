package com.tuner.util

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

@Composable
fun rememberDominantColor(imageUrl: String?): State<Color> {
    val defaultColor = Color(0xFF121212)
    val color = remember(imageUrl) { mutableStateOf(defaultColor) }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(imageUrl) {
        if (imageUrl == null) return@LaunchedEffect
        val request = coil.request.ImageRequest.Builder(context)
            .data(imageUrl)
            .allowHardware(false) // Necessary to get underlying pixels
            .size(128, 128) // Small size for faster color extraction
            .build()
        
        withContext(Dispatchers.IO) {
            val result = context.imageLoader.execute(request)
            if (result is coil.request.SuccessResult) {
                val bitmap = result.drawable.toBitmap()
                Palette.from(bitmap).generate { palette ->
                    // Favor vibrant colors for a "premium" ambient feel
                    val selectedColor = palette?.getVibrantColor(0)
                        ?.takeIf { it != 0 }
                        ?: palette?.getLightVibrantColor(0)
                        ?.takeIf { it != 0 }
                        ?: palette?.getDominantColor(0)
                        ?.takeIf { it != 0 }
                        ?: 0xFF121212.toInt()
                    
                    color.value = Color(selectedColor)
                }
            }
        }
    }
    return color
}
