package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorSurfaceVariantLight = androidx.compose.ui.graphics.Color(0xFFEEF2F7)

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
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CodeHopTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = CodeHopShapes,
        content = content
    )
}
