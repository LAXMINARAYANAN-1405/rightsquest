package com.rightsquest.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val color: Color,
    val size: Float,
    val speedX: Float,
    val speedY: Float,
    val rotation: Float,
    val rotationSpeed: Float
)

@Composable
fun CelebrationLayer(
    modifier: Modifier = Modifier,
    xpAmount: Int = 100,
    triggerKey: Any? = null
) {
    val haptic = LocalHapticFeedback.current
    var isAnimActive by remember(triggerKey) { mutableStateOf(true) }

    // Run celebration feedback
    LaunchedEffect(triggerKey) {
        isAnimActive = true
        // Celebration haptic pattern (three quick pulses)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(150)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(150)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        
        // Disable after 3.5 seconds
        delay(3200)
        isAnimActive = false
    }

    if (!isAnimActive) return

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Confetti Burst Canvas
        val particles = remember(triggerKey) {
            List(60) {
                val angle = Random.nextFloat() * 2 * Math.PI
                val speed = Random.nextFloat() * 12 + 6
                ConfettiParticle(
                    x = 0.5f, // percentage of width (start from center)
                    y = 0.4f, // percentage of height
                    color = listOf(
                        Color(0xFF00FF88), // neon green
                        Color(0xFFFFD700), // gold
                        Color(0xFF00BFFF), // deep sky blue
                        Color(0xFFFF69B4), // hot pink
                        Color(0xFFFF4500)  // orange red
                    ).random(),
                    size = Random.nextFloat() * 14 + 10,
                    speedX = (Math.cos(angle) * speed).toFloat(),
                    speedY = (Math.sin(angle) * speed).toFloat() - 5f, // initial pop up
                    rotation = Random.nextFloat() * 360f,
                    rotationSpeed = Random.nextFloat() * 10 - 5f
                )
            }
        }

        var time by remember { mutableStateOf(0f) }
        LaunchedEffect(triggerKey) {
            val startTime = System.currentTimeMillis()
            while (System.currentTimeMillis() - startTime < 3000) {
                delay(16)
                time += 0.016f
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            particles.forEach { p ->
                // Apply physics
                // x_pos = startX + speedX * time
                // y_pos = startY + speedY * time + 0.5 * gravity * time^2
                val gravity = 35f
                val px = (width * p.x) + (p.speedX * time * 50f)
                val py = (height * p.y) + (p.speedY * time * 50f) + (0.5f * gravity * time * time * 50f)

                if (px in 0f..width && py in 0f..height) {
                    val alpha = (1f - (time / 3.0f)).coerceIn(0f, 1f)
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(px, py),
                        size = androidx.compose.ui.geometry.Size(p.size, p.size)
                    )
                }
            }
        }

        // XP Fly-Up Animation
        val alpha by animateFloatAsState(
            targetValue = if (time < 1.8f) 1f else 0f,
            animationSpec = tween(durationMillis = 2000),
            label = "xpAlpha"
        )
        val offsetUp by animateDpAsState(
            targetValue = if (time > 0.01f) (-160).dp else 0.dp,
            animationSpec = tween(durationMillis = 1800, easing = EaseOutQuad),
            label = "xpOffset"
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .offset(y = offsetUp)
                .alpha(alpha)
        ) {
            Text(
                text = "🎉 COMPLETE! 🎉",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFFD700), // Gold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "+$xpAmount XP",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF00FF88) // Neon Green
            )
        }
    }
}
