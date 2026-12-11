package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SignalShieldDarkColorScheme = darkColorScheme(
    primary = SocCyan,
    onPrimary = SocDeepNavy,
    primaryContainer = SocBlueDeep,
    onPrimaryContainer = SocTextPrimary,
    secondary = SocBlue,
    onSecondary = SocDeepNavy,
    secondaryContainer = SocNavyElevated,
    onSecondaryContainer = SocTextPrimary,
    tertiary = SocGreen,
    onTertiary = SocDeepNavy,
    tertiaryContainer = SocGreenSurface,
    onTertiaryContainer = SocGreen,
    background = SocDeepNavy,
    onBackground = SocTextPrimary,
    surface = SocNavyBase,
    onSurface = SocTextPrimary,
    surfaceVariant = SocNavyCard,
    onSurfaceVariant = SocTextSecondary,
    surfaceContainerLowest = SocObsidianBlack,
    surfaceContainerLow = SocNavyBase,
    surfaceContainer = SocNavyElevated,
    surfaceContainerHigh = SocNavyCard,
    surfaceContainerHighest = SocNavyCardHover,
    outline = SocBorderSubtle,
    outlineVariant = SocBorderBright,
    error = SocRed,
    onError = SocTextPrimary,
    errorContainer = SocRedSurface,
    onErrorContainer = SocRed
)

val SignalShieldShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun SignalShieldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SignalShieldDarkColorScheme,
        typography = SignalShieldTypography,
        shapes = SignalShieldShapes,
        content = content
    )
}
