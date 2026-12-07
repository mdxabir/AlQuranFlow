package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.preferences.ReadingTheme

@Immutable
data class MushafExtendedColors(
    val paperBackground: Color,
    val paperSurface: Color,
    val emeraldAccent: Color,
    val goldAccent: Color,
    val goldSoftContainer: Color,
    val arabicInk: Color,
    val bengaliInk: Color,
    val mutedInk: Color,
    val hairline: Color,
    val ayahHighlight: Color,
    val ayahNumberColor: Color,
    val isDark: Boolean
)

val LocalMushafColors = staticCompositionLocalOf {
    MushafExtendedColors(
        paperBackground = MushafPaperLight,
        paperSurface = MushafPaperSurfaceLight,
        emeraldAccent = DeepEmeraldLight,
        goldAccent = MutedGoldLight,
        goldSoftContainer = MutedGoldContainerLight,
        arabicInk = ArabicInkLight,
        bengaliInk = BodyInkLight,
        mutedInk = MutedInkLight,
        hairline = HairlineLight,
        ayahHighlight = AyahHighlightLight,
        ayahNumberColor = AyahNumberBadgeLight,
        isDark = false
    )
}

private val LightMushafColorScheme = lightColorScheme(
    primary = DeepEmeraldLight,
    onPrimary = Color(0xFFFDFBF7),
    primaryContainer = DeepEmeraldContainerLight,
    onPrimaryContainer = Color(0xFF072B21),
    secondary = MutedGoldLight,
    onSecondary = Color(0xFFFDFBF7),
    secondaryContainer = MutedGoldContainerLight,
    onSecondaryContainer = Color(0xFF42310B),
    tertiary = Color(0xFF285F4D),
    onTertiary = Color(0xFFFDFBF7),
    background = MushafPaperLight,
    onBackground = ArabicInkLight,
    surface = MushafPaperElevatedLight,
    onSurface = ArabicInkLight,
    surfaceVariant = MushafPaperSurfaceLight,
    onSurfaceVariant = MutedInkLight,
    outline = HairlineLight,
    outlineVariant = Color(0xFFE7DEC9)
)

private val DarkMushafColorScheme = darkColorScheme(
    primary = DeepEmeraldDark,
    onPrimary = Color(0xFF072219),
    primaryContainer = DeepEmeraldContainerDark,
    onPrimaryContainer = Color(0xFFC9EBDD),
    secondary = MutedGoldDark,
    onSecondary = Color(0xFF241B07),
    secondaryContainer = MutedGoldContainerDark,
    onSecondaryContainer = Color(0xFFF4E2B6),
    tertiary = Color(0xFF7AC2A7),
    onTertiary = Color(0xFF0A241B),
    background = MushafPaperDark,
    onBackground = ArabicInkDark,
    surface = MushafPaperSurfaceDark,
    onSurface = ArabicInkDark,
    surfaceVariant = MushafPaperElevatedDark,
    onSurfaceVariant = MutedInkDark,
    outline = HairlineDark,
    outlineVariant = Color(0xFF252D28)
)

@Composable
fun AlQuranMushafTheme(
    readingTheme: ReadingTheme = ReadingTheme.LIGHT_PAPER,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (readingTheme) {
        ReadingTheme.LIGHT_PAPER -> false
        ReadingTheme.DARK_READING -> true
        ReadingTheme.AUTOMATIC -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDarkTheme) DarkMushafColorScheme else LightMushafColorScheme
    val extendedColors = if (useDarkTheme) {
        MushafExtendedColors(
            MushafPaperDark, MushafPaperSurfaceDark, DeepEmeraldDark, MutedGoldDark, MutedGoldContainerDark,
            ArabicInkDark, BodyInkDark, MutedInkDark, HairlineDark, AyahHighlightDark, AyahNumberBadgeDark, true
        )
    } else {
        MushafExtendedColors(
            MushafPaperLight, MushafPaperSurfaceLight, DeepEmeraldLight, MutedGoldLight, MutedGoldContainerLight,
            ArabicInkLight, BodyInkLight, MutedInkLight, HairlineLight, AyahHighlightLight, AyahNumberBadgeLight, false
        )
    }
    CompositionLocalProvider(LocalMushafColors provides extendedColors) {
        MaterialTheme(colorScheme = colorScheme, typography = MushafTypography, content = content)
    }
}
