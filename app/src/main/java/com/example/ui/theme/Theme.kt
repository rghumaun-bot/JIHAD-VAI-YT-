package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JihadVaiColorScheme = darkColorScheme(
    primary = HotRed,
    onPrimary = PureWhite,
    primaryContainer = HotRedSoft,
    onPrimaryContainer = PureWhite,
    secondary = ElectricBlue,
    onSecondary = PureWhite,
    secondaryContainer = ElectricBlueSoft,
    onSecondaryContainer = PureWhite,
    tertiary = PrizeGold,
    onTertiary = NightBgBottom,
    tertiaryContainer = PrizeGoldSoft,
    onTertiaryContainer = PrizeGold,
    background = NightBgTop,
    onBackground = PureWhite,
    surface = CardSurface,
    onSurface = PureWhite,
    surfaceVariant = CardSurfaceElevated,
    onSurfaceVariant = MutedText,
    outline = ElectricBlueBorder,
    outlineVariant = DividerLine,
    error = HotRed,
    onError = PureWhite
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun JihadVaiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JihadVaiColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
