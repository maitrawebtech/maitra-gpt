package com.maitra.maitragpt.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val MaitraDarkColorScheme = darkColorScheme(
    primary         = NeonBlue,
    onPrimary       = DeepVoid,
    secondary       = NeonPurple,
    onSecondary     = TextPrimary,
    tertiary        = NeonCyan,
    background      = DeepVoid,
    onBackground    = TextPrimary,
    surface         = DarkCard,
    onSurface       = TextPrimary,
    surfaceVariant  = CardSurface,
    onSurfaceVariant= TextSecondary,
    error           = AccentRed,
    outline         = CardBorder
)

@Composable
fun MaitraGPTTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaitraDarkColorScheme,
        typography  = MaitraTypography,
        content     = content
    )
}
