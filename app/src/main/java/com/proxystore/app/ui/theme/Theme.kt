package com.proxystore.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val IndigoDeep = Color(0xFF0B1020)
val IndigoSurface = Color(0xFF141A2E)
val IndigoCard = Color(0xFF1B2340)
val CyanGlow = Color(0xFF22D3EE)
val AmberGlow = Color(0xFFFBBF24)
val IndigoAccent = Color(0xFF818CF8)
val TextPrimary = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)
val OpenGreen = Color(0xFF34D399)
val ClosedRose = Color(0xFFFB7185)
val NicheViolet = Color(0xFFC084FC)

private val DarkColors = darkColorScheme(
    primary = CyanGlow,
    onPrimary = Color(0xFF082F49),
    secondary = AmberGlow,
    onSecondary = Color(0xFF422006),
    tertiary = IndigoAccent,
    background = IndigoDeep,
    onBackground = TextPrimary,
    surface = IndigoSurface,
    onSurface = TextPrimary,
    surfaceVariant = IndigoCard,
    onSurfaceVariant = TextMuted,
    outline = Color(0xFF334155),
)

@Composable
fun ProxyStoreTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content,
    )
}
