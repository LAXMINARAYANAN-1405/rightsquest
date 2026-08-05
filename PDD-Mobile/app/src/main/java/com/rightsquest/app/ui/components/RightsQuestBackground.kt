package com.rightsquest.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

/**
 * Frontend PRD §1.5 — vertical gradient background with optional radial glow.
 * Light mode -> White to LightGreen (#E8F5ED) subtle gradient
 * Dark mode  -> #0D0D0D to #0F1F14 subtle gradient
 */
@Composable
fun RightsQuestGradientBackground(
    modifier: Modifier = Modifier,
    showGlow: Boolean = false,
) {
    val isDark = isSystemInDarkTheme()
    val gradientColors = if (isDark) {
        listOf(Color(0xFF0D0D0D), Color(0xFF0F1F14), Color(0xFF0D0D0D))
    } else {
        listOf(Color(0xFFFFFFFF), Color(0xFFE8F5ED), Color(0xFFFFFFFF))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = gradientColors,
                ),
            ),
    ) {
        if (showGlow) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = (-40).dp)
                    .background(
                        Brush.radialGradient(
                            colorStops = arrayOf(
                                0f to MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                0.55f to Color.Transparent,
                            ),
                            radius = 480f,
                        ),
                    ),
            )
        }
    }
}
