package com.nozcodex.growgreen.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkForestColorScheme = darkColorScheme(
    primary = NeonMint,
    secondary = MintVariant,
    tertiary = DarkForestGreen,
    background = Charcoal,
    surface = Charcoal,
    onPrimary = Charcoal,
    onSecondary = Charcoal,
    onTertiary = NeonMint,
    onBackground = NeonMint,
    onSurface = NeonMint
)

// Esquema de Cores Neurofriendly: Baixo contraste, cores pastel, calma visual.
private val NeurofriendlyColorScheme = darkColorScheme(
    primary = NeuroPrimary,
    secondary = NeuroSecondary,
    tertiary = Color(0xFF454749),
    background = NeuroBackground,
    surface = NeuroSurface,
    onPrimary = Color(0xFF1B3728),
    onSecondary = Color(0xFF2C3132),
    onTertiary = NeuroPrimary,
    onBackground = NeuroText,
    onSurface = NeuroText,
    outline = Color(0xFF44474E)
)

@Composable
fun GrowGreenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    neurofriendlyMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        neurofriendlyMode -> NeurofriendlyColorScheme
        else -> DarkForestColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Poderíamos ter um TypographyNeurofriendly aqui
        content = content
    )
}
