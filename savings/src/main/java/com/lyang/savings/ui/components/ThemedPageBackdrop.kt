package com.lyang.savings.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

enum class PageBackdropTheme {
    DASHBOARD_HERO,
    GOALS,
    ACCOUNTS,
    PROFILE
}

/**
 * Ultra-minimal thematic vector line-art backdrop rendered smoothly with Canvas.
 * Keeps visual noise near zero while giving each tab a signature fintech craft feel.
 */
@Composable
fun ThemedPageBackdrop(
    theme: PageBackdropTheme,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    val strokeColor = when (theme) {
        PageBackdropTheme.DASHBOARD_HERO -> Color.White.copy(alpha = 0.08f)
        else -> tint.copy(alpha = 0.075f)
    }
    val softAccent = when (theme) {
        PageBackdropTheme.DASHBOARD_HERO -> Color(0xFF34D399).copy(alpha = 0.14f)
        else -> tint.copy(alpha = 0.045f)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val thinStroke = Stroke(width = 1.1.dp.toPx())
        val dashedStroke = Stroke(
            width = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
        )

        when (theme) {
            PageBackdropTheme.DASHBOARD_HERO -> {
                // Flowing financial wave ribbons inspired by the app logo
                for (i in 0..3) {
                    val yOffset = i * 16.dp.toPx()
                    val path = Path().apply {
                        moveTo(-40f, h * 0.25f + yOffset)
                        cubicTo(
                            w * 0.28f, h * 0.05f + yOffset,
                            w * 0.65f, h * 0.55f + yOffset,
                            w + 40f, h * 0.22f + yOffset
                        )
                    }
                    drawPath(
                        path = path,
                        color = if (i == 0) softAccent else strokeColor,
                        style = if (i == 2) dashedStroke else thinStroke
                    )
                }

                // Bottom-left subtle ascending curve
                val lowerWave = Path().apply {
                    moveTo(-20f, h * 0.85f)
                    cubicTo(
                        w * 0.3f, h * 0.72f,
                        w * 0.65f, h * 0.96f,
                        w + 20f, h * 0.68f
                    )
                }
                drawPath(path = lowerWave, color = softAccent, style = thinStroke)
            }

            PageBackdropTheme.GOALS -> {
                // Concentric minimal target rings in top-right corner
                val center = Offset(w * 0.92f, h * 0.14f)
                listOf(64.dp, 108.dp, 156.dp, 210.dp).forEachIndexed { idx, radius ->
                    drawCircle(
                        color = if (idx == 1) strokeColor else softAccent,
                        radius = radius.toPx(),
                        center = center,
                        style = if (idx == 2) dashedStroke else thinStroke
                    )
                }
                // Rising milestone trajectory arc at bottom-left
                val arcPath = Path().apply {
                    moveTo(-20f, h * 0.82f)
                    quadraticBezierTo(w * 0.35f, h * 0.76f, w * 0.52f, h * 0.56f)
                }
                drawPath(path = arcPath, color = strokeColor, style = dashedStroke)
                drawCircle(color = strokeColor, radius = 4.dp.toPx(), center = Offset(w * 0.52f, h * 0.56f))
            }

            PageBackdropTheme.ACCOUNTS -> {
                // Minimal tilted bank-card wireframe outlines at top-right & bottom-left
                rotate(degrees = -14f, pivot = Offset(w * 0.86f, h * 0.16f)) {
                    drawRoundRect(
                        color = strokeColor,
                        topLeft = Offset(w * 0.62f, h * 0.06f),
                        size = Size(190.dp.toPx(), 118.dp.toPx()),
                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                        style = thinStroke
                    )
                    drawRoundRect(
                        color = softAccent,
                        topLeft = Offset(w * 0.67f, h * 0.09f),
                        size = Size(190.dp.toPx(), 118.dp.toPx()),
                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                        style = dashedStroke
                    )
                }

                // Subtle vault grid dots on lower left
                val startX = 24.dp.toPx()
                val startY = h * 0.72f
                val step = 18.dp.toPx()
                for (r in 0..4) {
                    for (c in 0..4) {
                        drawCircle(
                            color = softAccent,
                            radius = 1.6.dp.toPx(),
                            center = Offset(startX + c * step, startY + r * step)
                        )
                    }
                }
            }

            PageBackdropTheme.PROFILE -> {
                // Soft concentric aura arcs framing the profile card at top center
                val center = Offset(w * 0.5f, h * 0.18f)
                listOf(120.dp, 178.dp, 240.dp).forEachIndexed { idx, radius ->
                    drawCircle(
                        color = if (idx == 0) strokeColor else softAccent,
                        radius = radius.toPx(),
                        center = center,
                        style = if (idx == 1) dashedStroke else thinStroke
                    )
                }
                // Gentle wave at bottom
                val wave = Path().apply {
                    moveTo(0f, h * 0.88f)
                    cubicTo(w * 0.3f, h * 0.82f, w * 0.7f, h * 0.94f, w, h * 0.85f)
                }
                drawPath(path = wave, color = strokeColor, style = thinStroke)
            }
        }
    }
}
