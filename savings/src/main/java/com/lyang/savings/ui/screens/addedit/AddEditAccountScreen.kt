package com.lyang.savings.ui.screens.addedit

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.lyang.savings.data.local.entity.RenewalOption
import com.lyang.savings.ui.components.SolarIcons
import com.lyang.savings.ui.theme.Error
import com.lyang.savings.ui.theme.Success
import com.lyang.savings.utils.CurrencyVisualTransformation
import com.lyang.savings.utils.DateUtils
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAccountScreen(
    viewModel: AddEditAccountViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onNavigateToBankList: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN")) }
    val formatter = remember { DecimalFormat("#,###") }
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showDatePicker by remember { mutableStateOf(false) }
    var showSettleDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isNavigatingBack by remember { mutableStateOf(false) }

    val isNewAccount = viewModel.accountId == null || viewModel.accountId == "-1"

    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onEvent(AddEditEvent.ResetToast)
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved && !isNavigatingBack) {
            isNavigatingBack = true
            kotlinx.coroutines.delay(600.milliseconds)
            onBackClick()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.depositDate,
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        viewModel.onEvent(AddEditEvent.DepositDateChanged(it))
                    }
                    showDatePicker = false
                }) {
                    Text("Xác nhận", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Hủy", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showSettleDialog) {
        val principal = uiState.principalAmount.toDoubleOrNull() ?: 0.0
        val payout = principal + uiState.expectedInterest
        AlertDialog(
            onDismissRequest = { showSettleDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Success.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(SolarIcons.CheckCircle, contentDescription = null, tint = Success, modifier = Modifier.size(26.dp))
                }
            },
            title = { Text("Xác nhận tất toán sổ?", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) },
            text = {
                Text(
                    "Sổ tại ${uiState.selectedBankName} sẽ được đánh dấu đã tất toán (tổng nhận dự kiến ${formatter.format(payout)} đ) và trừ khỏi tổng tài sản đang gửi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSettleDialog = false
                        viewModel.onEvent(AddEditEvent.SettleAccount)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tất toán ngay", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettleDialog = false }) { Text("Hủy") }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Error.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(SolarIcons.Trash, contentDescription = null, tint = Error, modifier = Modifier.size(26.dp))
                }
            },
            title = { Text("Xóa sổ tiết kiệm?", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) },
            text = {
                Text(
                    "Hành động này sẽ xóa vĩnh viễn sổ tại ${uiState.selectedBankName} và không thể hoàn tác.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.onEvent(AddEditEvent.DeleteAccount)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Xóa sổ", fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Hủy") }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
            ) { data ->
                MinimalSnackbar(data)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = 36.dp,
                    start = 20.dp,
                    end = 20.dp
                )
        ) {
            // Minimal Header
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = onBackClick,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(42.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = if (isNewAccount) "Thêm sổ mới" else "Chi tiết & chỉnh sửa",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Settled Banner if already settled
            if (!isNewAccount && uiState.isSettled) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Success.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, Success.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(SolarIcons.CheckCircle, contentDescription = null, tint = Success, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Sổ tiết kiệm này đã được tất toán",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Success
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Live Smart Profit Summary Card at top when editing or once calculated
            if (uiState.expectedInterest > 0) {
                val principal = uiState.principalAmount.toDoubleOrNull() ?: 0.0
                val rate = uiState.interestRate.toDoubleOrNull() ?: 0.0
                val totalPayout = principal + uiState.expectedInterest
                val dailyEarn = (principal * (rate / 100.0)) / 365.0
                val monthlyEarn = (principal * (rate / 100.0)) / 12.0
                val remainingDays = DateUtils.remainingDaysUntil(uiState.maturityDate)
                val dayProgress = DateUtils.calculateDayProgress(uiState.depositDate, uiState.maturityDate)
                val accruedSoFar = uiState.expectedInterest * dayProgress

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF0E1419),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(SolarIcons.TrendingUp, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "TỔNG NHẬN KHI ĐÁO HẠN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = when {
                                        uiState.isSettled -> "Đã tất toán"
                                        remainingDays <= 0 -> "Đã đáo hạn"
                                        else -> "Còn $remainingDays ngày"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF10B981),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "${formatter.format(totalPayout)} đ",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Lãi dự kiến: +${formatter.format(uiState.expectedInterest)} đ · Đáo hạn ${sdf.format(Date(uiState.maturityDate))}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF10B981)
                        )

                        if (!isNewAccount) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Lãi đã sinh: +${formatter.format(accruedSoFar)} đ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.65f)
                                )
                                Text(
                                    text = "${(dayProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(dayProgress)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Lãi / ngày", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.55f))
                                    Text("+${formatter.format(dailyEarn)} đ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                }
                                Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.1f)))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Lãi / tháng", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.55f))
                                    Text("+${formatter.format(monthlyEarn)} đ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Bank Selector Card
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Ngân hàng")
                    Surface(
                        onClick = onNavigateToBankList,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.selectedBankId != null && !uiState.selectedBankLogo.isNullOrEmpty()) {
                                    AsyncImage(
                                        model = uiState.selectedBankLogo,
                                        contentDescription = uiState.selectedBankName,
                                        modifier = Modifier.size(28.dp)
                                    )
                                } else {
                                    Icon(
                                        SolarIcons.Bank,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiState.selectedBankId != null) uiState.selectedBankName else "Chọn ngân hàng",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (uiState.selectedBankId != null) FontWeight.Bold else FontWeight.Medium,
                                    color = if (uiState.selectedBankId != null) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (uiState.selectedBankId == null) {
                                    Text(
                                        text = "Chạm để chọn từ danh sách",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                MinimalInputField(
                    value = uiState.ownerName,
                    onValueChange = { viewModel.onEvent(AddEditEvent.OwnerNameChanged(it)) },
                    label = "Người đứng tên",
                    placeholder = "Nhập tên chủ sổ (tuỳ chọn)"
                )

                // Principal Amount + Smart Quick-Add Chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MinimalInputField(
                        value = uiState.principalAmount,
                        onValueChange = { newValue ->
                            viewModel.onEvent(AddEditEvent.PrincipalChanged(newValue))
                        },
                        label = "Số tiền gửi",
                        placeholder = "0",
                        suffix = "đ",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isCurrency = true
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(
                            "+10tr" to 10_000_000L,
                            "+50tr" to 50_000_000L,
                            "+100tr" to 100_000_000L,
                            "+500tr" to 500_000_000L
                        )
                        presets.forEach { (label, delta) ->
                            QuickPresetChip(label = label) {
                                val current = uiState.principalAmount.toLongOrNull() ?: 0L
                                viewModel.onEvent(AddEditEvent.PrincipalChanged((current + delta).toString()))
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        MinimalInputField(
                            value = uiState.interestRate,
                            onValueChange = { viewModel.onEvent(AddEditEvent.InterestRateChanged(it)) },
                            label = "Lãi suất",
                            placeholder = "6.5",
                            suffix = "%/năm",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        MinimalInputField(
                            value = uiState.termMonths,
                            onValueChange = { viewModel.onEvent(AddEditEvent.TermChanged(it)) },
                            label = "Kỳ hạn",
                            placeholder = "6",
                            suffix = "tháng",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                }

                // 1-Tap Term Presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 3, 6, 9, 12, 18, 24).forEach { months ->
                        val selected = uiState.termMonths == months.toString()
                        QuickPresetChip(
                            label = "${months}T",
                            selected = selected
                        ) {
                            viewModel.onEvent(AddEditEvent.TermChanged(months.toString()))
                        }
                    }
                }

                // Deposit Date Picker
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Ngày gửi")
                    Surface(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = sdf.format(Date(uiState.depositDate)),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if ((uiState.termMonths.toIntOrNull() ?: 0) > 0) {
                                    Text(
                                        text = "Đáo hạn: ${sdf.format(Date(uiState.maturityDate))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Icon(
                                SolarIcons.Calendar,
                                contentDescription = "Chọn ngày",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                // Renewal Options (Segmented Pill)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Phương thức tái tục")
                    val options = listOf(
                        RenewalOption.PRINCIPAL_AND_INTEREST to "Gốc + Lãi",
                        RenewalOption.PRINCIPAL_ONLY to "Chỉ Gốc",
                        RenewalOption.NONE to "Tất toán"
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            options.forEach { (option, label) ->
                                val isSelected = uiState.renewalOption == option
                                Surface(
                                    onClick = { viewModel.onEvent(AddEditEvent.RenewalOptionChanged(option)) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                    border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Primary Save Button
                Button(
                    onClick = { viewModel.onEvent(AddEditEvent.SaveAccount) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = (uiState.selectedBankId != null) && uiState.principalAmount.isNotEmpty() && !uiState.isLoading
                ) {
                    AnimatedContent(targetState = uiState.isLoading, label = "SaveLoading") { loading ->
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (isNewAccount) "Lưu sổ tiết kiệm" else "Cập nhật thay đổi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (!isNewAccount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!uiState.isSettled) {
                            Surface(
                                onClick = { if (!uiState.isLoading) showSettleDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = Success.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, Success.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(SolarIcons.CheckCircle, contentDescription = null, tint = Success, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Tất toán", color = Success, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Surface(
                            onClick = { if (!uiState.isLoading) showDeleteDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = Error.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Error.copy(alpha = 0.25f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(SolarIcons.Trash, contentDescription = null, tint = Error, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Xóa sổ", color = Error, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPresetChip(
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun MinimalSnackbar(snackbarData: SnackbarData) {
    val isError = snackbarData.visuals.message.contains("Lỗi", ignoreCase = true)
    val bgColor = if (isError) Error else MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        color = bgColor
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp)
        ) {
            Icon(
                imageVector = if (isError) SolarIcons.DangerCircle else SolarIcons.CheckCircle,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = snackbarData.visuals.message,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun MinimalInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    suffix: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isCurrency: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel(label)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            TextField(
                value = value,
                onValueChange = { input ->
                    val cleaned = if (isCurrency) input.filter { it.isDigit() } else input
                    onValueChange(cleaned)
                },
                placeholder = {
                    Text(
                        placeholder,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                },
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                suffix = suffix?.let {
                    {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                keyboardOptions = keyboardOptions,
                visualTransformation = if (isCurrency) CurrencyVisualTransformation() else VisualTransformation.None,
                singleLine = true
            )
        }
    }
}
