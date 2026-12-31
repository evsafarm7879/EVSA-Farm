package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DarkMintPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkSageContainer,
    onPrimaryContainer = DarkOnSageContainer,
    secondary = DarkGoldSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkStrawContainer,
    onSecondaryContainer = DarkOnStrawContainer,
    tertiary = DarkLeafTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkMintContainer,
    onTertiaryContainer = DarkOnMintContainer,
    error = DarkRustError,
    onError = DarkOnRustError,
    errorContainer = DarkRustContainer,
    onErrorContainer = DarkOnRustContainer,
    background = DarkOliveBackground,
    onBackground = DarkInk,
    surface = DarkCardSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = DarkOliveBackground,
    surfaceContainerLow = DarkCardSurface,
    surfaceContainer = DarkCardSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkSurfaceVariant,
)

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = ForestOnPrimary,
    primaryContainer = SageContainer,
    onPrimaryContainer = ForestOnContainer,
    secondary = YolkSecondary,
    onSecondary = YolkOnSecondary,
    secondaryContainer = StrawContainer,
    onSecondaryContainer = YolkOnContainer,
    tertiary = LeafTertiary,
    onTertiary = LeafOnTertiary,
    tertiaryContainer = MintContainer,
    onTertiaryContainer = LeafOnContainer,
    error = AlertRust,
    onError = AlertOnRust,
    errorContainer = AlertRustContainer,
    onErrorContainer = AlertOnRustContainer,
    background = CreamBackground,
    onBackground = WarmInk,
    surface = CardSurface,
    onSurface = WarmInk,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = WarmOnSurfaceVariant,
    outline = SoftOutline,
    outlineVariant = SoftOutlineVariant,
    surfaceContainerLowest = CardSurface,
    surfaceContainerLow = CreamBackground,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = WarmSurfaceVariant,
    surfaceContainerHighest = WarmSurfaceVariant,
)

val EvsaFarmShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun EvsaFarmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Deliberately use our bespoke warm organic farm palette instead of dynamic colors
    // so EvsaFarm preserves a distinct, recognizable brand identity.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EvsaFarmTypography,
        shapes = EvsaFarmShapes,
        content = content,
    )
}
