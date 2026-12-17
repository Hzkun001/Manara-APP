package id.antasari.manara.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ManaraLightColorScheme = lightColorScheme(
    primary = ManaraDarkGreen,
    onPrimary = ManaraWhite,
    primaryContainer = ManaraLime,
    onPrimaryContainer = ManaraDarkGreen,
    secondary = ManaraEmerald,
    onSecondary = ManaraWhite,
    secondaryContainer = ManaraSoftLime,
    onSecondaryContainer = ManaraDarkGreen,
    background = ManaraBgLight,
    onBackground = ManaraDarkGreen,
    surface = ManaraWhite,
    onSurface = ManaraDarkGreen,
    surfaceVariant = ManaraSurfaceSubtle,
    onSurfaceVariant = ManaraMuted,
    outline = ManaraBorder
)

@Composable
fun ManaraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ManaraLightColorScheme,
        typography = Typography,
        content = content
    )
}
