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
    primary = MangoOrange,
    onPrimary = Color.White,
    primaryContainer = SoftOrangeContainer,
    onPrimaryContainer = OnSoftOrange,
    secondary = SkyBlue,
    onSecondary = Color.White,
    secondaryContainer = SkyBlueLight,
    onSecondaryContainer = OnSkyBlueContainer,
    tertiary = SunnyYellow,
    onTertiary = EspressoInk,
    tertiaryContainer = PastelYellow,
    onTertiaryContainer = EspressoInk,
    background = CreamBackground,
    onBackground = EspressoInk,
    surface = Color.White,
    onSurface = EspressoInk,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = WarmSlate,
    outline = SoftOutline,
    outlineVariant = CreamSurfaceVariant,
    error = BerryDanger,
    onError = Color.White,
    errorContainer = BerryDangerContainer,
    onErrorContainer = BerryDanger,
)

private val DarkColorScheme = darkColorScheme(
    primary = MangoOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5A2A00),
    onPrimaryContainer = Color(0xFFFFDCC2),
    secondary = Color(0xFF5CC3F6),
    onSecondary = Color(0xFF00344E),
    secondaryContainer = Color(0xFF004C70),
    onSecondaryContainer = Color(0xFFCDEEFF),
    tertiary = SunnyYellow,
    onTertiary = EspressoInk,
    tertiaryContainer = Color(0xFF4F3E00),
    onTertiaryContainer = PastelYellow,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant,
    error = Color(0xFFFF6B79),
    onError = Color(0xFF48000A),
    errorContainer = Color(0xFF6B101D),
    onErrorContainer = Color(0xFFFFD9DC),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
