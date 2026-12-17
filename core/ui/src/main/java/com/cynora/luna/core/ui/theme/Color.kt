package com.cynora.luna.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object LunaColors {
    val DeepBlack = Color(0xFF07060D)
    val SurfaceDark = Color(0xFF12101F)
    val SurfaceVariant = Color(0xFF1D1A30)
    val Gold = Color(0xFFE5C675)
    val GoldLight = Color(0xFFF6E2A1)
    val MysticPurple = Color(0xFFA78BFA)
    val Moonlight = Color(0xFFC7D2FE)
    val RoseAccent = Color(0xFFF472B6)
    val TextPrimary = Color(0xFFF5F3FF)
    val TextSecondary = Color(0xFFA8A3BE)
    val Error = Color(0xFFFB7185)
    val Success = Color(0xFF34D399)
    val Warning = Color(0xFFFBBF24)

    // Eski kodlardaki kısa isimler için alias
    val Surface: Color get() = SurfaceDark
    val SurfaceVar: Color get() = SurfaceVariant
    val Purple: Color get() = MysticPurple
    val Text: Color get() = TextPrimary
    val TextSec: Color get() = TextSecondary

    // 2027+ frosted obsidian glass surfaces with specular top-left highlight
    val GlassFill = Color(0xFF171429).copy(alpha = 0.68f)
    val GlassBorder: BorderStroke = BorderStroke(
        width = 0.85.dp,
        brush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.24f),
                Gold.copy(alpha = 0.34f),
                MysticPurple.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.04f)
            )
        )
    )
}

val LunaDark = darkColorScheme(
    primary = LunaColors.Gold,
    onPrimary = Color(0xFF121212),
    primaryContainer = LunaColors.GoldLight,
    onPrimaryContainer = Color(0xFF121212),
    secondary = LunaColors.MysticPurple,
    onSecondary = Color.White,
    secondaryContainer = LunaColors.MysticPurple.copy(alpha = 0.3f),
    onSecondaryContainer = Color.White,
    background = LunaColors.DeepBlack,
    onBackground = LunaColors.TextPrimary,
    surface = LunaColors.SurfaceDark,
    onSurface = LunaColors.TextPrimary,
    surfaceVariant = LunaColors.SurfaceVariant,
    onSurfaceVariant = LunaColors.TextSecondary,
    error = LunaColors.Error,
    onError = Color.Black
)
