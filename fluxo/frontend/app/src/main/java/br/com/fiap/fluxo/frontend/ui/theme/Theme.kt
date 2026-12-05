package br.com.fiap.fluxo.frontend.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FluxoColorScheme = lightColorScheme(
    primary = FluxoGreen,
    onPrimary = FluxoCard,
    secondary = FluxoYellow,
    onSecondary = FluxoInk,
    background = FluxoPaper,
    onBackground = FluxoInk,
    surface = FluxoCard,
    onSurface = FluxoInk,
    surfaceVariant = FluxoMint,
    onSurfaceVariant = FluxoMuted,
    outline = FluxoBorder,
    error = FluxoRed
)

@Composable
fun FrontendTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FluxoColorScheme,
        typography = Typography,
        content = content
    )
}
