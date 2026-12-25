package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val BenjiDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = MidnightVoid,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = MetallicIceWhite,
    secondary = NeonMagenta,
    onSecondary = MidnightVoid,
    secondaryContainer = MidnightSurfaceBright,
    onSecondaryContainer = IvoryPrimary,
    tertiary = SunsetOrange,
    onTertiary = MidnightVoid,
    background = MidnightVoid,
    onBackground = IvoryPrimary,
    surface = MidnightCanvas,
    onSurface = IvoryPrimary,
    surfaceVariant = MidnightSurface,
    onSurfaceVariant = WarmSandSecondary,
    surfaceContainerLowest = MidnightVoid,
    surfaceContainerLow = MidnightCanvas,
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = MidnightSurfaceElevated,
    surfaceContainerHighest = MidnightSurfaceBright,
    outline = GoldBorderSubtle,
    outlineVariant = GlassStrokeLight,
    error = OnAirCrimson,
    onError = IvoryPrimary,
)

private val BenjiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun BenjiRadioTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = BenjiDarkColorScheme,
        typography = Typography,
        shapes = BenjiShapes,
        content = content,
    )
}
