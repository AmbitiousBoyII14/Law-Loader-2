package com.lawloader.app.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * Design tokens lifted verbatim from the approved web preview
 * (webpages/law-loader-ui). The APK must not drift from that source of truth.
 */
object LawColors {
    val Accent = Color(0xFF5B4BE0)
    val AccentDeep = Color(0xFF3B2FB0)
    val AccentSoft = Color(0xFFEEECFD)

    val Bg = Color(0xFFF4F4FA)
    val Surface = Color(0xFFFFFFFF)
    val Ink = Color(0xFF14142B)
    val Muted = Color(0xFF71718C)
    val Line = Color(0xFFE7E7F2)

    val Ok = Color(0xFF0E9F8E)
    val OkSoft = Color(0xFFE2F6F3)
    val Warn = Color(0xFFC77A12)
    val WarnSoft = Color(0xFFFDF1DF)
    val Bad = Color(0xFFD93B45)
    val BadSoft = Color(0xFFFCE8E9)

    // Dark palette — same hues, inverted surfaces.
    val DarkBg = Color(0xFF0E0E18)
    val DarkSurface = Color(0xFF17172A)
    val DarkSurfaceAlt = Color(0xFF1F1F35)
    val DarkInk = Color(0xFFF2F2FA)
    val DarkMuted = Color(0xFF9A9AB4)
    val DarkLine = Color(0xFF2A2A44)
    val DarkAccentSoft = Color(0xFF26224A)
}

private val LightScheme = lightColorScheme(
    primary = LawColors.Accent,
    onPrimary = Color.White,
    primaryContainer = LawColors.AccentSoft,
    onPrimaryContainer = LawColors.AccentDeep,
    secondary = LawColors.AccentDeep,
    onSecondary = Color.White,
    background = LawColors.Bg,
    onBackground = LawColors.Ink,
    surface = LawColors.Surface,
    onSurface = LawColors.Ink,
    surfaceVariant = LawColors.AccentSoft,
    onSurfaceVariant = LawColors.Muted,
    outline = LawColors.Line,
    outlineVariant = LawColors.Line,
    error = LawColors.Bad,
    onError = Color.White,
    errorContainer = LawColors.BadSoft,
    onErrorContainer = LawColors.Bad
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF8E82F5),
    onPrimary = Color(0xFF14102E),
    primaryContainer = LawColors.DarkAccentSoft,
    onPrimaryContainer = Color(0xFFD9D4FF),
    secondary = Color(0xFFB0A6FF),
    onSecondary = Color(0xFF14102E),
    background = LawColors.DarkBg,
    onBackground = LawColors.DarkInk,
    surface = LawColors.DarkSurface,
    onSurface = LawColors.DarkInk,
    surfaceVariant = LawColors.DarkSurfaceAlt,
    onSurfaceVariant = LawColors.DarkMuted,
    outline = LawColors.DarkLine,
    outlineVariant = LawColors.DarkLine,
    error = Color(0xFFFF8A93),
    onError = Color(0xFF3A0A0E),
    errorContainer = Color(0xFF3A1418),
    onErrorContainer = Color(0xFFFFC9CD)
)

private val LawTypography = Typography(
    displaySmall = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp)
)

@Composable
fun LawLoaderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) DarkScheme else LightScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = scheme.background.toArgb()
            window.navigationBarColor = scheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(colorScheme = scheme, typography = LawTypography, content = content)
}
