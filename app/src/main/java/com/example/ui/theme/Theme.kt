package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalTextScale = compositionLocalOf { 1.0f }

private val KalamoraDarkColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = DeepGoldInk,
    primaryContainer = BronzeVelvet,
    onPrimaryContainer = ChampagneGold,
    secondary = ParchmentGold,
    onSecondary = DeepGoldInk,
    secondaryContainer = CharcoalHigh,
    onSecondaryContainer = IvoryPaper,
    tertiary = TerracottaRose,
    onTertiary = DeepGoldInk,
    tertiaryContainer = Color(0xFF3A231E),
    onTertiaryContainer = Color(0xFFFFDAD2),
    background = ObsidianBlack,
    onBackground = IvoryPaper,
    surface = CharcoalSurface,
    onSurface = IvoryPaper,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = MutedStone,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalElevated,
    surfaceContainerHigh = CharcoalHigh,
    surfaceContainerHighest = Color(0xFF2E2E38),
    outline = HairlineCharcoal,
    outlineVariant = SubtleGoldBorder,
    error = ErrorCrimsonDark,
    onError = Color(0xFF3B0907)
)

private val KalamoraLightColorScheme = lightColorScheme(
    primary = BurnishedGold,
    onPrimary = Color.White,
    primaryContainer = GildedCream,
    onPrimaryContainer = DeepBronzeText,
    secondary = WarmSepiaAccent,
    onSecondary = Color.White,
    secondaryContainer = SoftLinenHigh,
    onSecondaryContainer = EspressoInk,
    tertiary = TerracottaLight,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFADDD6),
    onTertiaryContainer = Color(0xFF4A1810),
    background = WarmPaperBg,
    onBackground = EspressoInk,
    surface = SoftParchment,
    onSurface = EspressoInk,
    surfaceVariant = FolioWhite,
    onSurfaceVariant = WarmUmber,
    surfaceContainerLowest = FolioWhite,
    surfaceContainerLow = WarmPaperBg,
    surfaceContainer = SoftParchment,
    surfaceContainerHigh = SoftLinenHigh,
    surfaceContainerHighest = Color(0xFFE3D8C5),
    outline = ParchmentOutline,
    outlineVariant = Color(0xFFD4C19C),
    error = ErrorCrimsonLight,
    onError = Color.White
)

private val KalamoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KalamoraTheme(
    darkTheme: Boolean = true,
    textScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KalamoraDarkColorScheme else KalamoraLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalTextScale provides textScale) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KalamoraTypography,
            shapes = KalamoraShapes,
            content = content
        )
    }
}
