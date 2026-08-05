package com.rightsquest.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

/**
 * Frontend PRD Screen 02/03 — 2-step pill indicator.
 * Active: 28×7dp Primary Blue; Inactive: 14×7dp White 25%.
 */
@Composable
fun OnboardingStepIndicator(
    activeStep: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepPill(isActive = activeStep == 1)
        StepPill(isActive = activeStep == 2)
    }
}

@Composable
private fun StepPill(isActive: Boolean) {
    Box(
        modifier = Modifier
            .height(7.dp)
            .width(if (isActive) 28.dp else 14.dp)
            .clip(RoundedCornerShape(50))
            .background(if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)),
    )
}
