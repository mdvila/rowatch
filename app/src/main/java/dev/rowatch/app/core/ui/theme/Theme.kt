package dev.rowatch.app.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// "Ultraviolet" brand palette — a vivid gamer purple with a pink Limited badge
// (tertiaryContainer). Roblox-adjacent but a distinct accent, not Roblox's brand red.
private val LightColors = lightColorScheme(
    primary = Color(0xFF6D3BD1),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF24005A),
    secondary = Color(0xFF5B5372),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE7DEF6),
    onSecondaryContainer = Color(0xFF2A2140),
    tertiary = Color(0xFF9A3B6E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E8),
    onTertiaryContainer = Color(0xFF3A0723),
    background = Color(0xFFFBF8FE),
    onBackground = Color(0xFF1C1A22),
    surface = Color(0xFFFBF8FE),
    onSurface = Color(0xFF1C1A22),
    surfaceVariant = Color(0xFFE6E0EE),
    onSurfaceVariant = Color(0xFF48454F),
    outline = Color(0xFF7C7689),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFCFBCFF),
    onPrimary = Color(0xFF390D8A),
    primaryContainer = Color(0xFF5426B0),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFC9C0DC),
    onSecondary = Color(0xFF31293F),
    secondaryContainer = Color(0xFF453C57),
    onSecondaryContainer = Color(0xFFE7DEF6),
    tertiary = Color(0xFFFFB0CE),
    onTertiary = Color(0xFF5A1138),
    tertiaryContainer = Color(0xFF63234A),
    onTertiaryContainer = Color(0xFFFFD8E8),
    background = Color(0xFF141218),
    onBackground = Color(0xFFE6E1E9),
    surface = Color(0xFF141218),
    onSurface = Color(0xFFE6E1E9),
    surfaceVariant = Color(0xFF48454F),
    onSurfaceVariant = Color(0xFFC9C3D0),
    outline = Color(0xFF938D9C),
)

@Composable
fun RoWatchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Off by default so RoWatch's own brand palette ships instead of the device's
    // wallpaper colors (Material You). Keep false to guarantee brand consistency.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
