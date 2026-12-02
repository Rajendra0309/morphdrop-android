package com.morphdrop.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.morphdrop.app.domain.model.AppThemeStyle
import com.morphdrop.app.domain.model.ConversionType

// ---------------------------------------------------------------------------
// Neo-brutalist palette — the v2.0.0 look. Light values are the website's
// exact hex (from the site's style.css); dark values are the light theme
// inverted: ink becomes the background, paper becomes the text and the
// borders, and each pastel flips to a darker, richer version of the same
// hue. Exact dark values are checked on device for contrast; the
// inversion rule above is what is fixed.
// ---------------------------------------------------------------------------

// Light theme — website palette
val BrutalistCanvasLight = Color(0xFFFFF9F0)
val BrutalistSurfaceLight = Color(0xFFFFFDF8)
val BrutalistInk = Color(0xFF141310)
val BrutalistPaper = Color(0xFFFFFDF8)
val BrutalistCreamLight = Color(0xFFEADDFF) // lavender
val BrutalistMintLight = Color(0xFFC9EFD4)
val BrutalistPeachLight = Color(0xFFFFD9D2)
val BrutalistLemonLight = Color(0xFFFDF097)
val BrutalistPeriLight = Color(0xFFDBE1FF)
val BrutalistSkyLight = Color(0xFFB9D2EF)
val BrutalistBlueLight = Color(0xFFD3E3FD)
val BrutalistRoseLight = Color(0xFFFCA5A5)

// Dark theme — inverted
val BrutalistCanvasDark = Color(0xFF141310)
val BrutalistSurfaceDark = Color(0xFF1C1915)
val BrutalistSurfaceContainerDark = Color(0xFF26221C)
val BrutalistCreamDark = Color(0xFF4A3D68)
val BrutalistMintDark = Color(0xFF234434)
val BrutalistPeachDark = Color(0xFF5C2E28)
val BrutalistLemonDark = Color(0xFF5A4D1E)
val BrutalistPeriDark = Color(0xFF2E3A5C)
val BrutalistSkyDark = Color(0xFF2A3F55)
val BrutalistBlueDark = Color(0xFF2E3E5C)
val BrutalistRoseDark = Color(0xFF6B2B2B)

val NeoBrutalistLightColorScheme = lightColorScheme(
    primary = BrutalistInk,
    onPrimary = BrutalistPaper,
    primaryContainer = BrutalistLemonLight,
    onPrimaryContainer = BrutalistInk,
    secondary = BrutalistInk,
    onSecondary = BrutalistPaper,
    secondaryContainer = BrutalistCreamLight,
    onSecondaryContainer = BrutalistInk,
    tertiary = BrutalistInk,
    onTertiary = BrutalistPaper,
    tertiaryContainer = BrutalistMintLight,
    onTertiaryContainer = BrutalistInk,
    background = BrutalistCanvasLight,
    onBackground = BrutalistInk,
    surface = BrutalistSurfaceLight,
    onSurface = BrutalistInk,
    surfaceVariant = BrutalistCreamLight,
    onSurfaceVariant = Color(0xFF4A453C),
    surfaceContainerLowest = BrutalistSurfaceLight,
    surfaceContainerLow = BrutalistCanvasLight,
    surfaceContainer = Color(0xFFF3EAD9),
    surfaceContainerHigh = Color(0xFFEBDFC8),
    surfaceContainerHighest = Color(0xFFE2D3B8),
    outline = BrutalistInk,
    outlineVariant = BrutalistInk.copy(alpha = 0.4f),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF601410),
    inverseSurface = BrutalistInk,
    inverseOnSurface = BrutalistPaper,
    inversePrimary = BrutalistLemonLight,
    scrim = Color(0xFF000000)
)

