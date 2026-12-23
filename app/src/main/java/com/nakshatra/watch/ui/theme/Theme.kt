package com.nakshatra.watch.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CleanYellowLightColorScheme = lightColorScheme(
    primary = YellowPrimary,
    onPrimary = InkPrimary,
    primaryContainer = YellowSoft,
    onPrimaryContainer = YellowText,
    secondary = InkPrimary,
    onSecondary = PureWhite,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = InkPrimary,
    tertiary = YellowBright,
    onTertiary = InkPrimary,
    background = PureWhite,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = HairlineBorder,
    outlineVariant = HairlineDivider
)

@Composable
fun NakshatraTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = CleanYellowLightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = PureWhite.toArgb()
                window.navigationBarColor = PureWhite.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = true
                controller.isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
