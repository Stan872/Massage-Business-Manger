package com.example.myapplication.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Teal600,
    secondary = IncomeTeal400,
    tertiary = Amber600,
    background = DarkBg,
    surface = DarkSurface,
    surfaceVariant = Color(0xFF2E2E2E),
    primaryContainer = Color(0xFF12463A),
    secondaryContainer = Color(0xFF18473A),
    error = ExpenseRed400,
    errorContainer = Color(0xFF5A2424),
    onPrimary = Teal50,
    onSecondary = Teal50,
    onTertiary = DarkText,
    onBackground = DarkText,
    onSurface = DarkText,
    onSurfaceVariant = DarkMuted,
    onPrimaryContainer = Teal50,
    onSecondaryContainer = Teal50,
    onErrorContainer = Color(0xFFFFE7E7),
    outline = Color(0x667A786F),
)

private val LightColorScheme = lightColorScheme(
    primary = Teal600,
    secondary = IncomeTeal400,
    tertiary = Amber600,
    background = OffWhite,
    surface = SurfaceWhite,
    surfaceVariant = OffWhite,
    primaryContainer = Teal50,
    secondaryContainer = Color(0xFFE5EBF0),
    errorContainer = ExpenseContainer,
    error = ExpenseRed400,
    onPrimary = Teal50,
    onSecondary = Teal50,
    onTertiary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextMuted,
    onPrimaryContainer = Teal600,
    onSecondaryContainer = TextPrimary,
    onErrorContainer = ExpenseRed400,
    outline = BorderBase,

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(12.dp),
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
