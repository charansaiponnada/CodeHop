package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorSurfaceVariantLight = androidx.compose.ui.graphics.Color(0xFFE8E6DF)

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
    surfaceVariant = ColorSurfaceVariantLight,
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

val CodeHopShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

private val FocusLightColorScheme = LightColorScheme.copy(
    primary = FocusTeal,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFD9F4F7),
    onPrimaryContainer = FocusTealShadow,
    secondary = CobaltPrimary,
    background = androidx.compose.ui.graphics.Color(0xFFF6F8FA),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFE9EEF2)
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
