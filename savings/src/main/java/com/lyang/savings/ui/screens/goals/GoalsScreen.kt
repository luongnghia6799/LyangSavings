package com.lyang.savings.ui.screens.goals

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import com.lyang.savings.data.local.entity.SavingGoal
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import coil.compose.AsyncImage
import com.lyang.savings.data.local.entity.SavingAccountWithBank
import com.lyang.savings.ui.components.CelebrationConfettiOverlay
import com.lyang.savings.ui.components.SolarIcons
import com.lyang.savings.ui.theme.BrandGreen
import com.lyang.savings.ui.theme.Success
import java.text.DecimalFormat
import kotlin.math.ceil

@Composable
fun GoalsScreen(
    viewModel: GoalsViewModel = hiltViewModel(),
) {
    val goalsWithAccounts by viewModel.goalsWithAccounts.collectAsState()
    val activeAccounts by viewModel.activeAccounts.collectAsState()
    val celebrationGoalTitle by viewModel.celebrationGoalTitle.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedGoalForContribute by remember { mutableStateOf<GoalWithLinkedAccounts?>(null) }
    var selectedGoalIdForLinking by remember { mutableStateOf<String?>(null) }

    val selectedGoalForLinking = remember(goalsWithAccounts, selectedGoalIdForLinking) {
        goalsWithAccounts.find { it.goal.id == selectedGoalIdForLinking }
    }

    if (showAddDialog) {
        AddGoalDialog(
            onDismiss = { showAddDialog = false }
        ) { title, target, monthly ->
            val colorHex = "#" + Integer.toHexString(BrandGreen.toArgb() and 0x00ffffff).padStart(6, '0')
            viewModel.onAddGoal(title, target, colorHex, monthly)
            showAddDialog = false
        }
    }

    if (selectedGoalForContribute != null) {
        ContributeDialog(
            goalName = selectedGoalForContribute?.goal?.title ?: "",
            onDismiss = { selectedGoalForContribute = null },
            onConfirm = { amount ->
                selectedGoalForContribute?.let { viewModel.onContribute(it, amount) }
                selectedGoalForContribute = null
            }
        )
    }

    if (selectedGoalForLinking != null) {
        LinkAccountsDialog(
            item = selectedGoalForLinking,
            activeAccounts = activeAccounts,
            onToggle = { acc -> viewModel.onToggleLinkAccount(selectedGoalForLinking, acc) },
            onDismiss = { selectedGoalIdForLinking = null }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        com.lyang.savings.ui.components.ThemedPageBackdrop(
            theme = com.lyang.savings.ui.components.PageBackdropTheme.GOALS
        )
        Scaffold(
            containerColor = Color.Transparent
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = 104.dp
                )
            ) {
                item {
                    val totalSaved = goalsWithAccounts.sumOf { it.totalEffectiveAmount }
                    val totalTarget = goalsWithAccounts.sumOf { it.goal.targetAmount }
                    val overallPct = if (totalTarget > 0) ((totalSaved / totalTarget) * 100).toInt().coerceIn(0, 100) else 0
                    val summaryFormatter = remember { DecimalFormat("#,###") }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (goalsWithAccounts.isEmpty()) "Chưa có mục tiêu"
                                        else "${goalsWithAccounts.size} mục tiêu · $overallPct% tổng tiến độ",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (goalsWithAccounts.isEmpty()) "Tạo mục tiêu & gắn sổ để theo dõi tự động"
                                        else "${summaryFormatter.format(totalSaved)} / ${summaryFormatter.format(totalTarget)} đ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    SolarIcons.AddCircle,
                                    contentDescription = "Thêm mục tiêu",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (goalsWithAccounts.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        SolarIcons.Target,
                                        contentDescription = null,
                                        modifier = Modifier.size(36.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(18.dp))
                                Text(
                                    "Chưa có mục tiêu nào",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Đặt mục tiêu tiết kiệm & liên kết sổ để theo dõi tự động",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = { showAddDialog = true },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(46.dp)
                                ) {
                                    Icon(SolarIcons.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Tạo mục tiêu đầu tiên", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                } else {
                    items(
                        count = goalsWithAccounts.size,
                        key = { index -> goalsWithAccounts[index].goal.id },
                        contentType = { "goal_card" }
                    ) { index ->
                        val item = goalsWithAccounts[index]
                        GoalMinimalCard(
                            item = item,
                            hasActiveAccounts = activeAccounts.isNotEmpty(),
                            onDelete = { viewModel.onDeleteGoal(item.goal) },
                            onContribute = { selectedGoalForContribute = item },
                            onLinkAccounts = { selectedGoalIdForLinking = item.goal.id }
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }
            }
        }

        CelebrationConfettiOverlay(
            trigger = celebrationGoalTitle != null,
            onFinished = { viewModel.dismissCelebration() },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun GoalMinimalCard(
    item: GoalWithLinkedAccounts,
    hasActiveAccounts: Boolean,
    onDelete: () -> Unit,
    onContribute: () -> Unit,
    onLinkAccounts: () -> Unit
) {
    val goal = item.goal
    val effectiveAmount = item.totalEffectiveAmount
    val formatter = remember { DecimalFormat("#,###") }
    val rawProgress = if (goal.targetAmount > 0) (effectiveAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
    val progress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "goalProgress"
    )
    val animatedPercentage by animateIntAsState(
        targetValue = (progress * 100).toInt(),
        animationSpec = tween(800),
        label = "goalPercent"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val accent = remember(goal.colorHex, primaryColor) {
        try {
            val parsed = Color(goal.colorHex.toColorInt())
            if (parsed == Color(0xFFFC6B44)) primaryColor else parsed
        } catch (_: Exception) {
            primaryColor
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(accent.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SolarIcons.Target,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatter.format(effectiveAmount)} / ${formatter.format(goal.targetAmount)} đ",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = SolarIcons.Trash,
                        contentDescription = "Xóa mục tiêu",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Linked accounts summary pill
            if (item.linkedAccounts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = onLinkAccounts,
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val bankSummary = item.linkedAccounts
                            .map { it.bank.shortName }
                            .distinct()
                            .take(3)
                            .joinToString(", ")
                        Text(
                            text = "${item.linkedAccounts.size} sổ ($bankSummary) · +${formatter.format(item.linkedAccruedInterest)} đ lãi",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(accent)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "$animatedPercentage%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }

            if (goal.monthlyContribution > 0 && progress < 1f) {
                val remainingAmount = (goal.targetAmount - effectiveAmount).coerceAtLeast(0.0)
                val months = ceil(remainingAmount / goal.monthlyContribution).toInt()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Dự kiến hoàn thành sau $months tháng",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val remaining = (goal.targetAmount - effectiveAmount).coerceAtLeast(0.0)
            if (remaining > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (hasActiveAccounts) {
                        OutlinedButton(
                            onClick = onLinkAccounts,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (item.linkedAccounts.isEmpty()) "Gắn sổ" else "Sổ (${item.linkedAccounts.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onContribute,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = accent.copy(alpha = 0.12f),
                            contentColor = accent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Icon(SolarIcons.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tích lũy thêm", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                Surface(
                    color = Success.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    ) {
                        Icon(SolarIcons.CheckCircle, contentDescription = null, tint = Success, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Đã hoàn thành mục tiêu",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Success
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkAccountsDialog(
    item: GoalWithLinkedAccounts,
    activeAccounts: List<SavingAccountWithBank>,
    onToggle: (SavingAccountWithBank) -> Unit,
    onDismiss: () -> Unit
) {
    val formatter = remember { DecimalFormat("#,###") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text("Liên kết sổ tiết kiệm", fontWeight = FontWeight.Bold)
                Text(
                    text = "Chọn sổ để tự cộng gốc & lãi vào \"${item.goal.title}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (activeAccounts.isEmpty()) {
                    Text(
                        "Bạn chưa có sổ tiết kiệm nào đang gửi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    activeAccounts.forEach { acc ->
                        val isLinkedHere = acc.account.goalId == item.goal.id
                        val isLinkedElsewhere = acc.account.goalId != null && !isLinkedHere
                        Surface(
                            onClick = { onToggle(acc) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isLinkedHere) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                1.dp,
                                if (isLinkedHere) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                else Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isLinkedHere,
                                    onCheckedChange = { onToggle(acc) }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                if (!acc.bank.logoUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = acc.bank.logoUrl,
                                        contentDescription = acc.bank.shortName,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${acc.bank.shortName} · ${acc.account.termMonths}T (${acc.account.interestRate}%)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatter.format(acc.account.principalAmount)} đ" +
                                            if (isLinkedElsewhere) " · Đang gắn mục tiêu khác" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                Text("Xong", fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun ContributeDialog(goalName: String, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tích lũy cho $goalName", fontWeight = FontWeight.Bold) },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        text = {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Số tiền tích lũy (VNĐ)") },
                placeholder = { Text("Ví dụ: 500000") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val contribution = amount.toDoubleOrNull() ?: 0.0
                    if (contribution > 0) onConfirm(contribution)
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Xác nhận", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}

@Composable
fun AddGoalDialog(onDismiss: () -> Unit, onConfirm: (String, Double, Double) -> Unit) {
    var title by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var monthly by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tạo mục tiêu mới", fontWeight = FontWeight.Bold) },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên mục tiêu") },
                    placeholder = { Text("Mua nhà, quỹ dự phòng...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("Số tiền cần đạt (VNĐ)") },
                    placeholder = { Text("Ví dụ: 50000000") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = monthly,
                    onValueChange = { monthly = it },
                    label = { Text("Đóng góp hàng tháng (tuỳ chọn)") },
                    placeholder = { Text("Ví dụ: 2000000") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotEmpty() && target.isNotEmpty()) {
                        onConfirm(
                            title,
                            target.toDoubleOrNull() ?: 0.0,
                            monthly.toDoubleOrNull() ?: 0.0
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Tạo mục tiêu", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}
