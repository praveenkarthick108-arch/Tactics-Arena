package com.prodapt.tacticsarena.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Custom game palette (kept separate from the Material color scheme). */
object Palette {
    val Background = Color(0xFF0B1020)
    val Surface = Color(0xFF161C2E)
    val SurfaceHi = Color(0xFF202A45)
    val Outline = Color(0xFF2C3753)
    val Gold = Color(0xFFFFC94D)
    val Blue = Color(0xFF5B8DEF)
    val Health = Color(0xFFE0533A)
    val Mana = Color(0xFF3FA7D6)
    val Xp = Color(0xFF8E7BEF)
    val Text = Color(0xFFE8EEF7)
    val TextMuted = Color(0xFF94A0B8)
    val Win = Color(0xFF5FC16E)
    val Loss = Color(0xFFE0533A)
}

private val DarkColors = darkColorScheme(
    primary = Palette.Blue,
    secondary = Palette.Gold,
    background = Palette.Background,
    surface = Palette.Surface,
    onPrimary = Color.White,
    onBackground = Palette.Text,
    onSurface = Palette.Text
)

private val AppTypography = Typography(
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp)
)

@Composable
fun TacticsArenaTheme(content: @Composable () -> Unit) {
    @Suppress("UNUSED_VARIABLE") val unused = isSystemInDarkTheme() // always dark themed
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        content = content
    )
}
