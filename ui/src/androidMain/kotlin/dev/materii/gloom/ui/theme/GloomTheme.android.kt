package dev.materii.gloom.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import dev.materii.gloom.util.supportsMonet

@Composable
actual fun getColorSchemes(
    darkTheme: Boolean,
    dynamicColor: Boolean,
    pitchBlack: Boolean
): Pair<ColorScheme, GloomColorScheme> {
    // We don't technically need to check for dynamic theming support
    // here because it's locked behind a setting that itself is SDK restricted
    // but it's good to be cautious anyway.
    return when {
        dynamicColor && darkTheme && supportsMonet  -> dynamicDarkColorScheme(LocalContext.current) to darkGloomColorScheme()
        dynamicColor && !darkTheme && supportsMonet -> dynamicLightColorScheme(LocalContext.current) to lightGloomColorScheme()
        darkTheme                                   -> darkColorScheme() to darkGloomColorScheme()
        else                                        -> lightColorScheme() to lightGloomColorScheme()
    }
}
