package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldPrimary,
    onSecondary = EmeraldDeep,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = GoldDeep,
    tertiary = EmeraldBright,
    onTertiary = Color.White,
    background = WarmCream,
    onBackground = TextPrimary,
    surface = WarmWhite,
    onSurface = TextPrimary,
    surfaceVariant = SoftSurface,
    onSurfaceVariant = TextSecondary,
    outline = EmeraldBorder,
    outlineVariant = SurfaceVariantLight,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorRed,
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldPrimary,
    onPrimaryContainer = GoldSoft,
    secondary = EmeraldBright,
    onSecondary = Color.White,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = GoldBright,
    tertiary = GoldPrimary,
    onTertiary = EmeraldDeep,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0xFF31543E),
    outlineVariant = Color(0xFF233D2D),
    error = Color(0xFFF97066),
    onError = Color(0xFF47120E),
    errorContainer = Color(0xFF55160C),
    onErrorContainer = Color(0xFFFECDCA),
)

val HDTaniShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HDTaniTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = HDTaniShapes,
        content = content
    )
}
