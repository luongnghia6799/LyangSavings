package com.lyang.savings.ui.screens.dashboard

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.EaseInOutQuart
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.lyang.savings.R
import com.lyang.savings.data.local.entity.ActivityLog
import com.lyang.savings.data.local.entity.ActivityType
import com.lyang.savings.data.local.entity.SavingAccountWithBank
import com.lyang.savings.ui.components.SolarIcons
import com.lyang.savings.ui.theme.*
import com.lyang.savings.utils.DateUtils
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.atan2
import kotlin.math.pow
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onSeeAllClick: () -> Unit,
    onGoalsClick: () -> Unit = {},
    onAddAccountClick: () -> Unit = {},
    onAccountClick: (String) -> Unit,
) {
    val accounts by viewModel.accounts.collectAsState()
    val activeCount by viewModel.activeAccountCount.collectAsState()
    val totalBalance by viewModel.totalBalance.collectAsState()
    val totalExpectedInterest by viewModel.totalExpectedInterest.collectAsState()
    val accruedInterest by viewModel.accruedInterestToDate.collectAsState()
    val totalProgress by viewModel.totalProgress.collectAsState()
    val averageDailyInterest by viewModel.averageDailyInterest.collectAsState()
    val averageInterestRate by viewModel.averageInterestRate.collectAsState()
    val maturityForecast by viewModel.maturityForecast.collectAsState()
    val bankDistribution by viewModel.bankDistribution.collectAsState()
    val recentLogs by viewModel.recentLogs.collectAsState()

    var showLogsSheet by remember { mutableStateOf(false) }
    var hideBalance by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(Unit) {
        viewModel.refreshProfile()
    }

    val maturedAccounts = remember(accounts) {
        accounts.filter { !it.account.isSettled && DateUtils.isMatured(it.account.maturityDate) }
    }

    val topAccounts = remember(accounts) {
        accounts
            .filter { !it.account.isSettled && !DateUtils.isMatured(it.account.maturityDate) }
            .sortedBy { DateUtils.startOfDayMillis(it.account.maturityDate) }
            .take(3)
    }

    val heroBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF062825),
                Color(0xFF0A4A41),
                Color(0xFF0D3530)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Full-bleed Emerald Hero backdrop behind top of screen (bleeds behind status bar)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .background(heroBrush)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF14B8A6).copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(780f, 120f),
                        radius = 700f
                    )
                )
        ) {
            com.lyang.savings.ui.components.ThemedPageBackdrop(
                theme = com.lyang.savings.ui.components.PageBackdropTheme.DASHBOARD_HERO
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            // 1. Emerald Full-Bleed Hero (Revolut-style, no title header)
            item {
                EmeraldFullBleedHero(
                    totalBalance = totalBalance,
                    expectedInterest = totalExpectedInterest,
                    accruedInterest = accruedInterest,
                    dailyInterest = averageDailyInterest,
                    averageRate = averageInterestRate,
                    totalProgress = totalProgress,
                    activeCount = activeCount,
                    hideBalance = hideBalance,
                    onToggleHide = { hideBalance = !hideBalance },
                    onLogsClick = { showLogsSheet = true },
                    onAddAccountClick = onAddAccountClick,
                    onGoalsClick = onGoalsClick,
                    onSeeAllClick = onSeeAllClick
                )
            }

            // 2. Floating Rounded Sheet (32.dp) rising cleanly over the Hero
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        // Subtle sheet pill handle
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Matured Alert (if any)
                        if (maturedAccounts.isNotEmpty()) {
                            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                                MaturedAlertSection(
                                    maturedCount = maturedAccounts.size,
                                    onClick = onSeeAllClick
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        // Horizontal Maturity Timeline (6 months)
                        if (maturityForecast.isNotEmpty()) {
                            HorizontalMaturityTimeline(
                                forecast = maturityForecast,
                                totalExpectedInterest = totalExpectedInterest,
                                hideBalance = hideBalance
                            )
                            Spacer(modifier = Modifier.height(22.dp))
                        }

                        // Ultra-clean 1-line Stacked Bank Allocation Bar
                        if (bankDistribution.isNotEmpty()) {
                            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                                StackedBankAllocationBar(
                                    distribution = bankDistribution,
                                    hideBalance = hideBalance
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // Upcoming Maturity Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sắp đáo hạn",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            TextButton(
                                onClick = onSeeAllClick,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Xem tất cả",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            // 3. Top 3 Upcoming Accounts
            if (topAccounts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(horizontal = 20.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Chưa có sổ tiết kiệm đang gửi",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Chạm \"Mở sổ\" ở trên để bắt đầu theo dõi lãi suất",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                items(topAccounts, key = { it.account.id }) { accountWithBank ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(horizontal = 20.dp)
                    ) {
                        SavingGoalItem(
                            data = accountWithBank,
                            onClick = { onAccountClick(accountWithBank.account.id) }
                        )
                    }
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .background(MaterialTheme.colorScheme.background)
                    )
                }
            }
        }

        if (showLogsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showLogsSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                dragHandle = { BottomSheetDefaults.DragHandle() }
            ) {
                ActivityLogsPanel(recentLogs)
            }
        }
    }
}

@Composable
private fun EmeraldFullBleedHero(
    totalBalance: Double,
    expectedInterest: Double,
    accruedInterest: Double,
    dailyInterest: Double,
    averageRate: Double,
    totalProgress: Float,
    activeCount: Int,
    hideBalance: Boolean,
    onToggleHide: () -> Unit,
    onLogsClick: () -> Unit,
    onAddAccountClick: () -> Unit,
    onGoalsClick: () -> Unit,
    onSeeAllClick: () -> Unit
) {
    val formatter = remember { DecimalFormat("#,###") }
    val emeraldGlow = Color(0xFF34D399)

    val animatedProgress by animateFloatAsState(
        targetValue = totalProgress.coerceIn(0f, 1f),
        animationSpec = tween(800, easing = EaseInOutQuart),
        label = "heroProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 10.dp, bottom = 24.dp, start = 20.dp, end = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal top utility bar (no title header)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(emeraldGlow, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = if (activeCount > 0) "$activeCount sổ · TB ${String.format(Locale.US, "%.2f", averageRate)}%/năm"
                        else "Lyang Savings",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onToggleHide,
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (hideBalance) SolarIcons.EyeClosed else SolarIcons.Eye,
                            contentDescription = "Ẩn/Hiện số dư",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    onClick = onLogsClick,
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = SolarIcons.History,
                            contentDescription = "Nhật ký",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Centered Hero Balance
        Text(
            text = if (hideBalance) "•••••••• đ" else "${formatter.format(totalBalance)} đ",
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp, letterSpacing = (-0.5).sp),
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Isolated Live Interest Ticker Pill (only this tiny pill recomposes on tick!)
        LiveInterestTickerPill(
            accruedInterest = accruedInterest,
            dailyInterest = dailyInterest,
            hideBalance = hideBalance,
            emeraldGlow = emeraldGlow
        )

        // Subtle progress bar under Live pill
        if (activeCount > 0) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.widthIn(max = 220.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(emeraldGlow)
                    )
                }
                Text(
                    text = "${(animatedProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3 Revolut-Style Circular Quick Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroQuickActionButton(
                icon = SolarIcons.AddCircle,
                label = "Mở sổ",
                isPrimary = true,
                onClick = onAddAccountClick
            )
            HeroQuickActionButton(
                icon = SolarIcons.Target,
                label = "Mục tiêu",
                isPrimary = false,
                onClick = onGoalsClick
            )
            HeroQuickActionButton(
                icon = SolarIcons.Wallet,
                label = "Tất cả sổ",
                isPrimary = false,
                onClick = onSeeAllClick
            )
        }
    }
}