val NeoBrutalistDarkColorScheme = darkColorScheme(
    primary = BrutalistPaper,
    onPrimary = BrutalistInk,
    primaryContainer = BrutalistLemonDark,
    onPrimaryContainer = BrutalistLemonLight,
    secondary = BrutalistPaper,
    onSecondary = BrutalistInk,
    secondaryContainer = BrutalistCreamDark,
    onSecondaryContainer = BrutalistCreamLight,
    tertiary = BrutalistPaper,
    onTertiary = BrutalistInk,
    tertiaryContainer = BrutalistMintDark,
    onTertiaryContainer = BrutalistMintLight,
    background = BrutalistCanvasDark,
    onBackground = BrutalistPaper,
    surface = BrutalistSurfaceDark,
    onSurface = BrutalistPaper,
    surfaceVariant = BrutalistSurfaceContainerDark,
    onSurfaceVariant = Color(0xFFD8D0C2),
    surfaceContainerLowest = Color(0xFF0F0D0A),
    surfaceContainerLow = BrutalistSurfaceDark,
    surfaceContainer = BrutalistSurfaceContainerDark,
    surfaceContainerHigh = Color(0xFF2E2921),
    surfaceContainerHighest = Color(0xFF38322A),
    outline = BrutalistPaper,
    outlineVariant = BrutalistPaper.copy(alpha = 0.4f),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = BrutalistPaper,
    inverseOnSurface = BrutalistInk,
    inversePrimary = BrutalistLemonDark,
    scrim = Color(0xFF000000)
)

/**
 * Category → card fill. Same hue family in both themes: the light pastel
 * in the light theme, its darker inverted version in the dark theme.
 * Unknown categories fall back to the surface color.
 */
fun brutalistCategoryFill(category: String, darkTheme: Boolean): Color = when (category) {
    ConversionType.CATEGORY_CONVERSIONS -> if (darkTheme) BrutalistCreamDark else BrutalistCreamLight
    ConversionType.CATEGORY_PDF_TOOLS -> if (darkTheme) BrutalistPeachDark else BrutalistPeachLight
    ConversionType.CATEGORY_IMAGE_TOOLS -> if (darkTheme) BrutalistMintDark else BrutalistMintLight
    ConversionType.CATEGORY_AUDIO -> if (darkTheme) BrutalistLemonDark else BrutalistLemonLight
    ConversionType.CATEGORY_ARCHIVES -> if (darkTheme) BrutalistPeriDark else BrutalistPeriLight
    else -> if (darkTheme) BrutalistSurfaceDark else BrutalistSurfaceLight
}

// ---------------------------------------------------------------------------
// Which palette the theme actually renders. Pure decision, no Android APIs,
// so it is unit-tested directly (see ThemeStyleResolverTest).
// ---------------------------------------------------------------------------
enum class ResolvedThemeScheme {
    NEO_BRUTALIST_LIGHT,
    NEO_BRUTALIST_DARK,
    EMBER_LIGHT,
    EMBER_DARK,
    DYNAMIC_LIGHT,
    DYNAMIC_DARK
}

/**
 * Neo-Brutalist always wins (fixed palette, works on every Android
 * version). Under SYSTEM, wallpaper dynamic colors apply only when the
 * user opted in AND the device supports them (Android 12+); below that
 * the fixed Ember palette is the fallback — there is no wallpaper-color
 * API to follow on Android 8–11.
 */
fun resolveThemeScheme(
    style: AppThemeStyle,
    darkTheme: Boolean,
    dynamicColorEnabled: Boolean,
    supportsDynamicColor: Boolean
): ResolvedThemeScheme = when {
    style == AppThemeStyle.NEO_BRUTALIST -> {
        if (darkTheme) ResolvedThemeScheme.NEO_BRUTALIST_DARK
        else ResolvedThemeScheme.NEO_BRUTALIST_LIGHT
    }
    dynamicColorEnabled && supportsDynamicColor -> {
        if (darkTheme) ResolvedThemeScheme.DYNAMIC_DARK
        else ResolvedThemeScheme.DYNAMIC_LIGHT
    }
    darkTheme -> ResolvedThemeScheme.EMBER_DARK
    else -> ResolvedThemeScheme.EMBER_LIGHT
}
