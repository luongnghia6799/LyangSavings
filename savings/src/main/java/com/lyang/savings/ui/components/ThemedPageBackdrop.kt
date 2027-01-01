package com.lyang.savings.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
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
 * Zero-allocation-per-frame minimal thematic vector backdrop using drawWithCache.
 * All Paths, Strokes, and Offsets are cached once per layout size.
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

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val thinStroke = Stroke(width = 1.1.dp.toPx())
                val dashedStroke = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                )

                when (theme) {
                    PageBackdropTheme.DASHBOARD_HERO -> {
                        val wavePaths = List(4) { i ->
                            val yOffset = i * 16.dp.toPx()
                            Path().apply {
                                moveTo(-40f, h * 0.25f + yOffset)
                                cubicTo(
                                    w * 0.28f, h * 0.05f + yOffset,
                                    w * 0.65f, h * 0.55f + yOffset,
                                    w + 40f, h * 0.22f + yOffset
                                )
                            }
                        }
                        val lowerWave = Path().apply {
                            moveTo(-20f, h * 0.85f)
                            cubicTo(
                                w * 0.3f, h * 0.72f,
                                w * 0.65f, h * 0.96f,
                                w + 20f, h * 0.68f
                            )
                        }
                        onDrawBehind {
                            wavePaths.forEachIndexed { i, path ->
                                drawPath(
                                    path = path,
                                    color = if (i == 0) softAccent else strokeColor,
                                    style = if (i == 2) dashedStroke else thinStroke
                                )
                            }
                            drawPath(path = lowerWave, color = softAccent, style = thinStroke)
                        }
                    }

                    PageBackdropTheme.GOALS -> {
                        val center = Offset(w * 0.92f, h * 0.14f)
                        val radii = listOf(64.dp.toPx(), 108.dp.toPx(), 156.dp.toPx(), 210.dp.toPx())
                        val arcPath = Path().apply {
                            moveTo(-20f, h * 0.82f)
                            quadraticBezierTo(w * 0.35f, h * 0.76f, w * 0.52f, h * 0.56f)
                        }
                        val endDot = Offset(w * 0.52f, h * 0.56f)
                        val dotRadius = 4.dp.toPx()
                        onDrawBehind {
                            radii.forEachIndexed { idx, radius ->
                                drawCircle(
                                    color = if (idx == 1) strokeColor else softAccent,
                                    radius = radius,
                                    center = center,
                                    style = if (idx == 2) dashedStroke else thinStroke
                                )
                            }
                            drawPath(path = arcPath, color = strokeColor, style = dashedStroke)
                            drawCircle(color = strokeColor, radius = dotRadius, center = endDot)
                        }
                    }

                    PageBackdropTheme.ACCOUNTS -> {
                        val pivot = Offset(w * 0.86f, h * 0.16f)
                        val rectSize = Size(190.dp.toPx(), 118.dp.toPx())
                        val corner = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                        val topLeft1 = Offset(w * 0.62f, h * 0.06f)
                        val topLeft2 = Offset(w * 0.67f, h * 0.09f)
                        val startX = 24.dp.toPx()
                        val startY = h * 0.72f
                        val step = 18.dp.toPx()
                        val dotR = 1.6.dp.toPx()
                        val dots = buildList(25) {
                            for (r in 0..4) {
                                for (c in 0..4) {
                                    add(Offset(startX + c * step, startY + r * step))
                                }
                            }
                        }
                        onDrawBehind {
                            rotate(degrees = -14f, pivot = pivot) {
                                drawRoundRect(
                                    color = strokeColor,
                                    topLeft = topLeft1,
                                    size = rectSize,
                                    cornerRadius = corner,
                                    style = thinStroke
                                )
                                drawRoundRect(
                                    color = softAccent,
                                    topLeft = topLeft2,
                                    size = rectSize,
                                    cornerRadius = corner,
                                    style = dashedStroke
                                )
                            }
                            dots.forEach { pt ->
                                drawCircle(color = softAccent, radius = dotR, center = pt)
                            }
                        }
                    }

                    PageBackdropTheme.PROFILE -> {
                        val center = Offset(w * 0.5f, h * 0.18f)
                        val radii = listOf(120.dp.toPx(), 178.dp.toPx(), 240.dp.toPx())
                        val wave = Path().apply {
                            moveTo(0f, h * 0.88f)
                            cubicTo(w * 0.3f, h * 0.82f, w * 0.7f, h * 0.94f, w, h * 0.85f)
                        }
                        onDrawBehind {
                            radii.forEachIndexed { idx, radius ->
                                drawCircle(
                                    color = if (idx == 0) strokeColor else softAccent,
                                    radius = radius,
                                    center = center,
                                    style = if (idx == 1) dashedStroke else thinStroke
                                )
                            }
                            drawPath(path = wave, color = strokeColor, style = thinStroke)
                        }
                    }
                }
            }
    )
}
