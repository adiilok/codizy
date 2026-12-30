package com.codeair.mhe.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object CalmColors {
    val Background = Color(0xFFFAF9F6)   // warm off-white
    val Surface = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFF0ECE3) // chips, icon tiles, search field
    val Ink = Color(0xFF161513)
    val Muted = Color(0xFF6E6A63)        // secondary text only (5.11:1 on Background)
    val Hairline = Color(0xFFE8E4DC)
    val Accent = Color(0xFFE85D26)       // the ONE accent: dot, icons, running, prompt
    val AccentText = Color(0xFFC2410C)   // filled primary buttons + orange text (AA)
    val AccentSoft = Color(0xFFFDEEE7)
    val Done = Color(0xFF1E7A4F)         // completed/ready status only
    val DoneSoft = Color(0xFFE5F2EA)
    val Warning = Color(0xFFB45309)      // dirty/update status only
    val WarningSoft = Color(0xFFFEF3C7)
    val Danger = Color(0xFFB3261E)       // deny/destructive only
    val DangerSoft = Color(0xFFFBEAEA)
    val DiffAddBg = Color(0xFFEAF4EE)
    val DiffAddText = Color(0xFF14532D)
    val DiffDelBg = Color(0xFFFBEAEA)
    val DiffDelText = Color(0xFF7F1D1D)
    val TerminalBg = Color(0xFF141311)   // the ONLY dark surface
    val TerminalText = Color(0xFFE8E4DC)
    val TerminalDim = Color(0xFF8A857B)
    val TerminalGreen = Color(0xFF7BC98F)
    val TerminalError = Color(0xFFFFABA3)
}

object CalmSpacing {
    val ScreenPadding = 20.dp
    val SectionGap = 24.dp
    val RowPaddingVertical = 12.dp
    val CardPadding = 16.dp
}

// All roles explicit — nothing falls back to Material defaults.
private val CalmColorScheme = lightColorScheme(
    primary = CalmColors.AccentText,
    onPrimary = Color.White,
    primaryContainer = CalmColors.AccentSoft,
    onPrimaryContainer = CalmColors.Ink,
    inversePrimary = CalmColors.Accent,
    secondary = CalmColors.Ink,
    onSecondary = CalmColors.Background,
    secondaryContainer = CalmColors.SurfaceVariant,
    onSecondaryContainer = CalmColors.Ink,
    tertiary = CalmColors.Muted,
    onTertiary = Color.White,
    tertiaryContainer = CalmColors.SurfaceVariant,
    onTertiaryContainer = CalmColors.Ink,
    background = CalmColors.Background,
    onBackground = CalmColors.Ink,
    surface = CalmColors.Surface,
    onSurface = CalmColors.Ink,
    surfaceVariant = CalmColors.SurfaceVariant,
    onSurfaceVariant = CalmColors.Muted,
    surfaceTint = CalmColors.Surface,
    inverseSurface = CalmColors.TerminalBg,
    inverseOnSurface = CalmColors.TerminalText,
    error = CalmColors.Danger,
    onError = Color.White,
    errorContainer = CalmColors.DangerSoft,
    onErrorContainer = CalmColors.Danger,
    outline = CalmColors.Hairline,
    outlineVariant = CalmColors.Hairline,
    scrim = CalmColors.Ink,
    surfaceBright = CalmColors.Surface, surfaceDim = CalmColors.Hairline,
    surfaceContainerLowest = CalmColors.Surface, surfaceContainerLow = CalmColors.Background,
    surfaceContainer = CalmColors.Surface, surfaceContainerHigh = CalmColors.SurfaceVariant,
    surfaceContainerHighest = CalmColors.SurfaceVariant,
)

// Five sizes only, per the master prompt: 27 / 17 / 15 / 13 / 11.
// Monospace is reserved for paths, commands, code and diffs — apply
// FontFamily.Monospace at those call sites, never as the app-wide font.
private fun textStyle(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
    )