@Composable
private fun HeroQuickActionButton(
    icon: ImageVector,
    label: String,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(52.dp),
            shape = CircleShape,
            color = if (isPrimary) Color(0xFF10B981) else Color.White.copy(alpha = 0.14f),
            border = if (isPrimary) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(23.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.92f)
        )
    }
}

@Composable
private fun HorizontalMaturityTimeline(
    forecast: List<MonthlyMaturityForecast>,
    totalExpectedInterest: Double,
    hideBalance: Boolean
) {
    var selectedIdx by remember(forecast) {
        mutableIntStateOf(forecast.indexOfFirst { it.totalPayout > 0 }.coerceAtLeast(0))
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Timeline đáo hạn",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            ) {
                Text(
                    text = if (hideBalance) "+•••• lãi" else "+${formatCompactVnd(totalExpectedInterest)} lãi",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            forecast.forEachIndexed { index, item ->
                val isSelected = index == selectedIdx
                val hasPayout = item.totalPayout > 0
                Surface(
                    onClick = { selectedIdx = index },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            hasPayout -> MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier.width(108.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "T${item.yearMonth.monthValue}/${item.yearMonth.year % 100}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(
                                        when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            hasPayout -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        },
                                        CircleShape
                                    )
                            )
                        }

                        Text(
                            text = when {
                                hideBalance && hasPayout -> "••••"
                                hasPayout -> formatCompactVnd(item.totalPayout)
                                else -> "Trống"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                hasPayout -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = if (item.accountCount > 0) "${item.accountCount} sổ về" else "Không có sổ",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StackedBankAllocationBar(
    distribution: Map<String, BankDistributionInfo>,
    hideBalance: Boolean
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val sorted = remember(distribution) {
        distribution.entries.sortedByDescending { it.value.amount }
    }
    var selectedBankName by remember(sorted) {
        mutableStateOf(sorted.firstOrNull()?.key)
    }
    val selectedEntry = remember(sorted, selectedBankName) {
        sorted.find { it.key == selectedBankName } ?: sorted.firstOrNull()
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tỷ trọng ngân hàng",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${sorted.size} ngân hàng",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Interactive Donut Pie Chart
                Box(
                    modifier = Modifier.size(144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(sorted) {
                                detectTapGestures { tapOffset ->
                                    val centerX = size.width / 2f
                                    val centerY = size.height / 2f
                                    val dx = tapOffset.x - centerX
                                    val dy = tapOffset.y - centerY
                                    val dist = sqrt(dx * dx + dy * dy)
                                    val outerR = minOf(centerX, centerY)
                                    if (dist in (outerR * 0.35f)..outerR) {
                                        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                        if (angle < 0f) angle += 360f
                                        var running = 0f
                                        for (entry in sorted) {
                                            val sweep = (entry.value.percentage / 100.0 * 360.0).toFloat()
                                            if (angle in running..(running + sweep)) {
                                                selectedBankName = entry.key
                                                break
                                            }
                                            running += sweep
                                        }
                                    }
                                }
                            }
                    ) {
                        val gapDegrees = if (sorted.size > 1) 2.5f else 0f
                        var startAngle = -90f
                        val baseStroke = 20.dp.toPx()
                        val selectedStroke = 25.dp.toPx()
                        val inset = selectedStroke / 2f + 2.dp.toPx()
                        val arcSize = androidx.compose.ui.geometry.Size(
                            size.width - inset * 2f,
                            size.height - inset * 2f
                        )
                        val topLeft = Offset(inset, inset)

                        sorted.forEach { (bankName, info) ->
                            val rawSweep = (info.percentage / 100.0 * 360.0).toFloat()
                            val sweep = (rawSweep - gapDegrees).coerceAtLeast(2f)
                            val isSelected = bankName == selectedEntry?.key
                            val sliceColor = getBankColor(bankName, isDark)
                            drawArc(
                                color = if (isSelected) sliceColor else sliceColor.copy(alpha = 0.72f),
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = if (isSelected) selectedStroke else baseStroke,
                                    cap = StrokeCap.Butt
                                )
                            )
                            startAngle += rawSweep
                        }
                    }

                    // Center Selected Bank Readout
                    if (selectedEntry != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        ) {
                            Text(
                                text = selectedEntry.key,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = getBankColor(selectedEntry.key, isDark),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.1f", selectedEntry.value.percentage)}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (hideBalance) "••••" else formatCompactVnd(selectedEntry.value.amount),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Interactive Legend List
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sorted.take(5).forEach { (bankName, info) ->
                        val isSelected = bankName == selectedEntry?.key
                        val sliceColor = getBankColor(bankName, isDark)
                        Surface(
                            onClick = { selectedBankName = bankName },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) sliceColor.copy(alpha = 0.12f) else Color.Transparent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .background(sliceColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = bankName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${info.percentage.toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) sliceColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartInsightsRow(
    nextAccount: SavingAccountWithBank?,
    bestRateAccount: SavingAccountWithBank?,
    activeCount: Int,
    hideBalance: Boolean,
    onNextClick: () -> Unit,
    onBestClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (nextAccount != null) {
            val days = DateUtils.remainingDaysUntil(nextAccount.account.maturityDate).coerceAtLeast(0L)
            val payout = nextAccount.account.principalAmount + nextAccount.account.expectedInterest
            InsightMiniCard(
                icon = SolarIcons.Calendar,
                iconTint = if (days <= 7) Warning else MaterialTheme.colorScheme.primary,
                label = "Đáo hạn gần nhất",
                value = "${nextAccount.bank.shortName} · Còn $days ngày",
                subValue = if (hideBalance) "•••••• đ" else formatCompactVnd(payout),
                onClick = onNextClick
            )
        }

        if (bestRateAccount != null) {
            InsightMiniCard(
                icon = SolarIcons.TrendingUp,
                iconTint = Success,
                label = "Lãi suất tốt nhất",
                value = "${bestRateAccount.bank.shortName} · ${bestRateAccount.account.interestRate}%",
                subValue = "Kỳ hạn ${bestRateAccount.account.termMonths} tháng",
                onClick = onBestClick
            )
        }

        InsightMiniCard(
            icon = SolarIcons.Wallet,
            iconTint = SecondaryBlue,
            label = "Danh mục đang gửi",
            value = "$activeCount sổ hoạt động",
            subValue = "Đang sinh lãi mỗi ngày",
            onClick = {}
        )
    }
}

@Composable
private fun InsightMiniCard(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    subValue: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.widthIn(min = 164.dp, max = 210.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(iconTint.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall,
                color = iconTint,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MaturityForecastSection(
    forecast: List<MonthlyMaturityForecast>,
    hideBalance: Boolean
) {
    var selectedIdx by remember(forecast) {
        mutableIntStateOf(forecast.indexOfFirst { it.totalPayout > 0 }.coerceAtLeast(0))
    }
    val maxPayout = remember(forecast) { forecast.maxOfOrNull { it.totalPayout }?.coerceAtLeast(1.0) ?: 1.0 }
    val formatter = remember { DecimalFormat("#,###") }

    Column {
        Text(
            text = "Dòng tiền đáo hạn 6 tháng",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                val selected = forecast.getOrNull(selectedIdx)
                if (selected != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Tháng ${selected.yearMonth.monthValue}/${selected.yearMonth.year}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (hideBalance) "•••••••• đ"
                                else if (selected.totalPayout > 0) "${formatter.format(selected.totalPayout)} đ"
                                else "Không có sổ đáo hạn",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected.totalPayout > 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected.accountCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "${selected.accountCount} sổ",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Interactive 6-bar vertical chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    forecast.forEachIndexed { index, item ->
                        val isSelected = index == selectedIdx
                        val fraction = (item.totalPayout / maxPayout).toFloat().coerceIn(0f, 1f)
                        val animatedHeight by animateFloatAsState(
                            targetValue = if (item.totalPayout > 0) fraction.coerceAtLeast(0.14f) else 0.05f,
                            animationSpec = tween(550, easing = EaseInOutQuart),
                            label = "bar_$index"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedIdx = index },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.68f)
                                    .weight(1f),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(animatedHeight)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                        .background(
                                            when {
                                                isSelected && item.totalPayout > 0 -> MaterialTheme.colorScheme.primary
                                                item.totalPayout > 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityLogsPanel(logs: List<ActivityLog>) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale("vi", "VN")) }
    val dateFormatter = remember { SimpleDateFormat("HH:mm · dd/MM/yyyy", Locale("vi", "VN")) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "Nhật ký hoạt động",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Chưa có hoạt động nào",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(logs) { log ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            val (icon, color) = when (log.type) {
                                ActivityType.ACCOUNT_OPENED -> SolarIcons.Bank to BrandGreen
                                ActivityType.ACCOUNT_SETTLED -> SolarIcons.CheckCircle to SecondaryBlue
                                ActivityType.ACCOUNT_ROLLED_OVER -> SolarIcons.TrendingUp to BrandGreen
                                ActivityType.GOAL_CREATED -> SolarIcons.Target to BrandOrange
                                ActivityType.GOAL_CONTRIBUTED -> SolarIcons.TrendingUp to BrandGreen
                                ActivityType.GOAL_DELETED -> SolarIcons.Trash to Error
                                else -> SolarIcons.InfoCircle to Color.Gray
                            }

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = log.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = dateFormatter.format(Date(log.timestamp)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = log.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                log.amount?.let {
                                    Text(
                                        text = formatter.format(it),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = color,
                                        modifier = Modifier.padding(top = 4.dp)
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

@Composable
fun HeaderSection(
    avatarUri: Uri?,
    onProfileClick: () -> Unit,
    onLogsClick: () -> Unit
) {
    val calendar = Calendar.getInstance()
    val dateFormat = SimpleDateFormat("EEEE, dd/MM", Locale("vi", "VN"))
    val dateString = dateFormat.format(calendar.time)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    val lunarDateString = com.lyang.savings.utils.LunarConverter.getLunarDateString(calendar)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$dateString · $lunarDateString",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Tổng quan",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onLogsClick,
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = SolarIcons.History,
                        contentDescription = "Nhật ký",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                onClick = onProfileClick,
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (avatarUri != null) {
                        AsyncImage(
                            model = avatarUri,
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Lyang Savings",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MaturedAlertSection(maturedCount: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    SolarIcons.DangerCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sổ đã tới hạn tất toán",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "Bạn có $maturedCount sổ tiết kiệm cần xử lý ngay",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun MainBalanceCard(
    totalBalance: Double,
    expectedInterest: Double,
    accruedInterest: Double,
    totalProgress: Float,
    dailyInterest: Double,
    monthlyInterest: Double,
    averageRate: Double,
    activeCount: Int,
    hideBalance: Boolean,
    onToggleHide: () -> Unit
) {
    val formatter = remember { DecimalFormat("#,###") }

    val animatedProgress by animateFloatAsState(
        targetValue = totalProgress.coerceIn(0f, 1f),
        animationSpec = tween(900, easing = EaseInOutQuart),
        label = "totalProgress"
    )
    val animatedPercentage by animateIntAsState(
        targetValue = (animatedProgress * 100).toInt(),
        animationSpec = tween(800),
        label = "percentage"
    )

    val cardBg = Color(0xFF0E1419)
    val cardBorder = Color.White.copy(alpha = 0.09f)
    val emeraldAccent = Color(0xFF10B981)

    // Real-time live interest ticker (ticks every second while active)
    var liveTickSeconds by remember(accruedInterest, dailyInterest) { mutableLongStateOf(0L) }
    LaunchedEffect(accruedInterest, dailyInterest, hideBalance) {
        if (dailyInterest > 0 && !hideBalance) {
            while (true) {
                kotlinx.coroutines.delay(1000L)
                liveTickSeconds += 1L
            }
        }
    }
    val secondsToday = remember(liveTickSeconds) {
        java.time.LocalTime.now().toSecondOfDay().toDouble()
    }
    val liveAccruedInterest = remember(accruedInterest, dailyInterest, secondsToday) {
        if (dailyInterest <= 0.0) accruedInterest
        else accruedInterest + (dailyInterest * (secondsToday / 86400.0))
    }
    val livePulseAlpha = if (liveTickSeconds % 2L == 0L) 1f else 0.35f
    val animatedPulseAlpha by animateFloatAsState(
        targetValue = if (dailyInterest > 0) livePulseAlpha else 1f,
        animationSpec = tween(700),
        label = "liveDotPulse"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            emeraldAccent.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(920f, 60f),
                        radius = 680f
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(emeraldAccent.copy(alpha = animatedPulseAlpha), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TỔNG TÀI SẢN · $activeCount SỔ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }

                    IconButton(
                        onClick = onToggleHide,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (hideBalance) SolarIcons.EyeClosed else SolarIcons.Eye,
                            contentDescription = "Ẩn/Hiện số dư",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (hideBalance) "•••••••• đ" else "${formatter.format(totalBalance)} đ",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Accrued (Live) + Expected interest row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = emeraldAccent.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                SolarIcons.TrendingUp,
                                contentDescription = null,
                                tint = emeraldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (hideBalance) "+•••••• lãi dự kiến" else "+${formatCompactVnd(expectedInterest)} dự kiến",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = emeraldAccent
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.08f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (dailyInterest > 0 && !hideBalance) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(emeraldAccent.copy(alpha = animatedPulseAlpha), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = if (hideBalance) "Đã sinh: ••••" else "Live: +${formatter.format(liveAccruedInterest)} đ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tiến độ kỳ hạn chung",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.55f)
                    )
                    Text(
                        text = "$animatedPercentage%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(7.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(emeraldAccent)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3-column metrics strip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Lãi / ngày",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.52f)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (hideBalance) "••••" else "+${formatCompactVnd(dailyInterest)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = emeraldAccent,
                                maxLines = 1
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(Color.White.copy(alpha = 0.1f))
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Lãi / tháng",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.52f)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (hideBalance) "••••" else "+${formatCompactVnd(monthlyInterest)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(Color.White.copy(alpha = 0.1f))
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Lãi suất TB",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.52f)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = String.format(Locale.getDefault(), "%.2f%%", averageRate),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA7F3D0),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BankDistributionSection(
    distribution: Map<String, BankDistributionInfo>,
    hideBalance: Boolean = false
) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val distributionList = remember(distribution) {
        distribution.entries.sortedByDescending { it.value.amount }
    }

    LaunchedEffect(distributionList.size) {
        if (selectedIndex >= distributionList.size) {
            selectedIndex = if (distributionList.isNotEmpty()) 0 else -1
        }
    }

    val formatter = remember { DecimalFormat("#,###") }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Column {
        Text(
            text = "Phân bổ ngân hàng",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .pointerInput(distributionList) {
                            detectTapGestures { offset ->
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val x = offset.x - center.x
                                val y = offset.y - center.y
                                val radius = sqrt(x.pow(2) + y.pow(2))
                                val minDim = size.width.coerceAtMost(size.height)
                                if (radius >= (minDim / 4f) && radius <= (minDim / 2f)) {
                                    var angle = Math.toDegrees(atan2(y.toDouble(), x.toDouble())).toFloat()
                                    if (angle < 0) angle += 360f
                                    val currentAngle = (angle + 90f) % 360f
                                    var startAngle = 0f
                                    distributionList.forEachIndexed { index, entry ->
                                        val sweepAngle = (entry.value.percentage.toFloat() / 100f) * 360f
                                        if (currentAngle in startAngle..(startAngle + sweepAngle)) {
                                            selectedIndex = index
                                            return@detectTapGestures
                                        }
                                        startAngle += sweepAngle
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        var startAngle = -90f
                        distributionList.forEachIndexed { index, entry ->
                            val sweepAngle = (entry.value.percentage.toFloat() / 100f) * 360f
                            val isSelected = selectedIndex == index
                            val bankColor = getBankColor(entry.key, isDark)
                            val strokeWidth = if (isSelected) 22.dp.toPx() else 16.dp.toPx()
                            val gapAngle = if (distributionList.size > 1) 3f else 0f

                            if (sweepAngle > gapAngle) {
                                drawArc(
                                    color = if (isSelected) bankColor else bankColor.copy(alpha = 0.35f),
                                    startAngle = startAngle + (gapAngle / 2f),
                                    sweepAngle = sweepAngle - gapAngle,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                            }
                            startAngle += sweepAngle
                        }
                    }

                    if (selectedIndex in distributionList.indices) {
                        val entry = distributionList[selectedIndex]
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = entry.key,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${entry.value.percentage.toInt()}%",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${entry.value.accountCount} sổ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    distributionList.forEachIndexed { index, entry ->
                        val isSelected = index == selectedIndex
                        val bankColor = getBankColor(entry.key, isDark)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                    else Color.Transparent
                                )
                                .clickable { selectedIndex = index }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(bankColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.key,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${entry.value.accountCount} sổ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (hideBalance) "•••••• đ" else "${formatter.format(entry.value.amount)} đ",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${entry.value.percentage.toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.widthIn(min = 34.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private val SharedVndFormatter: java.lang.ThreadLocal<DecimalFormat> =
    java.lang.ThreadLocal.withInitial { DecimalFormat("#,###") }
private val SharedShortDateFormatter: java.time.format.DateTimeFormatter =
    java.time.format.DateTimeFormatter.ofPattern("dd/MM/yy")

@Composable
private fun LiveInterestTickerPill(
    accruedInterest: Double,
    dailyInterest: Double,
    hideBalance: Boolean,
    emeraldGlow: Color
) {
    var liveTickSeconds by remember(accruedInterest, dailyInterest) { mutableLongStateOf(0L) }
    LaunchedEffect(accruedInterest, dailyInterest, hideBalance) {
        if (dailyInterest > 0 && !hideBalance) {
            while (true) {
                kotlinx.coroutines.delay(1000L)
                liveTickSeconds += 1L
            }
        }
    }
    val secondsToday = remember(liveTickSeconds) {
        java.time.LocalTime.now().toSecondOfDay().toDouble()
    }
    val liveAccrued = remember(accruedInterest, dailyInterest, secondsToday) {
        if (dailyInterest <= 0.0) accruedInterest
        else accruedInterest + (dailyInterest * (secondsToday / 86400.0))
    }
    val haloAlpha by animateFloatAsState(
        targetValue = if (dailyInterest > 0 && liveTickSeconds % 2L == 1L) 0.14f else 0.36f,
        animationSpec = tween(700),
        label = "tickerHalo"
    )
    val formattedLive = remember(liveAccrued) {
        SharedVndFormatter.get()?.format(liveAccrued) ?: liveAccrued.toLong().toString()
    }

    Surface(
        shape = CircleShape,
        color = Color(0xFF10B981).copy(alpha = 0.14f),
        border = BorderStroke(1.dp, emeraldGlow.copy(alpha = 0.34f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Glowing emerald pulse dot
            Box(
                modifier = Modifier.size(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(emeraldGlow.copy(alpha = haloAlpha), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(emeraldGlow, CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (hideBalance) {
                Text(
                    text = "+•••••• đ",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            } else {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = emeraldGlow
                )
                RollingOdometerText(
                    text = formattedLive,
                    color = Color.White
                )
                Text(
                    text = " đ",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.85f)
                )

                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(12.dp)
                        .background(Color.White.copy(alpha = 0.22f))
                )
                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "+${formatCompactVnd(dailyInterest)}/ngày",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6EE7B7)
                )
            }
        }
    }
}

@Composable
private fun RollingOdometerText(
    text: String,
    color: Color
) {
    val digitStyle = MaterialTheme.typography.labelLarge.copy(
        fontWeight = FontWeight.Bold,
        color = color,
        fontFeatureSettings = "tnum"
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        text.forEachIndexed { index, ch ->
            val keyFromRight = text.length - index
            key(keyFromRight) {
                if (ch.isDigit()) {
                    AnimatedContent(
                        targetState = ch,
                        transitionSpec = {
                            (slideInVertically(tween(340, easing = FastOutSlowInEasing)) { height -> height } +
                                fadeIn(tween(220)))
                                .togetherWith(
                                    slideOutVertically(tween(340, easing = FastOutSlowInEasing)) { height -> -height } +
                                        fadeOut(tween(180))
                                )
                        },
                        label = "digitRoll_$keyFromRight"
                    ) { digit ->
                        Text(
                            text = digit.toString(),
                            style = digitStyle
                        )
                    }
                } else {
                    Text(
                        text = ch.toString(),
                        style = digitStyle
                    )
                }
            }
        }
    }
}

@Composable
fun SavingGoalItem(data: SavingAccountWithBank, onClick: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val account = data.account
    val bank = data.bank

    val computed = remember(
        account.depositDate,
        account.maturityDate,
        account.isSettled,
        account.principalAmount,
        account.expectedInterest
    ) {
        val progress = DateUtils.calculateDayProgress(account.depositDate, account.maturityDate)
        val remainingDays = DateUtils.remainingDaysUntil(account.maturityDate).coerceAtLeast(0L)
        val isMatured = remainingDays <= 0L && !account.isSettled
        val fmt = SharedVndFormatter.get()
        val principalStr = "${fmt?.format(account.principalAmount) ?: account.principalAmount.toLong()} đ"
        val interestStr = "+${fmt?.format(account.expectedInterest) ?: account.expectedInterest.toLong()} đ lãi dự kiến"
        val depositStr = DateUtils.toLocalDate(account.depositDate).format(SharedShortDateFormatter)
        val maturityStr = DateUtils.toLocalDate(account.maturityDate).format(SharedShortDateFormatter)
        AccountCardComputed(
            progress = progress,
            remainingDays = remainingDays,
            isMatured = isMatured,
            principalText = principalStr,
            interestText = interestStr,
            dateRangeText = "$depositStr → $maturityStr"
        )
    }

    val bankColor = remember(bank.shortName, computed.isMatured, isDark) {
        if (computed.isMatured) Error else getBankColor(bank.shortName, isDark)
    }
    val cardGradient = remember(bankColor, isDark) {
        Brush.linearGradient(
            colors = listOf(
                bankColor.copy(alpha = if (isDark) 0.11f else 0.055f),
                Color.Transparent
            ),
            start = Offset(0f, 0f),
            end = Offset(620f, 340f)
        )
    }
    val logoRequest = remember(bank.logoUrl, context) {
        bank.logoUrl?.takeIf { it.isNotBlank() }?.let { url ->
            coil.request.ImageRequest.Builder(context)
                .data(url)
                .size(128)
                .crossfade(false)
                .build()
        }
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (computed.isMatured) MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
            else bankColor.copy(alpha = if (isDark) 0.24f else 0.16f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardGradient)
        ) {
            // Downsampled Transparent Bank Logo Watermark Background (128px cached bitmap)
            if (logoRequest != null) {
                AsyncImage(
                    model = logoRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    alpha = if (isDark) 0.10f else 0.08f,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(124.dp)
                        .offset(x = 16.dp, y = 14.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = RoundedCornerShape(11.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, bankColor.copy(alpha = 0.2f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AsyncImage(
                                    model = logoRequest,
                                    contentDescription = bank.shortName,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = bank.shortName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = bankColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "${account.interestRate}% · ${account.termMonths}T",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = bankColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (account.ownerName.isNotEmpty() || account.accountNumber.isNotEmpty()) {
                                val meta = remember(account.ownerName, account.accountNumber) {
                                    listOf(account.ownerName, account.accountNumber)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · ")
                                }
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    val (badgeText, badgeBg, badgeFg) = when {
                        account.isSettled -> Triple("Đã tất toán", Success.copy(alpha = 0.14f), Success)
                        computed.isMatured -> Triple("Đã đáo hạn", Error.copy(alpha = 0.14f), Error)
                        computed.remainingDays <= 7 -> Triple("Còn ${computed.remainingDays} ngày", Error.copy(alpha = 0.12f), Error)
                        computed.remainingDays < 30 -> Triple("Còn ${computed.remainingDays} ngày", Warning.copy(alpha = 0.15f), Warning)
                        else -> Triple("Còn ${computed.remainingDays} ngày", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Surface(
                        shape = CircleShape,
                        color = badgeBg
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = computed.principalText,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = computed.interestText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = computed.dateRangeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (computed.isMatured || account.isSettled) 1f else computed.progress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(bankColor)
                    )
                }
            }
        }
    }
}

private data class AccountCardComputed(
    val progress: Float,
    val remainingDays: Long,
    val isMatured: Boolean,
    val principalText: String,
    val interestText: String,
    val dateRangeText: String
)

private fun formatCompactVnd(amount: Double): String {
    return when {
        amount >= 1_000_000_000 -> String.format(Locale("vi", "VN"), "%.2f tỷ", amount / 1_000_000_000.0)
        amount >= 1_000_000 -> String.format(Locale("vi", "VN"), "%.1f tr", amount / 1_000_000.0)
        amount >= 1_000 -> String.format(Locale("vi", "VN"), "%.0f k", amount / 1_000.0)
        else -> "${amount.toLong()} đ"
    }
}

private fun getBankColor(shortName: String, isDark: Boolean = false): Color {
    val color = when (shortName.uppercase()) {
        "VCB", "VIETCOMBANK" -> Color(0xFF059669)
        "TCB", "TECHCOMBANK" -> Color(0xFFDC2626)
        "BIDV" -> Color(0xFF1D4ED8)
        "CTG", "VIETINBANK" -> Color(0xFF2563EB)
        "MB", "MBBANK" -> Color(0xFF1E40AF)
        "ACB" -> Color(0xFF0284C7)
        "VPB", "VPBANK" -> Color(0xFF16A34A)
        "VIB" -> Color(0xFFEA580C)
        "TPB", "TPBANK" -> Color(0xFF7C3AED)
        "STB", "SACOMBANK" -> Color(0xFF0369A1)
        "MOMO" -> Color(0xFFDB2777)
        "ZALOPAY" -> Color(0xFF0EA5E9)
        "CAKE" -> Color(0xFFD97706)
        "TIMO" -> Color(0xFF7C3AED)
        "LPB", "LPBANK" -> Color(0xFFD97706)
        "SHB" -> Color(0xFFEA580C)
        "HDB", "HDBANK" -> Color(0xFFE11D48)
        "OCB" -> Color(0xFF0D9488)
        "MSB" -> Color(0xFFF97316)
        "SEABANK" -> Color(0xFFB91C1C)
        "EXIMBANK", "EIB" -> Color(0xFF0284C7)
        else -> BrandGreen
    }
    return if (isDark) color.copy(
        red = (color.red + 0.15f).coerceAtMost(1f),
        green = (color.green + 0.15f).coerceAtMost(1f),
        blue = (color.blue + 0.15f).coerceAtMost(1f)
    ) else color
}
