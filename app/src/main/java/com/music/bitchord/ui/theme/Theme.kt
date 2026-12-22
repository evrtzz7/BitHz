package com.music.bitchord.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.music.bitchord.R
import com.music.bitchord.data.settings.AppFont

// Apple Music's signature red. No longer the primary accent, but kept for the
// spots (Replay's rank badge) that want that specific red regardless of theme.
// BitHz Obsidian Violet — identidade visual própria (OLED obsidian + violeta elétrico).
val BitHzObsidian = Color(0xFF06060A)
val BitHzSurface = Color(0xFF111119)
val BitHzSurfaceElevated = Color(0xFF191924)
val BitHzHairline = Color.White.copy(alpha = 0.07f)
val BitHzHairlineSubtle = Color.White.copy(alpha = 0.06f)
val BitHzHairlineStrong = Color.White.copy(alpha = 0.08f)

val BitHzViolet = Color(0xFF9D6BFF)       // Acento primário exclusivo BitHz
val BitHzVioletLight = Color(0xFFC0A2FF)  // Acento secundário
val BitHzVioletGlow = Color(0xFF7A42FF)   // Glow sutil / tertiary

val BitHzTextPrimary = Color(0xFFF5F5FA)
val BitHzTextSecondary = Color(0xFF9B9BB0)

// Alias temporário de compatibilidade (ReplayScreen / ReplayStories importam AccentRed).
@Deprecated("Use BitHzViolet", ReplaceWith("BitHzViolet"))
val AccentRed = BitHzViolet

private val DarkColors = darkColorScheme(
    primary = BitHzViolet,
    onPrimary = BitHzObsidian,
    primaryContainer = BitHzVioletGlow.copy(alpha = 0.22f),
    onPrimaryContainer = BitHzVioletLight,
    secondary = BitHzVioletLight,
    onSecondary = BitHzObsidian,
    tertiary = BitHzVioletGlow,
    onTertiary = BitHzTextPrimary,
    background = BitHzObsidian,
    onBackground = BitHzTextPrimary,
    surface = BitHzSurface,
    onSurface = BitHzTextPrimary,
    surfaceVariant = BitHzSurfaceElevated,
    onSurfaceVariant = BitHzTextSecondary,
    surfaceContainerLowest = BitHzObsidian,
    surfaceContainerLow = Color(0xFF0C0C12),
    surfaceContainer = BitHzSurface,
    surfaceContainerHigh = Color(0xFF1C1C26),
    surfaceContainerHighest = Color(0xFF242432),
    outline = BitHzHairline,
    outlineVariant = BitHzHairlineSubtle,
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF6B3FD6),
    onPrimary = Color.White,
    secondary = BitHzViolet,
    onSecondary = BitHzObsidian,
    tertiary = BitHzVioletGlow,
    onTertiary = Color.White,
    background = Color(0xFFF7F7FC),
    onBackground = Color(0xFF0E0E14),
    surface = Color.White,
    onSurface = Color(0xFF0E0E14),
    surfaceVariant = Color(0xFFEEEEF6),
    onSurfaceVariant = Color(0xFF5A5A6E),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF3F3F9),
    surfaceContainer = Color(0xFFEEEEF6),
    surfaceContainerHigh = Color(0xFFE7E7F2),
    surfaceContainerHighest = Color(0xFFDFDFEC),
    outline = Color(0xFF0E0E14).copy(alpha = 0.12f),
    outlineVariant = Color(0xFF0E0E14).copy(alpha = 0.08f),
)

val SFProDisplay = FontFamily(
    Font(R.font.sf_pro_display_regular, FontWeight.W400),
    Font(R.font.sf_pro_display_regular, FontWeight.W500),
    Font(R.font.sf_pro_display_medium, FontWeight.W600),
    Font(R.font.sf_pro_display_semibold, FontWeight.W700),
    Font(R.font.sf_pro_display_bold, FontWeight.W800),
)

private val BitChordTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.25).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = 0.05.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp, letterSpacing = 0.2.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp, letterSpacing = 0.3.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp, letterSpacing = 0.25.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp, letterSpacing = 0.3.sp),
).withFamily(SFProDisplay)

/**
 * SF Pro Display as the app first shipped it, before [SFProDisplay] moved every
 * weight a cut lighter: each weight draws its own cut, Heavy included. Kept for
 * [AppFont.LEGACY].
 */
val SFProDisplayLegacy = FontFamily(
    Font(R.font.sf_pro_display_regular, FontWeight.W400),
    Font(R.font.sf_pro_display_medium, FontWeight.W500),
    Font(R.font.sf_pro_display_semibold, FontWeight.W600),
    Font(R.font.sf_pro_display_bold, FontWeight.W700),
    Font(R.font.sf_pro_display_heavy, FontWeight.W800),
)

// Heavy, tight typography — the original scale [AppFont.LEGACY] restores.
private val LegacyTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.7).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = (-0.2).sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp),
).withFamily(SFProDisplayLegacy)

/**
 * Vazirmatn for Persian UI, where SF Pro Display lacks Arabic-script glyphs.
 * Letter spacing stays at 0 so cursive Persian letters stay joined cleanly.
 */
val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.W400),
    Font(R.font.vazirmatn_medium, FontWeight.W500),
    Font(R.font.vazirmatn_semibold, FontWeight.W600),
    Font(R.font.vazirmatn_bold, FontWeight.W700),
    Font(R.font.vazirmatn_extrabold, FontWeight.W800),
)

private val VazirmatnTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp),
).withFamily(Vazirmatn)

/** Applies [family] to every style in the scale, so nothing is left on Roboto. */
private fun Typography.withFamily(family: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
)

@Composable
fun BitChordTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    font: AppFont = AppFont.DEFAULT,
    content: @Composable () -> Unit,
) {
    val isPersian = LocalConfiguration.current.locales.get(0)?.language == "fa"
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = when {
            isPersian -> VazirmatnTypography
            font == AppFont.LEGACY -> LegacyTypography
            else -> BitChordTypography
        },
        content = content,
    )
}

/**
 * Draws the status and navigation bar glyphs dark or light.
 *
 * `enableEdgeToEdge()` decides this from the *system* dark-mode setting, which
 * is the wrong input the moment the in-app theme disagrees with it: Light theme
 * on a phone in dark mode left white icons on a white bar, invisible. The bars
 * have to follow the content the app is actually painting. The player supplies
 * its own stable light-icon value and paints contrast behind it; every other
 * surface follows the theme. Hence a parameter rather than reading it here.
 */
@Composable
fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = findWindow(view) ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = dark
            isAppearanceLightNavigationBars = dark
        }
    }
}

