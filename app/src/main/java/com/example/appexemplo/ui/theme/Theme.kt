package com.example.appexemplo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── PALETA ───────────────────────────────────────────────────────
val White       = Color(0xFFFFFFFF)
val OffWhite    = Color(0xFFF5F6FA)
val Surface1    = Color(0xFFEEF0F7)
val Surface2    = Color(0xFFE4E7F2)
val Outline     = Color(0xFFD0D4E8)
val TextPrimary = Color(0xFF0D0F1A)
val TextSecond  = Color(0xFF5C6080)
val TextHint    = Color(0xFF9EA3BF)

// Accent: azul-índigo profissional
val Accent      = Color(0xFF2D54E8)
val AccentLight = Color(0xFF5B79F0)
val AccentFaint = Color(0xFFEBEEFC)

// Status
val Green       = Color(0xFF1DB86C)
val GreenFaint  = Color(0xFFE6F8F0)
val Red         = Color(0xFFE83535)
val RedFaint    = Color(0xFFFDECEC)
val Amber       = Color(0xFFE8A22D)
val AmberFaint  = Color(0xFFFEF5E7)

private val LightColors = lightColorScheme(
    primary          = Accent,
    onPrimary        = White,
    primaryContainer = AccentFaint,
    onPrimaryContainer = Accent,
    secondary        = TextSecond,
    onSecondary      = White,
    background       = OffWhite,
    onBackground     = TextPrimary,
    surface          = White,
    onSurface        = TextPrimary,
    surfaceVariant   = Surface1,
    onSurfaceVariant = TextSecond,
    outline          = Outline
)

@Composable
fun LoanManagerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}