private val CalmTypography = Typography(
    displayLarge = textStyle(27, 32, FontWeight.Bold),
    displayMedium = textStyle(27, 32, FontWeight.Bold),
    displaySmall = textStyle(27, 32, FontWeight.Bold),   // screen title
    headlineLarge = textStyle(17, 22, FontWeight.SemiBold),
    headlineMedium = textStyle(17, 22, FontWeight.SemiBold),
    headlineSmall = textStyle(17, 22, FontWeight.SemiBold),
    titleLarge = textStyle(17, 22, FontWeight.SemiBold),
    titleMedium = textStyle(17, 22, FontWeight.SemiBold), // card title
    titleSmall = textStyle(15, 20, FontWeight.SemiBold),
    bodyLarge = textStyle(15, 22),                        // body
    bodyMedium = textStyle(13, 19),                       // secondary
    bodySmall = textStyle(13, 19),
    labelLarge = textStyle(15, 20, FontWeight.Bold),      // button labels
    labelMedium = textStyle(13, 17, FontWeight.SemiBold),
    labelSmall = TextStyle(                               // section label
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.2.sp, // uppercase at call site
    ),
)

private val CalmShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),   // buttons, tool rows
    medium = RoundedCornerShape(16.dp),  // cards, diff, preview
    large = RoundedCornerShape(20.dp),   // composer, sheets
    extraLarge = RoundedCornerShape(20.dp),
)

val PocketOrange = CalmColors.AccentText
val PocketBlue = CalmColors.Muted
val PocketGreen = CalmColors.Done
val PocketBackground = CalmColors.Background
val PocketSurface = CalmColors.Surface
val PocketSurfaceVariant = CalmColors.SurfaceVariant
val PocketOutline = CalmColors.Hairline
val AstryxRadiusInner = 8.dp
val AstryxRadiusElement = 12.dp
val AstryxRadiusContainer = 16.dp
val AstryxRadiusPage = 20.dp

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFA47E), onPrimary = CalmColors.Ink,
    primaryContainer = Color(0xFF502918), onPrimaryContainer = CalmColors.AccentSoft,
    secondary = CalmColors.Background, onSecondary = CalmColors.Ink,
    secondaryContainer = Color(0xFF38352F), onSecondaryContainer = CalmColors.Background,
    tertiary = CalmColors.TerminalGreen, onTertiary = CalmColors.Ink,
    tertiaryContainer = CalmColors.DiffAddText, onTertiaryContainer = CalmColors.DoneSoft,
    background = CalmColors.TerminalBg, onBackground = CalmColors.Background,
    surface = Color(0xFF201F1C), onSurface = CalmColors.Background,
    surfaceVariant = Color(0xFF34322D), onSurfaceVariant = Color(0xFFC5BFB5),
    surfaceContainerLowest = CalmColors.TerminalBg, surfaceContainerLow = Color(0xFF1B1A18),
    surfaceContainer = Color(0xFF242320), surfaceContainerHigh = Color(0xFF2C2A26),
    surfaceContainerHighest = Color(0xFF38352F), surfaceTint = Color.Transparent,
    surfaceBright = Color(0xFF38352F), surfaceDim = CalmColors.TerminalBg,
    inversePrimary = CalmColors.AccentText, inverseSurface = CalmColors.Background,
    inverseOnSurface = CalmColors.Ink, scrim = Color.Black,
    outline = Color(0xFF625E55), outlineVariant = Color(0xFF403D37),
    error = Color(0xFFFFABA3), onError = CalmColors.Ink,
    errorContainer = CalmColors.DiffDelText, onErrorContainer = CalmColors.DangerSoft,
)

enum class AppThemeMode { SYSTEM, DARK, LIGHT }

@Composable
fun PocketTheme(themeMode: AppThemeMode = AppThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    // Sync the system status/navigation bar icons with the ACTUAL app theme.
    // The XML theme is Theme.Material.Light, so without this the system draws
    // dark icons even when the app renders dark (invisible on dark background).
    // Light icons in dark theme, dark icons in light theme.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = if (isDark) DarkColors else CalmColorScheme,
        typography = CalmTypography,
        shapes = CalmShapes,
        content = content,
    )
}
