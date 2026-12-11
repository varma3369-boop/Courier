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
    primary = RoyalBlue,
    onPrimary = PureWhite,
    primaryContainer = SkyBlueTint,
    onPrimaryContainer = DeepNavy,
    secondary = SafetyOrange,
    onSecondary = PureWhite,
    secondaryContainer = WarmOrangeTint,
    onSecondaryContainer = DeepOrange,
    tertiary = VibrantBlue,
    onTertiary = PureWhite,
    background = CoolCanvas,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = SoftSlateSurface,
    onSurfaceVariant = SlateMuted,
    outline = SlateBorder,
    outlineVariant = OrangeBorder,
    error = RoseDanger,
    onError = PureWhite,
    errorContainer = RoseContainer,
    onErrorContainer = RoseDanger
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryBlue,
    onPrimary = DeepNavy,
    primaryContainer = RoyalBlue,
    onPrimaryContainer = SkyBlueTint,
    secondary = DarkAccentOrange,
    onSecondary = InkDark,
    secondaryContainer = DeepOrange,
    onSecondaryContainer = WarmOrangeTint,
    tertiary = VibrantBlue,
    onTertiary = PureWhite,
    background = DarkCanvas,
    onBackground = PureWhite,
    surface = DarkSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = SlateSubtle,
    outline = SlateMuted,
    error = RoseDanger,
    onError = PureWhite,
    errorContainer = RoseContainer,
    onErrorContainer = RoseDanger
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ApnaMoversTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
