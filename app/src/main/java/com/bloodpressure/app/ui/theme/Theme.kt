package com.bloodpressure.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ===== 品牌绿 =====
val Emerald = Color(0xFF0FB981)
val EmeraldDeep = Color(0xFF059669)
val EmeraldSoft = Color(0xFFD6F5E8)
val RedAlert = Color(0xFFF2545B)
val BlueDia = Color(0xFF3B82F6)

/**
 * 流体云风格附加色板：Material3 配色之外的部分（玻璃卡片渐变、描边、背景光晕）。
 */
data class FluidStyle(
    val cardTop: Color,
    val cardBottom: Color,
    val border: Color,
    val borderStrong: Color,
    val glowA: Color,
    val glowB: Color,
    val scrim: Color,
    val isDark: Boolean
)

val LocalFluidStyle = staticCompositionLocalOf {
    FluidStyle(
        cardTop = Color.White,
        cardBottom = Color.White,
        border = Color(0xFFE3EDE9),
        borderStrong = Color(0xFFCFE0DA),
        glowA = Color.Transparent,
        glowB = Color.Transparent,
        scrim = Color(0x1A000000),
        isDark = false
    )
}

private val LightColors = lightColorScheme(
    primary = Emerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = Color(0xFF04543A),
    secondary = Color(0xFF14B8A6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDF6F3),
    onSecondaryContainer = Color(0xFF075E56),
    background = Color(0xFFEFF4F2),
    onBackground = Color(0xFF10201B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF10201B),
    surfaceVariant = Color(0xFFE7EFEC),
    onSurfaceVariant = Color(0xFF5C7169),
    outline = Color(0xFFC9D8D2),
    outlineVariant = Color(0xFFDDE8E4),
    error = RedAlert,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF35DCA4),
    onPrimary = Color(0xFF04231A),
    primaryContainer = Color(0xFF0C3A2C),
    onPrimaryContainer = Color(0xFFA8F0D6),
    secondary = Color(0xFF4FD1C5),
    onSecondary = Color(0xFF04231F),
    secondaryContainer = Color(0xFF0D3B36),
    onSecondaryContainer = Color(0xFFB6F2EC),
    background = Color(0xFF070C0B),
    onBackground = Color(0xFFE9F1EE),
    surface = Color(0xFF121A18),
    onSurface = Color(0xFFE9F1EE),
    surfaceVariant = Color(0xFF1C2624),
    onSurfaceVariant = Color(0xFF93A6A0),
    outline = Color(0xFF2B3835),
    outlineVariant = Color(0xFF212C29),
    error = Color(0xFFFF7A80),
    onError = Color(0xFF2A0507)
)

private val LightFluid = FluidStyle(
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFF6FBF9),
    border = Color(0xFFE1ECE8),
    borderStrong = Color(0xFFC9DFD8),
    glowA = Color(0xFFB4F1D9),
    glowB = Color(0xFFCBE3FF),
    scrim = Color(0x14000000),
    isDark = false
)

private val DarkFluid = FluidStyle(
    cardTop = Color(0xFF18211F),
    cardBottom = Color(0xFF0F1716),
    border = Color(0xFF26332F),
    borderStrong = Color(0xFF35453F),
    glowA = Color(0xFF0F4433),
    glowB = Color(0xFF102A3D),
    scrim = Color(0x66000000),
    isDark = true
)

@Composable
fun BpTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    CompositionLocalProvider(LocalFluidStyle provides if (darkTheme) DarkFluid else LightFluid) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            content = content
        )
    }
}