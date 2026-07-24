package com.example.tradetracker.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val DeepBlack = Color(0xFF000000)
val DarkGray = Color(0xFF1E1E1E)
val LightGray = Color(0xFF2C2C2C)
val ZerodhaGreen = Color(0xFF00D09C)
val ZerodhaRed = Color(0xFFFF5722)
val TextWhite = Color(0xFFFFFFFF)
val TextGray = Color(0xFFAAAAAA)

private val DarkColorScheme = darkColorScheme(
    primary = ZerodhaGreen,
    secondary = ZerodhaGreen,
    tertiary = ZerodhaRed,
    background = DeepBlack,
    surface = DarkGray,
    surfaceVariant = LightGray,
    onPrimary = TextWhite,
    onSecondary = TextWhite,
    onTertiary = TextWhite,
    onBackground = TextWhite,
    onSurface = TextWhite,
    onSurfaceVariant = TextWhite
)

@Composable
fun TradeTrackerTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}