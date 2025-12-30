package com.example.dealo.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color


private val LightColorScheme = lightColorScheme(
    primary = NeonYellow,
    onPrimary = TextBlack,
    secondary = NeonCyan,
    onSecondary = TextBlack,
    background = Color.Transparent,
    onBackground = TextBlack,
    surface = SurfacePurple,
    onSurface = TextBlack,
    tertiary = NeonPink,
    onTertiary = TextBlack
)


private val DarkColorScheme = darkColorScheme(
    primary = NeonYellow,
    onPrimary = TextBlack,
    secondary = NeonCyan,
    onSecondary = TextBlack,
    background = Color.Transparent,
    onBackground = TextWhite,
    surface = SurfaceDark,
    onSurface = TextWhite,
    tertiary = NeonPink,
    onTertiary = TextBlack
)

val LightGradient = Brush.verticalGradient(
    colors = listOf(
        BlueGradientStart,
        BlueGradientEnd
    )
)

val DarkGradient = Brush.verticalGradient(
    colors = listOf(
        SurfaceDark,
        BlueGradientEnd
    )
)

val TestGradient = Brush.horizontalGradient(
    colors = listOf(
        Color.Red,
        Color.Blue
    )
)

@Composable
fun DealoTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val gradient = if (darkTheme) DarkGradient else LightGradient

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = Shapes
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
        ) {
            content()
        }
    }
}
