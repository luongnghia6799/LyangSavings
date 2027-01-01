package com.lyang.savings.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val startXFraction: Float,
    val startYFraction: Float,
    val velocityX: Float,
    val velocityY: Float,
    val size: Float,
    val color: Color,
    val initialRotation: Float,
    val rotationSpeed: Float,
    val isCircle: Boolean
)

/**
 * Full-screen non-blocking confetti burst overlay for celebrations
 * (e.g., settling/rolling over a savings account or reaching 100% of a goal).
 */
@Composable
fun CelebrationConfettiOverlay(
    trigger: Boolean,
    onFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!trigger) return

    val palette = remember {
        listOf(
            Color(0xFF10B981), // Emerald
            Color(0xFF3B82F6), // Blue
            Color(0xFFF59E0B), // Amber
            Color(0xFFEC4899), // Pink
            Color(0xFF8B5CF6), // Violet
            Color(0xFF06B6D4), // Cyan
            Color(0xFFEF4444)  // Coral
        )
    }

    val particles = remember(trigger) {
        val rng = Random(System.currentTimeMillis())
        List(75) {
            val angle = rng.nextFloat() * PI.toFloat() * 2f
            val speed = 220f + rng.nextFloat() * 680f
            ConfettiParticle(
                startXFraction = 0.5f + (rng.nextFloat() - 0.5f) * 0.25f,
                startYFraction = 0.35f + (rng.nextFloat() - 0.5f) * 0.12f,
                velocityX = cos(angle) * speed,
                velocityY = sin(angle) * speed - 480f,
                size = 10f + rng.nextFloat() * 14f,
                color = palette[rng.nextInt(palette.size)],
                initialRotation = rng.nextFloat() * 360f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 720f,
                isCircle = rng.nextBoolean()
            )
        }
    }

    val progress = remember(trigger) { Animatable(0f) }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = LinearEasing)
        )
        onFinished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value * 1.9f // seconds
        val gravity = 1350f
        val alpha = (1f - ((progress.value - 0.65f) / 0.35f).coerceIn(0f, 1f))

        particles.forEach { p ->
            val x = size.width * p.startXFraction + p.velocityX * t
            val y = size.height * p.startYFraction + p.velocityY * t + 0.5f * gravity * t * t
            if (y <= size.height + 60f && x >= -60f && x <= size.width + 60f) {
                val color = p.color.copy(alpha = alpha)
                if (p.isCircle) {
                    drawCircle(
                        color = color,
                        radius = p.size * 0.45f,
                        center = Offset(x, y)
                    )
                } else {
                    rotate(
                        degrees = p.initialRotation + p.rotationSpeed * t,
                        pivot = Offset(x, y)
                    ) {
                        drawRect(
                            color = color,
                            topLeft = Offset(x - p.size * 0.5f, y - p.size * 0.3f),
                            size = Size(p.size, p.size * 0.6f)
                        )
                    }
                }
            }
        }
    }
}
