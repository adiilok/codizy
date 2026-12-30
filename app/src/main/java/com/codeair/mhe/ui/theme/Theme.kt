package com.codeair.mhe.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val PocketOrange = Color(0xFFB7ACFF)
val PocketBlue = Color(0xFF8EA8FF)
// Status green ONLY: live / online / success / done / ready dots and
// badges. Never a button, selection, or decoration accent — the single
// app accent is PocketOrange (#B7ACFF, HTML spec).
val PocketGreen = Color(0xFF7ED957)

// Astryx Neutral surfaces (Meta Astryx design system, theme-neutral):
// dark body #1b1b1b, surface #191B28, variant #26283B, outline white 10%.
val PocketBackground = Color(0xFF0D0E16)
val PocketSurface = Color(0xFF191B28)
val PocketSurfaceVariant = Color(0xFF26283B)
val PocketOutline = Color.White.copy(alpha = 0.10f)

// Astryx Neutral tokens, translated from @astryxdesign/theme-neutral.
// Astryx is React 19 + StyleX: a design-language reference only, never a
// code dependency. Type: Figtree (system sans on Android), base 14,
// ratio 1.2, mobile floor 16. 4px spacing grid. Motion fast 125ms,
// medium 300ms. Radii: inner 6, element 10, container 12, page 28.
val AstryxRadiusInner = 6.dp
val AstryxRadiusElement = 10.dp
val AstryxRadiusContainer = 12.dp
val AstryxRadiusPage = 28.dp

private val DarkColors = darkColorScheme(
    primary = PocketOrange,
    onPrimary = Color(0xFF1C1343),
    primaryContainer = Color(0xFF332E59),
    onPrimaryContainer = Color(0xFFEAE6FF),
    secondary = PocketBlue,
    onSecondary = Color(0xFF001F58),
    tertiary = PocketOrange,
    onTertiary = Color(0xFF00391E),
    error = Color(0xFFFF705D),
    onError = Color(0xFF111111),
    background = PocketBackground,
    onBackground = Color(0xFFFFFFFF),
    surface = PocketSurface,
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = PocketSurfaceVariant,
    onSurfaceVariant = Color(0xFFA7AAC1),
    outline = PocketOutline,
    outlineVariant = Color(0xFF2C2F42),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF5F46C9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEBE6FF),
    onPrimaryContainer = Color(0xFF292056),
    secondary = Color(0xFF3366CC),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF5F46C9),
    onTertiary = Color(0xFFFFFFFF),
    error = Color(0xFFC9303A),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFF6F6FC),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFF6F6FC),
    onSurfaceVariant = Color(0xFF52546A),
    outline = Color.Black.copy(alpha = 0.08f),
    outlineVariant = Color(0xFFE2E2EE),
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
        colorScheme = if (isDark) DarkColors else LightColors,
        content = content,
    )
}
