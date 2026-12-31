package com.lyang.savings.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Solar Bold Duotone icon set (24x24 viewport).
 * Each icon pairs a primary solid layer (alpha 1f) with a soft secondary layer (alpha 0.35f)
 * so icons render with crisp two-tone depth under any Material tint.
 */
object SolarIcons {

    private const val SECONDARY_ALPHA = 0.36f
    private val SOLID = SolidColor(Color.Black)

    val Home: ImageVector by lazy {
        ImageVector.Builder("SolarHome", 24.dp, 24.dp, 24f, 24f).apply {
            // Soft house body
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(3f, 10.5f)
                curveTo(3f, 9.2f, 3.6f, 8.0f, 4.7f, 7.2f)
                lineTo(10.3f, 3.1f)
                curveTo(11.3f, 2.3f, 12.7f, 2.3f, 13.7f, 3.1f)
                lineTo(19.3f, 7.2f)
                curveTo(20.4f, 8.0f, 21f, 9.2f, 21f, 10.5f)
                verticalLineTo(18f)
                curveTo(21f, 20.2f, 19.2f, 22f, 17f, 22f)
                horizontalLineTo(7f)
                curveTo(4.8f, 22f, 3f, 20.2f, 3f, 18f)
                close()
            }
            // Solid door / pill accent
            path(fill = SOLID) {
                moveTo(9f, 16.5f)
                curveTo(9f, 15.1f, 10.1f, 14f, 11.5f, 14f)
                horizontalLineTo(12.5f)
                curveTo(13.9f, 14f, 15f, 15.1f, 15f, 16.5f)
                verticalLineTo(22f)
                horizontalLineTo(9f)
                close()
            }
        }.build()
    }

    val Target: ImageVector by lazy {
        ImageVector.Builder("SolarTarget", 24.dp, 24.dp, 24f, 24f).apply {
            // Outer soft ring
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
            }
            // Middle ring cutout + inner bullseye
            path(fill = SOLID, pathFillType = PathFillType.EvenOdd) {
                moveTo(12f, 6.5f)
                curveTo(8.96f, 6.5f, 6.5f, 8.96f, 6.5f, 12f)
                curveTo(6.5f, 15.04f, 8.96f, 17.5f, 12f, 17.5f)
                curveTo(15.04f, 17.5f, 17.5f, 15.04f, 17.5f, 12f)
                curveTo(17.5f, 8.96f, 15.04f, 6.5f, 12f, 6.5f)
                close()
                moveTo(12f, 9f)
                curveTo(13.66f, 9f, 15f, 10.34f, 15f, 12f)
                curveTo(15f, 13.66f, 13.66f, 15f, 12f, 15f)
                curveTo(10.34f, 15f, 9f, 13.66f, 9f, 12f)
                curveTo(9f, 10.34f, 10.34f, 9f, 12f, 9f)
                close()
            }
            path(fill = SOLID) {
                moveTo(12f, 10.2f)
                curveTo(11f, 10.2f, 10.2f, 11f, 10.2f, 12f)
                curveTo(10.2f, 13f, 11f, 13.8f, 12f, 13.8f)
                curveTo(13f, 13.8f, 13.8f, 13f, 13.8f, 12f)
                curveTo(13.8f, 11f, 13f, 10.2f, 12f, 10.2f)
                close()
            }
        }.build()
    }

    val Wallet: ImageVector by lazy {
        ImageVector.Builder("SolarWallet", 24.dp, 24.dp, 24f, 24f).apply {
            // Soft wallet body
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(2f, 8f)
                curveTo(2f, 5.79f, 3.79f, 4f, 6f, 4f)
                horizontalLineTo(18f)
                curveTo(20.21f, 4f, 22f, 5.79f, 22f, 8f)
                verticalLineTo(17f)
                curveTo(22f, 19.21f, 20.21f, 21f, 18f, 21f)
                horizontalLineTo(6f)
                curveTo(3.79f, 21f, 2f, 19.21f, 2f, 17f)
                close()
            }
            // Solid clasp pocket
            path(fill = SOLID) {
                moveTo(15f, 10.5f)
                horizontalLineTo(22f)
                verticalLineTo(14.5f)
                horizontalLineTo(15f)
                curveTo(13.9f, 14.5f, 13f, 13.6f, 13f, 12.5f)
                curveTo(13f, 11.4f, 13.9f, 10.5f, 15f, 10.5f)
                close()
            }
            // Card notch top
            path(fill = SOLID) {
                moveTo(6.5f, 7.25f)
                horizontalLineTo(12.5f)
                curveTo(12.91f, 7.25f, 13.25f, 7.59f, 13.25f, 8f)
                curveTo(13.25f, 8.41f, 12.91f, 8.75f, 12.5f, 8.75f)
                horizontalLineTo(6.5f)
                curveTo(6.09f, 8.75f, 5.75f, 8.41f, 5.75f, 8f)
                curveTo(5.75f, 7.59f, 6.09f, 7.25f, 6.5f, 7.25f)
                close()
            }
        }.build()
    }

    val User: ImageVector by lazy {
        ImageVector.Builder("SolarUser", 24.dp, 24.dp, 24f, 24f).apply {
            // Solid head
            path(fill = SOLID) {
                moveTo(12f, 3f)
                curveTo(9.79f, 3f, 8f, 4.79f, 8f, 7f)
                curveTo(8f, 9.21f, 9.79f, 11f, 12f, 11f)
                curveTo(14.21f, 11f, 16f, 9.21f, 16f, 7f)
                curveTo(16f, 4.79f, 14.21f, 3f, 12f, 3f)
                close()
            }
            // Soft shoulders
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 13.5f)
                curveTo(7.58f, 13.5f, 4f, 15.74f, 4f, 18.5f)
                curveTo(4f, 20.16f, 5.34f, 21f, 7f, 21f)
                horizontalLineTo(17f)
                curveTo(18.66f, 21f, 20f, 20.16f, 20f, 18.5f)
                curveTo(20f, 15.74f, 16.42f, 13.5f, 12f, 13.5f)
                close()
            }
        }.build()
    }

    val History: ImageVector by lazy {
        ImageVector.Builder("SolarHistory", 24.dp, 24.dp, 24f, 24f).apply {
            // Soft clock circle
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
            }
            // Solid clock hands
            path(fill = SOLID) {
                moveTo(12f, 7f)
                curveTo(12.55f, 7f, 13f, 7.45f, 13f, 8f)
                verticalLineTo(11.59f)
                lineTo(15.3f, 13.88f)
                curveTo(15.69f, 14.27f, 15.69f, 14.9f, 15.3f, 15.3f)
                curveTo(14.9f, 15.69f, 14.27f, 15.69f, 13.88f, 15.3f)
                lineTo(11.29f, 12.71f)
                curveTo(11.11f, 12.52f, 11f, 12.27f, 11f, 12f)
                verticalLineTo(8f)
                curveTo(11f, 7.45f, 11.45f, 7f, 12f, 7f)
                close()
            }
        }.build()
    }

    val Eye: ImageVector by lazy {
        ImageVector.Builder("SolarEye", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 5f)
                curveTo(6.5f, 5f, 2.7f, 9.2f, 2f, 12f)
                curveTo(2.7f, 14.8f, 6.5f, 19f, 12f, 19f)
                curveTo(17.5f, 19f, 21.3f, 14.8f, 22f, 12f)
                curveTo(21.3f, 9.2f, 17.5f, 5f, 12f, 5f)
                close()
            }
            path(fill = SOLID) {
                moveTo(12f, 9f)
                curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
                curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
                curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f)
                close()
            }
        }.build()
    }

    val EyeClosed: ImageVector by lazy {
        ImageVector.Builder("SolarEyeClosed", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 5f)
                curveTo(6.5f, 5f, 2.7f, 9.2f, 2f, 12f)
                curveTo(2.7f, 14.8f, 6.5f, 19f, 12f, 19f)
                curveTo(17.5f, 19f, 21.3f, 14.8f, 22f, 12f)
                curveTo(21.3f, 9.2f, 17.5f, 5f, 12f, 5f)
                close()
            }
            path(fill = SOLID) {
                moveTo(4.7f, 3.3f)
                lineTo(20.7f, 19.3f)
                curveTo(21.1f, 19.7f, 21.1f, 20.3f, 20.7f, 20.7f)
                curveTo(20.3f, 21.1f, 19.7f, 21.1f, 19.3f, 20.7f)
                lineTo(3.3f, 4.7f)
                curveTo(2.9f, 4.3f, 2.9f, 3.7f, 3.3f, 3.3f)
                curveTo(3.7f, 2.9f, 4.3f, 2.9f, 4.7f, 3.3f)
                close()
            }
        }.build()
    }

    val TrendingUp: ImageVector by lazy {
        ImageVector.Builder("SolarTrendingUp", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(3f, 16.5f)
                lineTo(9.5f, 10f)
                lineTo(13.5f, 14f)
                lineTo(20f, 7.5f)
                verticalLineTo(19f)
                curveTo(20f, 20.1f, 19.1f, 21f, 18f, 21f)
                horizontalLineTo(5f)
                curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f)
                close()
            }
            path(fill = SOLID) {
                moveTo(15f, 6f)
                horizontalLineTo(21f)
                verticalLineTo(12f)
                curveTo(21f, 12.55f, 20.55f, 13f, 20f, 13f)
                curveTo(19.45f, 13f, 19f, 12.55f, 19f, 12f)
                verticalLineTo(9.41f)
                lineTo(13.71f, 14.71f)
                curveTo(13.32f, 15.1f, 12.68f, 15.1f, 12.29f, 14.71f)
                lineTo(9.5f, 11.91f)
                lineTo(4.71f, 16.71f)
                curveTo(4.32f, 17.1f, 3.68f, 17.1f, 3.29f, 16.71f)
                curveTo(2.9f, 16.32f, 2.9f, 15.68f, 3.29f, 15.29f)
                lineTo(8.79f, 9.79f)
                curveTo(9.18f, 9.4f, 9.82f, 9.4f, 10.21f, 9.79f)
                lineTo(13f, 12.59f)
                lineTo(17.59f, 8f)
                horizontalLineTo(15f)
                curveTo(14.45f, 8f, 14f, 7.55f, 14f, 7f)
                curveTo(14f, 6.45f, 14.45f, 6f, 15f, 6f)
                close()
            }
        }.build()
    }

    val DangerCircle: ImageVector by lazy {
        ImageVector.Builder("SolarDangerCircle", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
            }
            path(fill = SOLID) {
                moveTo(12f, 7f)
                curveTo(12.55f, 7f, 13f, 7.45f, 13f, 8f)
                verticalLineTo(12.5f)
                curveTo(13f, 13.05f, 12.55f, 13.5f, 12f, 13.5f)
                curveTo(11.45f, 13.5f, 11f, 13.05f, 11f, 12.5f)
                verticalLineTo(8f)
                curveTo(11f, 7.45f, 11.45f, 7f, 12f, 7f)
                close()
                moveTo(12f, 15.2f)
                curveTo(11.34f, 15.2f, 10.8f, 15.74f, 10.8f, 16.4f)
                curveTo(10.8f, 17.06f, 11.34f, 17.6f, 12f, 17.6f)
                curveTo(12.66f, 17.6f, 13.2f, 17.06f, 13.2f, 16.4f)
                curveTo(13.2f, 15.74f, 12.66f, 15.2f, 12f, 15.2f)
                close()
            }
        }.build()
    }

    val AddCircle: ImageVector by lazy {
        ImageVector.Builder("SolarAddCircle", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
            }
            path(fill = SOLID) {
                moveTo(12f, 7.5f)
                curveTo(12.55f, 7.5f, 13f, 7.95f, 13f, 8.5f)
                verticalLineTo(11f)
                horizontalLineTo(15.5f)
                curveTo(16.05f, 11f, 16.5f, 11.45f, 16.5f, 12f)
                curveTo(16.5f, 12.55f, 16.05f, 13f, 15.5f, 13f)
                horizontalLineTo(13f)
                verticalLineTo(15.5f)
                curveTo(13f, 16.05f, 12.55f, 16.5f, 12f, 16.5f)
                curveTo(11.45f, 16.5f, 11f, 16.05f, 11f, 15.5f)
                verticalLineTo(13f)
                horizontalLineTo(8.5f)
                curveTo(7.95f, 13f, 7.5f, 12.55f, 7.5f, 12f)
                curveTo(7.5f, 11.45f, 7.95f, 11f, 8.5f, 11f)
                horizontalLineTo(11f)
                verticalLineTo(8.5f)
                curveTo(11f, 7.95f, 11.45f, 7.5f, 12f, 7.5f)
                close()
            }
        }.build()
    }

    val Search: ImageVector by lazy {
        ImageVector.Builder("SolarSearch", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(11f, 3f)
                curveTo(6.58f, 3f, 3f, 6.58f, 3f, 11f)
                curveTo(3f, 15.42f, 6.58f, 19f, 11f, 19f)
                curveTo(15.42f, 19f, 19f, 15.42f, 19f, 11f)
                curveTo(19f, 6.58f, 15.42f, 3f, 11f, 3f)
                close()
            }
            path(fill = SOLID) {
                moveTo(17.7f, 16.3f)
                lineTo(20.7f, 19.3f)
                curveTo(21.1f, 19.7f, 21.1f, 20.3f, 20.7f, 20.7f)
                curveTo(20.3f, 21.1f, 19.7f, 21.1f, 19.3f, 20.7f)
                lineTo(16.3f, 17.7f)
                curveTo(15.9f, 17.3f, 15.9f, 16.7f, 16.3f, 16.3f)
                curveTo(16.7f, 15.9f, 17.3f, 15.9f, 17.7f, 16.3f)
                close()
            }
        }.build()
    }

    val GridView: ImageVector by lazy {
        ImageVector.Builder("SolarGridView", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID) {
                // Top-left & bottom-right solid squares
                moveTo(4f, 6f)
                curveTo(4f, 4.9f, 4.9f, 4f, 6f, 4f)
                horizontalLineTo(9f)
                curveTo(10.1f, 4f, 11f, 4.9f, 11f, 6f)
                verticalLineTo(9f)
                curveTo(11f, 10.1f, 10.1f, 11f, 9f, 11f)
                horizontalLineTo(6f)
                curveTo(4.9f, 11f, 4f, 10.1f, 4f, 9f)
                close()
                moveTo(13f, 15f)
                curveTo(13f, 13.9f, 13.9f, 13f, 15f, 13f)
                horizontalLineTo(18f)
                curveTo(19.1f, 13f, 20f, 13.9f, 20f, 15f)
                verticalLineTo(18f)
                curveTo(20f, 19.1f, 19.1f, 20f, 18f, 20f)
                horizontalLineTo(15f)
                curveTo(13.9f, 20f, 13f, 19.1f, 13f, 18f)
                close()
            }
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                // Top-right & bottom-left soft squares
                moveTo(13f, 6f)
                curveTo(13f, 4.9f, 13.9f, 4f, 15f, 4f)
                horizontalLineTo(18f)
                curveTo(19.1f, 4f, 20f, 4.9f, 20f, 6f)
                verticalLineTo(9f)
                curveTo(20f, 10.1f, 19.1f, 11f, 18f, 11f)
                horizontalLineTo(15f)
                curveTo(13.9f, 11f, 13f, 10.1f, 13f, 9f)
                close()
                moveTo(4f, 15f)
                curveTo(4f, 13.9f, 4.9f, 13f, 6f, 13f)
                horizontalLineTo(9f)
                curveTo(10.1f, 13f, 11f, 13.9f, 11f, 15f)
                verticalLineTo(18f)
                curveTo(11f, 19.1f, 10.1f, 20f, 9f, 20f)
                horizontalLineTo(6f)
                curveTo(4.9f, 20f, 4f, 19.1f, 4f, 18f)
                close()
            }
        }.build()
    }

    val ListView: ImageVector by lazy {
        ImageVector.Builder("SolarListView", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(4f, 6f)
                curveTo(4f, 4.9f, 4.9f, 4f, 6f, 4f)
                horizontalLineTo(18f)
                curveTo(19.1f, 4f, 20f, 4.9f, 20f, 6f)
                verticalLineTo(8f)
                curveTo(20f, 9.1f, 19.1f, 10f, 18f, 10f)
                horizontalLineTo(6f)
                curveTo(4.9f, 10f, 4f, 9.1f, 4f, 8f)
                close()
            }
            path(fill = SOLID) {
                moveTo(4f, 15f)
                curveTo(4f, 13.9f, 4.9f, 13f, 6f, 13f)
                horizontalLineTo(18f)
                curveTo(19.1f, 13f, 20f, 13.9f, 20f, 15f)
                verticalLineTo(17f)
                curveTo(20f, 18.1f, 19.1f, 19f, 18f, 19f)
                horizontalLineTo(6f)
                curveTo(4.9f, 19f, 4f, 18.1f, 4f, 17f)
                close()
            }
        }.build()
    }

    val Palette: ImageVector by lazy {
        ImageVector.Builder("SolarPalette", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(13.66f, 22f, 15f, 20.66f, 15f, 19f)
                curveTo(15f, 18.23f, 14.7f, 17.52f, 14.22f, 17f)
                curveTo(13.76f, 16.5f, 14.1f, 15.7f, 14.78f, 15.7f)
                horizontalLineTo(16.5f)
                curveTo(19.54f, 15.7f, 22f, 13.24f, 22f, 10.2f)
                curveTo(22f, 5.67f, 17.52f, 2f, 12f, 2f)
                close()
            }
            path(fill = SOLID) {
                // Paint dots
                moveTo(7.5f, 10f)
                curveTo(6.67f, 10f, 6f, 10.67f, 6f, 11.5f)
                curveTo(6f, 12.33f, 6.67f, 13f, 7.5f, 13f)
                curveTo(8.33f, 13f, 9f, 12.33f, 9f, 11.5f)
                curveTo(9f, 10.67f, 8.33f, 10f, 7.5f, 10f)
                close()
                moveTo(10.5f, 6.5f)
                curveTo(9.67f, 6.5f, 9f, 7.17f, 9f, 8f)
                curveTo(9f, 8.83f, 9.67f, 9.5f, 10.5f, 9.5f)
                curveTo(11.33f, 9.5f, 12f, 8.83f, 12f, 8f)
                curveTo(12f, 7.17f, 11.33f, 6.5f, 10.5f, 6.5f)
                close()
                moveTo(15.5f, 7.5f)
                curveTo(14.67f, 7.5f, 14f, 8.17f, 14f, 9f)
                curveTo(14f, 9.83f, 14.67f, 10.5f, 15.5f, 10.5f)
                curveTo(16.33f, 10.5f, 17f, 9.83f, 17f, 9f)
                curveTo(17f, 8.17f, 16.33f, 7.5f, 15.5f, 7.5f)
                close()
            }
        }.build()
    }

    val TextFont: ImageVector by lazy {
        ImageVector.Builder("SolarTextFont", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(4f, 6f)
                curveTo(4f, 4.34f, 5.34f, 3f, 7f, 3f)
                horizontalLineTo(17f)
                curveTo(18.66f, 3f, 20f, 4.34f, 20f, 6f)
                verticalLineTo(18f)
                curveTo(20f, 19.66f, 18.66f, 21f, 17f, 21f)
                horizontalLineTo(7f)
                curveTo(5.34f, 21f, 4f, 19.66f, 4f, 18f)
                close()
            }
            path(fill = SOLID) {
                moveTo(7.5f, 8f)
                curveTo(7.5f, 7.45f, 7.95f, 7f, 8.5f, 7f)
                horizontalLineTo(15.5f)
                curveTo(16.05f, 7f, 16.5f, 7.45f, 16.5f, 8f)
                curveTo(16.5f, 8.55f, 16.05f, 9f, 15.5f, 9f)
                horizontalLineTo(13f)
                verticalLineTo(16f)
                curveTo(13f, 16.55f, 12.55f, 17f, 12f, 17f)
                curveTo(11.45f, 17f, 11f, 16.55f, 11f, 16f)
                verticalLineTo(9f)
                horizontalLineTo(8.5f)
                curveTo(7.95f, 9f, 7.5f, 8.55f, 7.5f, 8f)
                close()
            }
        }.build()
    }

    val InfoCircle: ImageVector by lazy {
        ImageVector.Builder("SolarInfoCircle", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
            }
            path(fill = SOLID) {
                moveTo(12f, 7f)
                curveTo(11.34f, 7f, 10.8f, 7.54f, 10.8f, 8.2f)
                curveTo(10.8f, 8.86f, 11.34f, 9.4f, 12f, 9.4f)
                curveTo(12.66f, 9.4f, 13.2f, 8.86f, 13.2f, 8.2f)
                curveTo(13.2f, 7.54f, 12.66f, 7f, 12f, 7f)
                close()
                moveTo(12f, 11f)
                curveTo(12.55f, 11f, 13f, 11.45f, 13f, 12f)
                verticalLineTo(16.5f)
                curveTo(13f, 17.05f, 12.55f, 17.5f, 12f, 17.5f)
                curveTo(11.45f, 17.5f, 11f, 17.05f, 11f, 16.5f)
                verticalLineTo(12f)
                curveTo(11f, 11.45f, 11.45f, 11f, 12f, 11f)
                close()
            }
        }.build()
    }

    val Logout: ImageVector by lazy {
        ImageVector.Builder("SolarLogout", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(4f, 6f)
                curveTo(4f, 4.34f, 5.34f, 3f, 7f, 3f)
                horizontalLineTo(13f)
                curveTo(14.66f, 3f, 16f, 4.34f, 16f, 6f)
                verticalLineTo(18f)
                curveTo(16f, 19.66f, 14.66f, 21f, 13f, 21f)
                horizontalLineTo(7f)
                curveTo(5.34f, 21f, 4f, 19.66f, 4f, 18f)
                close()
            }
            path(fill = SOLID) {
                moveTo(16.71f, 8.29f)
                lineTo(19.71f, 11.29f)
                curveTo(20.1f, 11.68f, 20.1f, 12.32f, 19.71f, 12.71f)
                lineTo(16.71f, 15.71f)
                curveTo(16.32f, 16.1f, 15.68f, 16.1f, 15.29f, 15.71f)
                curveTo(14.9f, 15.32f, 14.9f, 14.68f, 15.29f, 14.29f)
                lineTo(16.59f, 13f)
                horizontalLineTo(11f)
                curveTo(10.45f, 13f, 10f, 12.55f, 10f, 12f)
                curveTo(10f, 11.45f, 10.45f, 11f, 11f, 11f)
                horizontalLineTo(16.59f)
                lineTo(15.29f, 9.71f)
                curveTo(14.9f, 9.32f, 14.9f, 8.68f, 15.29f, 8.29f)
                curveTo(15.68f, 7.9f, 16.32f, 7.9f, 16.71f, 8.29f)
                close()
            }
        }.build()
    }

    val Login: ImageVector by lazy {
        ImageVector.Builder("SolarLogin", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(8f, 6f)
                curveTo(8f, 4.34f, 9.34f, 3f, 11f, 3f)
                horizontalLineTo(17f)
                curveTo(18.66f, 3f, 20f, 4.34f, 20f, 6f)
                verticalLineTo(18f)
                curveTo(20f, 19.66f, 18.66f, 21f, 17f, 21f)
                horizontalLineTo(11f)
                curveTo(9.34f, 21f, 8f, 19.66f, 8f, 18f)
                close()
            }
            path(fill = SOLID) {
                moveTo(11.71f, 8.29f)
                lineTo(14.71f, 11.29f)
                curveTo(15.1f, 11.68f, 15.1f, 12.32f, 14.71f, 12.71f)
                lineTo(11.71f, 15.71f)
                curveTo(11.32f, 16.1f, 10.68f, 16.1f, 10.29f, 15.71f)
                curveTo(9.9f, 15.32f, 9.9f, 14.68f, 10.29f, 14.29f)
                lineTo(11.59f, 13f)
                horizontalLineTo(5f)
                curveTo(4.45f, 13f, 4f, 12.55f, 4f, 12f)
                curveTo(4f, 11.45f, 4.45f, 11f, 5f, 11f)
                horizontalLineTo(11.59f)
                lineTo(10.29f, 9.71f)
                curveTo(9.9f, 9.32f, 9.9f, 8.68f, 10.29f, 8.29f)
                curveTo(10.68f, 7.9f, 11.32f, 7.9f, 11.71f, 8.29f)
                close()
            }
        }.build()
    }

    val Pen: ImageVector by lazy {
        ImageVector.Builder("SolarPen", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(14.5f, 4.5f)
                lineTo(19.5f, 9.5f)
                lineTo(9.5f, 19.5f)
                lineTo(4f, 20f)
                lineTo(4.5f, 14.5f)
                close()
            }
            path(fill = SOLID) {
                moveTo(16.2f, 2.8f)
                curveTo(17.0f, 2.0f, 18.2f, 2.0f, 19.0f, 2.8f)
                lineTo(21.2f, 5.0f)
                curveTo(22.0f, 5.8f, 22.0f, 7.0f, 21.2f, 7.8f)
                lineTo(19.5f, 9.5f)
                lineTo(14.5f, 4.5f)
                close()
            }
        }.build()
    }

    val CheckCircle: ImageVector by lazy {
        ImageVector.Builder("SolarCheckCircle", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
            }
            path(fill = SOLID) {
                moveTo(16.71f, 8.79f)
                curveTo(17.1f, 9.18f, 17.1f, 9.82f, 16.71f, 10.21f)
                lineTo(11.21f, 15.71f)
                curveTo(10.82f, 16.1f, 10.18f, 16.1f, 9.79f, 15.71f)
                lineTo(7.29f, 13.21f)
                curveTo(6.9f, 12.82f, 6.9f, 12.18f, 7.29f, 11.79f)
                curveTo(7.68f, 11.4f, 8.32f, 11.4f, 8.71f, 11.79f)
                lineTo(10.5f, 13.59f)
                lineTo(15.29f, 8.79f)
                curveTo(15.68f, 8.4f, 16.32f, 8.4f, 16.71f, 8.79f)
                close()
            }
        }.build()
    }

    val Trash: ImageVector by lazy {
        ImageVector.Builder("SolarTrash", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(5f, 7f)
                horizontalLineTo(19f)
                lineTo(18f, 19.2f)
                curveTo(17.9f, 20.8f, 16.6f, 22f, 15f, 22f)
                horizontalLineTo(9f)
                curveTo(7.4f, 22f, 6.1f, 20.8f, 6f, 19.2f)
                close()
            }
            path(fill = SOLID) {
                moveTo(9f, 3f)
                horizontalLineTo(15f)
                curveTo(15.55f, 3f, 16f, 3.45f, 16f, 4f)
                verticalLineTo(5f)
                horizontalLineTo(20f)
                curveTo(20.55f, 5f, 21f, 5.45f, 21f, 6f)
                curveTo(21f, 6.55f, 20.55f, 7f, 20f, 7f)
                horizontalLineTo(4f)
                curveTo(3.45f, 7f, 3f, 6.55f, 3f, 6f)
                curveTo(3f, 5.45f, 3.45f, 5f, 4f, 5f)
                horizontalLineTo(8f)
                verticalLineTo(4f)
                curveTo(8f, 3.45f, 8.45f, 3f, 9f, 3f)
                close()
            }
        }.build()
    }

    val CloseCircle: ImageVector by lazy {
        ImageVector.Builder("SolarCloseCircle", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
            }
            path(fill = SOLID) {
                moveTo(9.2f, 7.8f)
                lineTo(12f, 10.6f)
                lineTo(14.8f, 7.8f)
                curveTo(15.2f, 7.4f, 15.8f, 7.4f, 16.2f, 7.8f)
                curveTo(16.6f, 8.2f, 16.6f, 8.8f, 16.2f, 9.2f)
                lineTo(13.4f, 12f)
                lineTo(16.2f, 14.8f)
                curveTo(16.6f, 15.2f, 16.6f, 15.8f, 16.2f, 16.2f)
                curveTo(15.8f, 16.6f, 15.2f, 16.6f, 14.8f, 16.2f)
                lineTo(12f, 13.4f)
                lineTo(9.2f, 16.2f)
                curveTo(8.8f, 16.6f, 8.2f, 16.6f, 7.8f, 16.2f)
                curveTo(7.4f, 15.8f, 7.4f, 15.2f, 7.8f, 14.8f)
                lineTo(10.6f, 12f)
                lineTo(7.8f, 9.2f)
                curveTo(7.4f, 8.8f, 7.4f, 8.2f, 7.8f, 7.8f)
                curveTo(8.2f, 7.4f, 8.8f, 7.4f, 9.2f, 7.8f)
                close()
            }
        }.build()
    }

    val Camera: ImageVector by lazy {
        ImageVector.Builder("SolarCamera", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(4f, 7f)
                horizontalLineTo(7f)
                lineTo(8.5f, 4.5f)
                curveTo(8.9f, 3.9f, 9.5f, 3.5f, 10.2f, 3.5f)
                horizontalLineTo(13.8f)
                curveTo(14.5f, 3.5f, 15.1f, 3.9f, 15.5f, 4.5f)
                lineTo(17f, 7f)
                horizontalLineTo(20f)
                curveTo(21.1f, 7f, 22f, 7.9f, 22f, 9f)
                verticalLineTo(18f)
                curveTo(22f, 19.66f, 20.66f, 21f, 19f, 21f)
                horizontalLineTo(5f)
                curveTo(3.34f, 21f, 2f, 19.66f, 2f, 18f)
                verticalLineTo(9f)
                curveTo(2f, 7.9f, 2.9f, 7f, 4f, 7f)
                close()
            }
            path(fill = SOLID) {
                moveTo(12f, 10f)
                curveTo(9.79f, 10f, 8f, 11.79f, 8f, 14f)
                curveTo(8f, 16.21f, 9.79f, 18f, 12f, 18f)
                curveTo(14.21f, 18f, 16f, 16.21f, 16f, 14f)
                curveTo(16f, 11.79f, 14.21f, 10f, 12f, 10f)
                close()
            }
        }.build()
    }

    val Bank: ImageVector by lazy {
        ImageVector.Builder("SolarBank", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(5f, 10f)
                horizontalLineTo(19f)
                verticalLineTo(18f)
                horizontalLineTo(5f)
                close()
            }
            path(fill = SOLID) {
                moveTo(12f, 3f)
                lineTo(21f, 8f)
                verticalLineTo(10f)
                horizontalLineTo(3f)
                verticalLineTo(8f)
                close()
                moveTo(3f, 19f)
                horizontalLineTo(21f)
                curveTo(21.55f, 19f, 22f, 19.45f, 22f, 20f)
                curveTo(22f, 20.55f, 21.55f, 21f, 21f, 21f)
                horizontalLineTo(3f)
                curveTo(2.45f, 21f, 2f, 20.55f, 2f, 20f)
                curveTo(2f, 19.45f, 2.45f, 19f, 3f, 19f)
                close()
            }
        }.build()
    }

    val Calendar: ImageVector by lazy {
        ImageVector.Builder("SolarCalendar", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(3f, 8f)
                curveTo(3f, 5.79f, 4.79f, 4f, 7f, 4f)
                horizontalLineTo(17f)
                curveTo(19.21f, 4f, 21f, 5.79f, 21f, 8f)
                verticalLineTo(17f)
                curveTo(21f, 19.21f, 19.21f, 21f, 17f, 21f)
                horizontalLineTo(7f)
                curveTo(4.79f, 21f, 3f, 19.21f, 3f, 17f)
                close()
            }
            path(fill = SOLID) {
                moveTo(7f, 4f)
                horizontalLineTo(17f)
                curveTo(19.21f, 4f, 21f, 5.79f, 21f, 8f)
                verticalLineTo(9.5f)
                horizontalLineTo(3f)
                verticalLineTo(8f)
                curveTo(3f, 5.79f, 4.79f, 4f, 7f, 4f)
                close()
                moveTo(8f, 2f)
                curveTo(8.55f, 2f, 9f, 2.45f, 9f, 3f)
                verticalLineTo(5f)
                curveTo(9f, 5.55f, 8.55f, 6f, 8f, 6f)
                curveTo(7.45f, 6f, 7f, 5.55f, 7f, 5f)
                verticalLineTo(3f)
                curveTo(7f, 2.45f, 7.45f, 2f, 8f, 2f)
                close()
                moveTo(16f, 2f)
                curveTo(16.55f, 2f, 17f, 2.45f, 17f, 3f)
                verticalLineTo(5f)
                curveTo(17f, 5.55f, 16.55f, 6f, 16f, 6f)
                curveTo(15.45f, 6f, 15f, 5.55f, 15f, 5f)
                verticalLineTo(3f)
                curveTo(15f, 2.45f, 15.45f, 2f, 16f, 2f)
                close()
            }
        }.build()
    }

    val Mail: ImageVector by lazy {
        ImageVector.Builder("SolarMail", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(2f, 8f)
                curveTo(2f, 5.79f, 3.79f, 4f, 6f, 4f)
                horizontalLineTo(18f)
                curveTo(20.21f, 4f, 22f, 5.79f, 22f, 8f)
                verticalLineTo(16f)
                curveTo(22f, 18.21f, 20.21f, 20f, 18f, 20f)
                horizontalLineTo(6f)
                curveTo(3.79f, 20f, 2f, 18.21f, 2f, 16f)
                close()
            }
            path(fill = SOLID) {
                moveTo(5.6f, 8.2f)
                lineTo(11.1f, 12.1f)
                curveTo(11.64f, 12.48f, 12.36f, 12.48f, 12.9f, 12.1f)
                lineTo(18.4f, 8.2f)
                curveTo(18.85f, 7.88f, 19.48f, 7.99f, 19.8f, 8.44f)
                curveTo(20.12f, 8.89f, 20.01f, 9.52f, 19.56f, 9.84f)
                lineTo(14.06f, 13.74f)
                curveTo(12.82f, 14.62f, 11.18f, 14.62f, 9.94f, 13.74f)
                lineTo(4.44f, 9.84f)
                curveTo(3.99f, 9.52f, 3.88f, 8.89f, 4.2f, 8.44f)
                curveTo(4.52f, 7.99f, 5.15f, 7.88f, 5.6f, 8.2f)
                close()
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder("SolarLock", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(4f, 13f)
                curveTo(4f, 10.79f, 5.79f, 9f, 8f, 9f)
                horizontalLineTo(16f)
                curveTo(18.21f, 9f, 20f, 10.79f, 20f, 13f)
                verticalLineTo(17f)
                curveTo(20f, 19.21f, 18.21f, 21f, 16f, 21f)
                horizontalLineTo(8f)
                curveTo(5.79f, 21f, 4f, 19.21f, 4f, 17f)
                close()
            }
            path(fill = SOLID) {
                moveTo(8f, 9f)
                verticalLineTo(7f)
                curveTo(8f, 4.79f, 9.79f, 3f, 12f, 3f)
                curveTo(14.21f, 3f, 16f, 4.79f, 16f, 7f)
                verticalLineTo(9f)
                horizontalLineTo(14f)
                verticalLineTo(7f)
                curveTo(14f, 5.9f, 13.1f, 5f, 12f, 5f)
                curveTo(10.9f, 5f, 10f, 5.9f, 10f, 7f)
                verticalLineTo(9f)
                close()
                moveTo(12f, 13f)
                curveTo(12.83f, 13f, 13.5f, 13.67f, 13.5f, 14.5f)
                verticalLineTo(16.5f)
                curveTo(13.5f, 17.33f, 12.83f, 18f, 12f, 18f)
                curveTo(11.17f, 18f, 10.5f, 17.33f, 10.5f, 16.5f)
                verticalLineTo(14.5f)
                curveTo(10.5f, 13.67f, 11.17f, 13f, 12f, 13f)
                close()
            }
        }.build()
    }

    val CloudDownload: ImageVector by lazy {
        ImageVector.Builder("SolarCloudDownload", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SOLID, fillAlpha = SECONDARY_ALPHA) {
                moveTo(6.5f, 19f)
                horizontalLineTo(17.5f)
                curveTo(19.99f, 19f, 22f, 16.99f, 22f, 14.5f)
                curveTo(22f, 12.16f, 20.22f, 10.23f, 17.94f, 10.02f)
                curveTo(17.24f, 6.59f, 14.21f, 4f, 10.6f, 4f)
                curveTo(6.46f, 4f, 3.1f, 7.36f, 3.1f, 11.5f)
                curveTo(3.1f, 11.68f, 3.11f, 11.86f, 3.12f, 12.04f)
                curveTo(2.43f, 12.76f, 2f, 13.73f, 2f, 14.8f)
                curveTo(2f, 17.12f, 4.02f, 19f, 6.5f, 19f)
                close()
            }
            path(fill = SOLID) {
                moveTo(12f, 10f)
                curveTo(12.55f, 10f, 13f, 10.45f, 13f, 11f)
                verticalLineTo(15.59f)
                lineTo(14.29f, 14.29f)
                curveTo(14.68f, 13.9f, 15.32f, 13.9f, 15.71f, 14.29f)
                curveTo(16.1f, 14.68f, 16.1f, 15.32f, 15.71f, 15.71f)
                lineTo(12.71f, 18.71f)
                curveTo(12.32f, 19.1f, 11.68f, 19.1f, 11.29f, 18.71f)
                lineTo(8.29f, 15.71f)
                curveTo(7.9f, 15.32f, 7.9f, 14.68f, 8.29f, 14.29f)
                curveTo(8.68f, 13.9f, 9.32f, 13.9f, 9.71f, 14.29f)
                lineTo(11f, 15.59f)
                verticalLineTo(11f)
                curveTo(11f, 10.45f, 11.45f, 10f, 12f, 10f)
                close()
            }
        }.build()
    }
}
