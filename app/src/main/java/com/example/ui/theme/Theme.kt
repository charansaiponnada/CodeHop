package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDark,
    secondary = CobaltPrimary,
    onSecondary = PureWhite,
    secondaryContainer = CobaltSoft,
    onSecondaryContainer = InkPrimary,
    tertiary = VioletPrimary,
    onTertiary = PureWhite,
    tertiaryContainer = VioletSoft,
    onTertiaryContainer = InkPrimary,
    background = SnowCanvas,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkSecondary,
    outline = SoftBorder,
    outlineVariant = BorderShadow,
    error = CoralError,
    onError = PureWhite,
    errorContainer = CoralSoft,
    onErrorContainer = CoralShadow,
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldSoft,
    secondary = CobaltPrimary,
    onSecondary = PureWhite,
    secondaryContainer = CobaltShadow,
    onSecondaryContainer = CobaltSoft,
    tertiary = VioletPrimary,
    onTertiary = PureWhite,
    tertiaryContainer = VioletShadow,
    onTertiaryContainer = VioletSoft,
    background = MidnightCanvas,
    onBackground = CloudText,
    surface = MidnightSurface,
    onSurface = CloudText,
    surfaceVariant = FocusSurface,
    onSurfaceVariant = CloudMuted,
    outline = MidnightBorder,
    outlineVariant = FocusBorder,
    error = CoralError,
    onError = PureWhite,
    errorContainer = CoralShadow,
    onErrorContainer = CoralSoft,
)

// Machined industrial hardware corner radii (crisp 6-14dp instead of bubbly 20-28dp)
val CodeHopShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

private val FocusLightColorScheme = LightColorScheme.copy(
    primary = FocusTeal,
    primaryContainer = FocusTealSoft,
    onPrimaryContainer = FocusTealShadow,
    secondary = CobaltPrimary,
    background = FocusLightCanvas,
    surfaceVariant = FocusLightSurfaceVariant
)

private val FocusDarkColorScheme = DarkColorScheme.copy(
    primary = FocusTeal,
    primaryContainer = FocusTealShadow,
    onPrimaryContainer = PureWhite,
    secondary = FocusTeal,
    background = FocusCanvas,
    surface = FocusSurface,
    outline = FocusBorder
)

@Composable
fun CodeHopTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    focusTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        focusTheme && darkTheme -> FocusDarkColorScheme
        focusTheme -> FocusLightColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = CodeHopShapes,
        content = content
    )
}
