package dev.materii.gloom.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

@Composable
fun GloomTheme(
    darkTheme: Boolean,
    dynamicColor: Boolean,
    pitchBlack: Boolean,
    content: @Composable () -> Unit
) {
    val (colors, gloomColors) = getColorSchemes(darkTheme, dynamicColor, pitchBlack)

    CompositionLocalProvider(
        LocalGloomColorScheme provides gloomColors
    ) {
        MaterialTheme(
            colorScheme = if (pitchBlack && darkTheme) colors.toPitchBlack() else colors,
            typography = Typography(),
            shapes = Shapes(),
            content = content
        )
    }
}

/**
 * Retrieves the color schemes to be used based on user settings
 *
 * @param darkTheme Whether to use the dark theme variant
 * @param dynamicColor (Android 12+ only) Whether to use a dynamic color scheme
 * @param pitchBlack Whether to use a black variant of the dark theme
 */
@Composable
expect fun getColorSchemes(
    darkTheme: Boolean,
    dynamicColor: Boolean,
    pitchBlack: Boolean
): Pair<ColorScheme, GloomColorScheme>

fun ColorScheme.toPitchBlack() = copy(
    surface = Color.Black,
    background = Color.Black,
    surfaceContainer = Color.Black,
    surfaceContainerLow = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerHigh = Color.Black,
    surfaceContainerHighest = Color.Black,
    surfaceVariant = Color.Black,
)
