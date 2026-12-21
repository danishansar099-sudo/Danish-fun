package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = CoralContainer,
    onPrimaryContainer = OnCoralContainer,
    secondary = TurquoiseSecondary,
    onSecondary = Color.White,
    secondaryContainer = TurquoiseContainer,
    onSecondaryContainer = OnTurquoiseContainer,
    tertiary = MarigoldTertiary,
    onTertiary = InkNavy,
    tertiaryContainer = MarigoldContainer,
    onTertiaryContainer = OnMarigoldContainer,
    background = CreamBackground,
    onBackground = InkNavy,
    surface = CreamSurface,
    onSurface = InkNavy,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = WarmOutline,
    outlineVariant = WarmOutline,
    error = DangerCrimson,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = NightCoralContainer,
    onPrimaryContainer = Color(0xFFFFD8CF),
    secondary = TurquoiseSecondary,
    onSecondary = Color(0xFF002421),
    secondaryContainer = NightTurquoiseContainer,
    onSecondaryContainer = Color(0xFFB5F4EE),
    tertiary = MarigoldTertiary,
    onTertiary = InkNavy,
    tertiaryContainer = NightMarigoldContainer,
    onTertiaryContainer = Color(0xFFFFE599),
    background = NightBackground,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightTextMuted,
    outline = NightOutline,
    outlineVariant = NightOutline,
    error = Color(0xFFFF6E84),
    onError = Color(0xFF3E0010),
)

val DanishFunShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun DanishFunTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DanishFunTypography,
        shapes = DanishFunShapes,
        content = content,
    )
}
