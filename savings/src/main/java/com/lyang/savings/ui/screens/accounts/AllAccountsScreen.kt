package com.lyang.savings.ui.screens.accounts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.lyang.savings.data.local.entity.SavingAccountWithBank
import com.lyang.savings.ui.components.SolarIcons
import com.lyang.savings.ui.screens.dashboard.DashboardViewModel
import com.lyang.savings.ui.screens.dashboard.SavingGoalItem
import com.lyang.savings.ui.theme.BrandGreen
import com.lyang.savings.ui.theme.Error
import com.lyang.savings.ui.theme.Success
import com.lyang.savings.utils.DateUtils
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

enum class ViewMode { CARD, LIST }
enum class AccountStatusFilter(val label: String) {
    ALL("Tất cả"),
    ACTIVE("Đang gửi"),
    MATURED("Đến hạn"),
    SETTLED("Đã tất toán")
}
private enum class FilterSheetType { NONE, STATUS, BANK, OWNER, MONTH }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllAccountsScreen(
    onAccountClick: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val accounts by viewModel.accounts.collectAsState()
    var viewMode by remember { mutableStateOf(ViewMode.CARD) }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf(AccountStatusFilter.ALL) }
    var selectedBank by remember { mutableStateOf<String?>(null) }
    var selectedOwner by remember { mutableStateOf<String?>(null) }
    var selectedMonth by remember { mutableIntStateOf(-1) }
    var activeSheet by remember { mutableStateOf(FilterSheetType.NONE) }

    val uniqueBanks = remember(accounts) {
        accounts.asSequence().map { it.bank.shortName }.distinct().sorted().toList()
    }
    val uniqueOwners = remember(accounts) {
        accounts.asSequence().map { it.account.ownerName }.filter { it.isNotEmpty() }.distinct().sorted().toList()
    }

    val hasActiveFilter = statusFilter != AccountStatusFilter.ALL ||
        selectedBank != null || selectedOwner != null || selectedMonth != -1

    val filteredAccounts = remember(accounts, searchQuery, statusFilter, selectedBank, selectedOwner, selectedMonth) {
        accounts.filter { item ->
            val matchesSearch = item.bank.shortName.contains(searchQuery, ignoreCase = true) ||
                item.account.ownerName.contains(searchQuery, ignoreCase = true)

            val isMatured = DateUtils.isMatured(item.account.maturityDate) && !item.account.isSettled
            val matchesStatus = when (statusFilter) {
                AccountStatusFilter.ALL -> true
                AccountStatusFilter.ACTIVE -> !item.account.isSettled && !isMatured
                AccountStatusFilter.MATURED -> isMatured
                AccountStatusFilter.SETTLED -> item.account.isSettled
            }

            val matchesBank = selectedBank == null || item.bank.shortName == selectedBank
            val matchesOwner = selectedOwner == null || item.account.ownerName == selectedOwner
            val maturityMonth = DateUtils.toLocalDate(item.account.maturityDate).monthValue
            val matchesMonth = selectedMonth == -1 || maturityMonth == selectedMonth

            matchesSearch && matchesStatus && matchesBank && matchesOwner && matchesMonth
        }.sortedWith(
            compareBy<SavingAccountWithBank> { it.account.isSettled }
                .thenBy { DateUtils.startOfDayMillis(it.account.maturityDate) }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAccountClick("-1") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                modifier = Modifier.padding(bottom = 86.dp)
            ) {
                Icon(SolarIcons.AddCircle, contentDescription = "Thêm sổ", modifier = Modifier.size(24.dp))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 12.dp,
                bottom = 112.dp
            )
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Sổ tiết kiệm",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${filteredAccounts.size} sổ · xếp theo ngày đáo hạn gần nhất",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        onClick = { viewMode = if (viewMode == ViewMode.CARD) ViewMode.LIST else ViewMode.CARD },
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (viewMode == ViewMode.CARD) SolarIcons.ListView else SolarIcons.GridView,
                                contentDescription = "Đổi kiểu hiển thị",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Clean Search Bar
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Tìm ngân hàng, chủ sổ...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = MaterialTheme.colorScheme.primary
                        ),
                        leadingIcon = {
                            Icon(
                                SolarIcons.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        SolarIcons.CloseCircle,
                                        contentDescription = "Xóa",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Single Clean Filter Pill Row (opens neat bottom sheets)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterDropdownPill(
                        label = if (statusFilter == AccountStatusFilter.ALL) "Trạng thái" else statusFilter.label,
                        isActive = statusFilter != AccountStatusFilter.ALL,
                        isDanger = statusFilter == AccountStatusFilter.MATURED,
                        onClick = { activeSheet = FilterSheetType.STATUS }
                    )

                    FilterDropdownPill(
                        label = selectedBank ?: "Ngân hàng",
                        isActive = selectedBank != null,
                        onClick = { activeSheet = FilterSheetType.BANK }
                    )

                    if (uniqueOwners.isNotEmpty()) {
                        FilterDropdownPill(
                            label = selectedOwner ?: "Chủ sổ",
                            isActive = selectedOwner != null,
                            onClick = { activeSheet = FilterSheetType.OWNER }
                        )
                    }

                    FilterDropdownPill(
                        label = if (selectedMonth == -1) "Tháng đáo hạn" else "Tháng $selectedMonth",
                        isActive = selectedMonth != -1,
                        onClick = { activeSheet = FilterSheetType.MONTH }
                    )

                    if (hasActiveFilter) {
                        Surface(
                            onClick = {
                                statusFilter = AccountStatusFilter.ALL
                                selectedBank = null
                                selectedOwner = null
                                selectedMonth = -1
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    SolarIcons.CloseCircle,
                                    contentDescription = "Xóa lọc",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Xóa lọc",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (filteredAccounts.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                SolarIcons.Wallet,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Không có sổ tiết kiệm phù hợp",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Thử bỏ bộ lọc hoặc bấm nút + để thêm sổ mới",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredAccounts, key = { it.account.id }) { accountWithBank ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        AnimatedContent(
                            targetState = viewMode,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "ViewMode"
                        ) { mode ->
                            if (mode == ViewMode.CARD) {
                                SavingGoalItem(
                                    data = accountWithBank,
                                    onClick = { onAccountClick(accountWithBank.account.id) }
                                )
                            } else {
                                ListAccountItem(
                                    data = accountWithBank,
                                    onClick = { onAccountClick(accountWithBank.account.id) }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        // Clean Filter Bottom Sheets
        if (activeSheet != FilterSheetType.NONE) {
            ModalBottomSheet(
                onDismissRequest = { activeSheet = FilterSheetType.NONE },
                containerColor = MaterialTheme.colorScheme.surface,
                dragHandle = { BottomSheetDefaults.DragHandle() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 32.dp)
                ) {
                    when (activeSheet) {
                        FilterSheetType.STATUS -> {
                            SheetTitle("Lọc theo trạng thái")
                            AccountStatusFilter.entries.forEach { option ->
                                FilterOptionRow(
                                    label = option.label,
                                    selected = statusFilter == option,
                                    onClick = {
                                        statusFilter = option
                                        activeSheet = FilterSheetType.NONE
                                    }
                                )
                            }
                        }
                        FilterSheetType.BANK -> {
                            SheetTitle("Chọn ngân hàng")
                            FilterOptionRow(
                                label = "Tất cả ngân hàng",
                                selected = selectedBank == null,
                                onClick = {
                                    selectedBank = null
                                    activeSheet = FilterSheetType.NONE
                                }
                            )
                            uniqueBanks.forEach { bank ->
                                FilterOptionRow(
                                    label = bank,
                                    selected = selectedBank == bank,
                                    onClick = {
                                        selectedBank = bank
                                        activeSheet = FilterSheetType.NONE
                                    }
                                )
                            }
                        }
                        FilterSheetType.OWNER -> {
                            SheetTitle("Chọn chủ sổ")
                            FilterOptionRow(
                                label = "Tất cả chủ sổ",
                                selected = selectedOwner == null,
                                onClick = {
                                    selectedOwner = null
                                    activeSheet = FilterSheetType.NONE
                                }
                            )
                            uniqueOwners.forEach { owner ->
                                FilterOptionRow(
                                    label = owner,
                                    selected = selectedOwner == owner,
                                    onClick = {
                                        selectedOwner = owner
                                        activeSheet = FilterSheetType.NONE
                                    }
                                )
                            }
                        }
                        FilterSheetType.MONTH -> {
                            SheetTitle("Chọn tháng đáo hạn")
                            FilterOptionRow(
                                label = "Tất cả các tháng",
                                selected = selectedMonth == -1,
                                onClick = {
                                    selectedMonth = -1
                                    activeSheet = FilterSheetType.NONE
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                (1..12).chunked(3).forEach { rowMonths ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowMonths.forEach { month ->
                                            val isSelected = selectedMonth == month
                                            Surface(
                                                onClick = {
                                                    selectedMonth = month
                                                    activeSheet = FilterSheetType.NONE
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceVariant,
                                                border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Tháng $month",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                        else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        FilterSheetType.NONE -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterDropdownPill(
    label: String,
    isActive: Boolean,
    isDanger: Boolean = false,
    onClick: () -> Unit
) {
    val activeColor = if (isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) activeColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) activeColor.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isActive) activeColor else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = if (isActive) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SheetTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
private fun FilterOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            if (selected) {
                Icon(
                    SolarIcons.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ListAccountItem(
    data: SavingAccountWithBank,
    onClick: () -> Unit
) {
    val formatter = remember { DecimalFormat("#,###") }
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yy", Locale("vi", "VN")) }
    val isMatured = DateUtils.isMatured(data.account.maturityDate) && !data.account.isSettled
    val remainingDays = DateUtils.remainingDaysUntil(data.account.maturityDate).coerceAtLeast(0L)
    val isDark = isSystemInDarkTheme()
    val bankColor = remember(data.bank.shortName, isMatured, isDark) {
        if (isMatured) Error else getAccountBankColor(data.bank.shortName, isDark)
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isMatured) MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bankColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = data.bank.logoUrl,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = data.bank.shortName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isMatured) Error else MaterialTheme.colorScheme.onSurface
                    )
                    if (data.account.ownerName.isNotEmpty()) {
                        Text(
                            text = " · ${data.account.ownerName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = "${data.account.interestRate}% · Hạn ${dateFormatter.format(Date(data.account.maturityDate))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMatured) Error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${formatter.format(data.account.principalAmount)} đ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                when {
                    data.account.isSettled -> Text(
                        text = "Đã tất toán",
                        style = MaterialTheme.typography.labelSmall,
                        color = Success,
                        fontWeight = FontWeight.SemiBold
                    )
                    isMatured -> Text(
                        text = "Cần xử lý",
                        style = MaterialTheme.typography.labelSmall,
                        color = Error,
                        fontWeight = FontWeight.SemiBold
                    )
                    else -> Text(
                        text = "Còn $remainingDays ngày",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun getAccountBankColor(shortName: String, isDark: Boolean = false): Color {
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
        else -> BrandGreen
    }
    return if (isDark) color.copy(
        red = (color.red + 0.15f).coerceAtMost(1f),
        green = (color.green + 0.15f).coerceAtMost(1f),
        blue = (color.blue + 0.15f).coerceAtMost(1f)
    ) else color
}
