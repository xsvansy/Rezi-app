package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ReziLightColorScheme = lightColorScheme(
    primary = ForestSage,
    onPrimary = LinenIvory,
    primaryContainer = SageMintContainer,
    onPrimaryContainer = ForestSageDark,
    secondary = TerracottaClay,
    onSecondary = WarmCardWhite,
    secondaryContainer = TerracottaSoft,
    onSecondaryContainer = TerracottaInk,
    tertiary = WarmCognac,
    onTertiary = WarmCardWhite,
    tertiaryContainer = CognacSoft,
    onTertiaryContainer = EspressoInk,
    background = LinenIvory,
    onBackground = EspressoInk,
    surface = WarmCardWhite,
    onSurface = EspressoInk,
    surfaceVariant = WarmSand,
    onSurfaceVariant = MutedOlive,
    surfaceContainerLowest = WarmCardWhite,
    surfaceContainerLow = LinenIvory,
    surfaceContainer = WarmSand,
    surfaceContainerHigh = SandSubtle,
    outline = SandOutline,
    outlineVariant = SandSubtle
)

private val ReziDarkColorScheme = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = ForestSageDark,
    primaryContainer = DarkSageContainer,
    onPrimaryContainer = SageMintContainer,
    secondary = DarkTerracotta,
    onSecondary = TerracottaInk,
    secondaryContainer = DarkTerracottaContainer,
    onSecondaryContainer = TerracottaSoft,
    tertiary = CognacSoft,
    onTertiary = EspressoInk,
    background = DarkLinen,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSandSurface,
    onSurfaceVariant = DarkTextMuted,
    surfaceContainerLowest = DarkLinen,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSandSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private val ReziShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ReziTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ReziDarkColorScheme else ReziLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ReziTypography,
        shapes = ReziShapes,
        content = content
    )
}
