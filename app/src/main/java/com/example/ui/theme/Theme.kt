package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val NiniLightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = WarmSurface,
    primaryContainer = ColorTokens.CoralContainer,
    onPrimaryContainer = InkPrimary,
    secondary = MintSecondary,
    onSecondary = WarmSurface,
    secondaryContainer = ColorTokens.MintContainer,
    onSecondaryContainer = InkPrimary,
    tertiary = StarGold,
    onTertiary = InkPrimary,
    background = WarmCreamBg,
    onBackground = InkPrimary,
    surface = WarmSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftPeachSurface,
    onSurfaceVariant = InkSecondary,
    outline = OutlineSoft
)

private object ColorTokens {
    val CoralContainer = androidx.compose.ui.graphics.Color(0xFFFFE5DC)
    val MintContainer = androidx.compose.ui.graphics.Color(0xFFD7F5F2)
}

val NiniShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun NiniSokhangoTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = NiniLightColorScheme,
            typography = Typography,
            shapes = NiniShapes,
            content = content
        )
    }
}
