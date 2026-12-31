package com.lyang.savings.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs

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

    val targetIndex = remember(currentRoute) {
        items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0).toFloat()
    }

    val rawIndex = pagerIndexProvider() ?: targetIndex

    val animatedIndex by animateFloatAsState(
        targetValue = rawIndex,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "floatingDockIndex"
    )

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
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                items.forEachIndexed { index, item ->
                    val distance = abs(index - animatedIndex)
                    val activeness = (1f - distance).coerceIn(0f, 1f)
                    val isSelected = activeness > 0.5f

                    val pillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f * activeness)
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
                                onClick = { onNavigate(item.route) }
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
