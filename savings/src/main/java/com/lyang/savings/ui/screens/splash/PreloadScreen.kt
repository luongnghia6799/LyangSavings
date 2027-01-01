package com.lyang.savings.ui.screens.splash

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.lyang.savings.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SplashNavyTop = Color(0xFF0B1622)
private val SplashNavyMid = Color(0xFF102232)
private val SplashNavyBottom = Color(0xFF09131E)
private val SplashGold = Color(0xFFF0C45C)
private val SplashGoldSoft = Color(0xFFFFE08A)
private val SplashTeal = Color(0xFF1C8A99)

@Composable
fun PreloadScreen(
    onFinished: () -> Unit
) {
    val logoScale = remember { Animatable(0.76f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(22f) }
    val progress = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "preloadGlow")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringRotation"
    )

    // Force light system bar icons while dark preload screen is shown
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(Unit) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            val previousLightStatus = controller?.isAppearanceLightStatusBars ?: false
            controller?.isAppearanceLightStatusBars = false
            onDispose {
                controller?.isAppearanceLightStatusBars = previousLightStatus
            }
        }
    }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1f, animationSpec = tween(560, easing = FastOutSlowInEasing))
        }
        launch {
            delay(160)
            launch {
                textAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
            }
            launch {
                textOffsetY.animateTo(0f, animationSpec = tween(460, easing = FastOutSlowInEasing))
            }
        }
        launch {
            delay(120)
            progress.animateTo(1f, animationSpec = tween(920, easing = FastOutSlowInEasing))
        }
        delay(1150)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SplashNavyTop, SplashNavyMid, SplashNavyBottom)
                )
            )
    ) {
        // Subtle ambient radial glow & geometric rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val baseRadius = size.minDimension * 0.42f * glowPulse

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SplashGold.copy(alpha = 0.16f * logoAlpha.value),
                        SplashTeal.copy(alpha = 0.10f * logoAlpha.value),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius
                ),
                radius = baseRadius,
                center = center
            )

            drawCircle(
                color = SplashGold.copy(alpha = 0.08f * logoAlpha.value),
                radius = size.minDimension * 0.27f,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawCircle(
                color = SplashTeal.copy(alpha = 0.10f * logoAlpha.value),
                radius = size.minDimension * 0.36f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Center Brand Logo + Title
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    }
            ) {
                // Subtle rotating accent halo behind logo card
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .graphicsLayer { rotationZ = ringRotation }
                        .clip(RoundedCornerShape(36.dp))
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(
                                    SplashGold.copy(alpha = 0.45f),
                                    SplashTeal.copy(alpha = 0.22f),
                                    Color.Transparent,
                                    SplashGoldSoft.copy(alpha = 0.35f),
                                    SplashGold.copy(alpha = 0.45f)
                                )
                            )
                        )
                )

                Surface(
                    modifier = Modifier.size(128.dp),
                    shape = RoundedCornerShape(33.dp),
                    color = SplashNavyTop,
                    shadowElevation = 18.dp,
                    border = BorderStroke(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                SplashGoldSoft.copy(alpha = 0.72f),
                                SplashTeal.copy(alpha = 0.45f),
                                SplashGold.copy(alpha = 0.55f)
                            )
                        )
                    )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "Lyang Savings",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetY.value
                }
            ) {
                Text(
                    text = "Lyang Savings",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = Color(0xFFF8FAFC)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Quản lý sổ tiết kiệm thông minh",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF9FB4C7),
                    letterSpacing = 0.2.sp
                )
            }

            Spacer(modifier = Modifier.weight(1.15f))

            // Minimal gold-to-teal progress indicator at bottom
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(bottom = 36.dp)
                    .alpha(textAlpha.value)
            ) {
                Box(
                    modifier = Modifier
                        .width(156.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(SplashTeal, SplashGold, SplashGoldSoft)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Đang khởi tạo...",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF7D95AA),
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}
