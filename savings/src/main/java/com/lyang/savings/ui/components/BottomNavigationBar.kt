package com.lyang.savings.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CustomBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    pagerIndexProvider: () -> Float? = { null }
) {
    val items = remember {
        listOf(
            NavigationItemData("dashboard", "Tổng quan", SolarIcons.Home, SolarIcons.Home),
            NavigationItemData("goals", "Mục tiêu", SolarIcons.Target, SolarIcons.Target),
            NavigationItemData("all_accounts", "Sổ", SolarIcons.Wallet, SolarIcons.Wallet),
            NavigationItemData("profile", "Cá nhân", SolarIcons.User, SolarIcons.User)
        )
    }

    val externalIndex = remember(currentRoute) {
        items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0).toFloat()
    }
    val rawExternalIndex = pagerIndexProvider() ?: externalIndex

    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val indicatorIndex = remember { Animatable(rawExternalIndex) }
    var isDragging by remember { mutableStateOf(false) }
    // Locks the pill on the dropped/tapped tab until parent state catches up (prevents bounce-back!)
    var lockedTargetIndex by remember { mutableStateOf<Int?>(null) }
    var rowWidthPx by remember { mutableFloatStateOf(0f) }
    var lastHapticTab by remember { mutableIntStateOf(rawExternalIndex.roundToInt()) }

    LaunchedEffect(rawExternalIndex, isDragging) {
        if (isDragging) return@LaunchedEffect
        val locked = lockedTargetIndex
        if (locked != null) {
            if (rawExternalIndex.roundToInt() == locked) {
                lockedTargetIndex = null
            } else {
                // Ignore stale route/pager index while async navigation is in flight
                return@LaunchedEffect
            }
        }
        indicatorIndex.animateTo(
            targetValue = rawExternalIndex,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    // Safety timeout: if navigation didn't change route (e.g. dropped on same tab), unlock cleanly
    LaunchedEffect(lockedTargetIndex) {
        if (lockedTargetIndex != null) {
            kotlinx.coroutines.delay(500L)
            lockedTargetIndex = null
        }
    }

    val animatedIndex = indicatorIndex.value

    fun xToContinuousIndex(x: Float): Float {
        if (rowWidthPx <= 0f || items.size <= 1) return 0f
        val segmentWidth = rowWidthPx / items.size
        // Map center of first item -> 0f, center of last item -> (size - 1)f
        val normalized = ((x - segmentWidth * 0.5f) / segmentWidth)
        return normalized.coerceIn(0f, (items.size - 1).toFloat())
    }

    fun finishDrag() {
        val dropped = indicatorIndex.value.roundToInt().coerceIn(0, items.lastIndex)
        lockedTargetIndex = dropped
        isDragging = false
        scope.launch {
            indicatorIndex.animateTo(
                targetValue = dropped.toFloat(),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        onNavigate(items[dropped].route)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.12f)
                ),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .onSizeChanged { rowWidthPx = it.width.toFloat() }
                    .pointerInput(items.size) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                lockedTargetIndex = null
                                val nextIdx = xToContinuousIndex(offset.x)
                                lastHapticTab = nextIdx.roundToInt()
                                scope.launch { indicatorIndex.snapTo(nextIdx) }
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val nextIdx = xToContinuousIndex(change.position.x)
                                val nearest = nextIdx.roundToInt().coerceIn(0, items.lastIndex)
                                if (nearest != lastHapticTab) {
                                    lastHapticTab = nearest
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                scope.launch { indicatorIndex.snapTo(nextIdx) }
                            },
                            onDragEnd = { finishDrag() },
                            onDragCancel = { finishDrag() }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                items.forEachIndexed { index, item ->
                    val distance = abs(index - animatedIndex)
                    val activeness = (1f - distance).coerceIn(0f, 1f)
                    val isSelected = activeness > 0.5f

                    val pillColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDragging) 0.16f * activeness else 0.12f * activeness)
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "navItemColor"
                    )
                    val horizontalPadding by animateDpAsState(
                        targetValue = if (isSelected) 12.dp else 8.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "navPadding"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f + activeness * 1.15f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(26.dp))
                            .background(pillColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    lockedTargetIndex = index
                                    scope.launch {
                                        indicatorIndex.animateTo(
                                            targetValue = index.toFloat(),
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        )
                                    }
                                    onNavigate(item.route)
                                }
                            )
                            .padding(horizontal = horizontalPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.icon,
                                contentDescription = item.label,
                                tint = contentColor,
                                modifier = Modifier.size(22.dp)
                            )

                            if (activeness > 0.05f) {
                                Spacer(modifier = Modifier.width(6.dp * activeness))
                                Box(
                                    modifier = Modifier
                                        .layout { measurable, constraints ->
                                            val placeable = measurable.measure(constraints)
                                            val eased = ((activeness - 0.15f) / 0.85f).coerceIn(0f, 1f)
                                            val width = (placeable.width * eased).toInt()
                                            layout(width, placeable.height) {
                                                placeable.place(x = 0, y = 0)
                                            }
                                        }
                                        .clipToBounds()
                                        .graphicsLayer { alpha = activeness }
                                ) {
                                    Text(
                                        text = item.label,
                                        color = contentColor,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class NavigationItemData(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val isAction: Boolean = false
)
