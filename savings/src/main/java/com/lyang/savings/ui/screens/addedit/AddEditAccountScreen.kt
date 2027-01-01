package com.lyang.savings.ui.screens.addedit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.lyang.savings.data.local.entity.RenewalOption
import com.lyang.savings.ui.components.CelebrationConfettiOverlay
import com.lyang.savings.ui.components.SolarIcons
import com.lyang.savings.ui.theme.BrandOrange
import com.lyang.savings.ui.theme.Error
import com.lyang.savings.ui.theme.Success
import com.lyang.savings.utils.CurrencyVisualTransformation
import com.lyang.savings.utils.DateUtils
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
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
    val availableGoals by viewModel.availableGoals.collectAsState()
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN")) }
    val formatter = remember { DecimalFormat("#,###") }
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showDatePicker by remember { mutableStateOf(false) }
    var showSettleDialog by remember { mutableStateOf(false) }
    var showRolloverDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showGoalPickerDialog by remember { mutableStateOf(false) }
    var showReceiptPreview by remember { mutableStateOf(false) }
    var showEarlyWithdrawSim by remember { mutableStateOf(false) }
    var nonTermRate by remember { mutableFloatStateOf(0.2f) }
    var isNavigatingBack by remember { mutableStateOf(false) }

    val receiptPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onEvent(AddEditEvent.ReceiptImageSelected(it.toString())) }
    }

    val isNewAccount = viewModel.accountId == null || viewModel.accountId == "-1"
    val selectedGoal = remember(availableGoals, uiState.selectedGoalId) {
        availableGoals.find { it.id == uiState.selectedGoalId }
    }

    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onEvent(AddEditEvent.ResetToast)
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved && !isNavigatingBack) {
            isNavigatingBack = true
            val delayMs = if (uiState.showCelebration) 1500 else 600
            kotlinx.coroutines.delay(delayMs.milliseconds)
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

    if (showRolloverDialog) {
        val currentPrincipal = uiState.principalAmount.toDoubleOrNull() ?: 0.0
        var includeInterest by remember(uiState.renewalOption) {
            mutableStateOf(uiState.renewalOption != RenewalOption.PRINCIPAL_ONLY)
        }
        var newRateText by remember(uiState.interestRate) { mutableStateOf(uiState.interestRate) }
        var newTermText by remember(uiState.termMonths) { mutableStateOf(uiState.termMonths.ifEmpty { "6" }) }

        val previewPrincipal = if (includeInterest) currentPrincipal + uiState.expectedInterest else currentPrincipal
        val parsedRate = newRateText.replace(',', '.').toDoubleOrNull() ?: 0.0
        val parsedTerm = newTermText.toIntOrNull() ?: 0
        val previewInterest = if (parsedRate > 0 && parsedTerm > 0) {
            previewPrincipal * (parsedRate / 100.0) * (parsedTerm / 12.0)
        } else 0.0

        AlertDialog(
            onDismissRequest = { showRolloverDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            title = {
                Text(
                    "Tái tục sổ sang kỳ mới",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Sổ hiện tại sẽ được tất toán và tự động mở sổ mới tại ${uiState.selectedBankName}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(true to "Gốc + Lãi", false to "Chỉ Gốc").forEach { (inc, label) ->
                            val selected = includeInterest == inc
                            Surface(
                                onClick = { includeInterest = inc },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newRateText,
                            onValueChange = { newRateText = it.replace(',', '.') },
                            label = { Text("Lãi suất mới (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newTermText,
                            onValueChange = { newTermText = it.filter { c -> c.isDigit() } },
                            label = { Text("Kỳ hạn (tháng)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Gốc kỳ mới:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${formatter.format(previewPrincipal)} đ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Lãi dự kiến mới:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("+${formatter.format(previewInterest)} đ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Success)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRolloverDialog = false
                        viewModel.onEvent(
                            AddEditEvent.RolloverAccount(
                                newRate = parsedRate,
                                newTermMonths = parsedTerm.coerceAtLeast(1),
                                includeInterest = includeInterest
                            )
                        )
                    },
                    enabled = parsedRate > 0 && parsedTerm > 0,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tái tục ngay", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRolloverDialog = false }) { Text("Hủy") }
            }
        )
    }

    if (showGoalPickerDialog) {
        AlertDialog(
            onDismissRequest = { showGoalPickerDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Liên kết mục tiêu", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = {
                            viewModel.onEvent(AddEditEvent.GoalSelected(null))
                            showGoalPickerDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (uiState.selectedGoalId == null) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = uiState.selectedGoalId == null, onClick = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Không liên kết mục tiêu", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    availableGoals.forEach { goal ->
                        val isSelected = uiState.selectedGoalId == goal.id
                        Surface(
                            onClick = {
                                viewModel.onEvent(AddEditEvent.GoalSelected(goal.id))
                                showGoalPickerDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = isSelected, onClick = null)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = goal.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Mục tiêu: ${formatter.format(goal.targetAmount)} đ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGoalPickerDialog = false }) { Text("Đóng") }
            }
        )
    }

    if (showReceiptPreview && !uiState.receiptImageUri.isNullOrBlank()) {
        Dialog(onDismissRequest = { showReceiptPreview = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Ảnh sổ tiết kiệm / biên lai",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { showReceiptPreview = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Đóng")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    AsyncImage(
                        model = uiState.receiptImageUri,
                        contentDescription = "Ảnh sổ tiết kiệm",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 220.dp, max = 460.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }
    }

    var showExtraDetails by remember(isNewAccount) {
        mutableStateOf(
            !isNewAccount && (
                uiState.ownerName.isNotBlank() ||
                    uiState.accountNumber.isNotBlank() ||
                    uiState.note.isNotBlank() ||
                    !uiState.receiptImageUri.isNullOrBlank()
                )
        )
    }

    val principalDouble = uiState.principalAmount.toDoubleOrNull() ?: 0.0
    val rateDouble = uiState.interestRate.toDoubleOrNull() ?: 0.0
    val totalPayout = principalDouble + uiState.expectedInterest
    val dailyEarn = (principalDouble * (rateDouble / 100.0)) / 365.0
    val monthlyEarn = (principalDouble * (rateDouble / 100.0)) / 12.0
    val remainingDays = DateUtils.remainingDaysUntil(uiState.maturityDate)
    val dayProgress = DateUtils.calculateDayProgress(uiState.depositDate, uiState.maturityDate)
    val accruedSoFar = uiState.expectedInterest * dayProgress
    val isMaturedNow = !isNewAccount && !uiState.isSettled && DateUtils.isMatured(uiState.maturityDate)

    Box(modifier = Modifier.fillMaxSize()) {
        com.lyang.savings.ui.components.ThemedPageBackdrop(
            theme = com.lyang.savings.ui.components.PageBackdropTheme.ACCOUNTS
        )

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) { data ->
                    MinimalSnackbar(data)
                }
            },
            bottomBar = {
                // Sticky Bottom Save Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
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
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(
                        top = padding.calculateTopPadding() + 10.dp,
                        bottom = padding.calculateBottomPadding() + 24.dp,
                        start = 20.dp,
                        end = 20.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Minimal Top Bar (Back | Pill Title | Delete icon when editing)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBackClick,
                        modifier = Modifier.size(42.dp),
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
                        text = if (isNewAccount) "Mở sổ tiết kiệm" else "Chi tiết sổ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (!isNewAccount) {
                        Surface(
                            onClick = { if (!uiState.isLoading) showDeleteDialog = true },
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = Error.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Error.copy(alpha = 0.22f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    SolarIcons.Trash,
                                    contentDescription = "Xóa sổ",
                                    tint = Error,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.size(42.dp))
                    }
                }

                // 1. LIVE BANK PASSBOOK HERO CARD (Revolut / Apple Card style)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF062825),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF062825),
                                        Color(0xFF0B4D44),
                                        Color(0xFF0E1B1A)
                                    ),
                                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                                    end = androidx.compose.ui.geometry.Offset(850f, 520f)
                                )
                            )
                    ) {
                        // Oversized Transparent Bank Logo Watermark inside Passbook
                        if (!uiState.selectedBankLogo.isNullOrBlank()) {
                            AsyncImage(
                                model = uiState.selectedBankLogo,
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                alpha = 0.14f,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(152.dp)
                                    .offset(x = 20.dp, y = 20.dp)
                            )
                        }

                        Column(modifier = Modifier.padding(20.dp)) {
                            // Passbook Header: Bank chip + Status badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = onNavigateToBankList,
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (!uiState.selectedBankLogo.isNullOrBlank()) {
                                            AsyncImage(
                                                model = uiState.selectedBankLogo,
                                                contentDescription = uiState.selectedBankName,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White)
                                            )
                                            Spacer(modifier = Modifier.width(7.dp))
                                        } else {
                                            Icon(
                                                SolarIcons.Bank,
                                                contentDescription = null,
                                                tint = Color(0xFF34D399),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = if (uiState.selectedBankId != null) uiState.selectedBankName else "Chọn ngân hàng",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }

                                val statusText = when {
                                    isNewAccount -> if ((uiState.termMonths.toIntOrNull() ?: 0) > 0) "Kỳ hạn ${uiState.termMonths}T" else "Sổ mới"
                                    uiState.isSettled -> "Đã tất toán"
                                    remainingDays <= 0 -> "Đã đáo hạn"
                                    else -> "Còn $remainingDays ngày"
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        isMaturedNow -> Error.copy(alpha = 0.28f)
                                        uiState.isSettled -> Success.copy(alpha = 0.26f)
                                        else -> Color(0xFF34D399).copy(alpha = 0.2f)
                                    }
                                ) {
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isMaturedNow) Color(0xFFFCA5A5) else Color(0xFF6EE7B7),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = "TỔNG NHẬN KHI ĐÁO HẠN",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.62f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (totalPayout > 0) "${formatter.format(totalPayout)} đ" else "0 đ",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (uiState.expectedInterest > 0) {
                                    "+${formatter.format(uiState.expectedInterest)} đ lãi · Đáo hạn ${sdf.format(Date(uiState.maturityDate))}"
                                } else {
                                    "Nhập số tiền, lãi suất & kỳ hạn để xem dự kiến"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF34D399),
                                fontWeight = FontWeight.Medium
                            )

                            if (!isNewAccount && uiState.expectedInterest > 0) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Đã sinh: +${formatter.format(accruedSoFar)} đ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                    Text(
                                        text = "${(dayProgress * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(dayProgress)
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(Color(0xFF34D399))
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Glass 3-column mini metrics strip
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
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
                                        Text("Lãi / ngày", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                                        Text("+${formatter.format(dailyEarn)} đ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF34D399), maxLines = 1)
                                    }
                                    Box(modifier = Modifier.width(1.dp).height(22.dp).background(Color.White.copy(alpha = 0.12f)))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Lãi / tháng", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                                        Text("+${formatter.format(monthlyEarn)} đ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                                    }
                                    Box(modifier = Modifier.width(1.dp).height(22.dp).background(Color.White.copy(alpha = 0.12f)))
                                    Column(
                                        modifier = Modifier.weight(0.8f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Lãi suất", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                                        Text(
                                            text = if (rateDouble > 0) "${uiState.interestRate}%" else "—",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Actions Strip right below Passbook (Rollover & Settle for active existing accounts)
                if (!isNewAccount && !uiState.isSettled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { if (!uiState.isLoading) showRolloverDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = if (isMaturedNow) "Tái tục ngay" else "Tái tục 1 chạm",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            onClick = { if (!uiState.isLoading) showSettleDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = Success.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Success.copy(alpha = 0.3f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(SolarIcons.CheckCircle, contentDescription = null, tint = Success, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = "Tất toán",
                                    color = Success,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 2. GROUPED CARD 1: THÔNG TIN CỐT LÕI
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "THÔNG TIN GỬI TIẾT KIỆM",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Bank Selector Row
                        Surface(
                            onClick = onNavigateToBankList,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(MaterialTheme.colorScheme.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (uiState.selectedBankId != null && !uiState.selectedBankLogo.isNullOrEmpty()) {
                                        AsyncImage(
                                            model = uiState.selectedBankLogo,
                                            contentDescription = uiState.selectedBankName,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    } else {
                                        Icon(
                                            SolarIcons.Bank,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (uiState.selectedBankId != null) uiState.selectedBankName else "Chọn ngân hàng",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.selectedBankId != null) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (uiState.selectedBankId != null) "Chạm để đổi ngân hàng" else "Bắt buộc chọn từ danh sách",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Principal Amount + Quick Chips
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MinimalInputField(
                                value = uiState.principalAmount,
                                onValueChange = { viewModel.onEvent(AddEditEvent.PrincipalChanged(it)) },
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
                                listOf(
                                    "+10tr" to 10_000_000L,
                                    "+50tr" to 50_000_000L,
                                    "+100tr" to 100_000_000L,
                                    "+500tr" to 500_000_000L
                                ).forEach { (label, delta) ->
                                    QuickPresetChip(label = label) {
                                        val current = uiState.principalAmount.toLongOrNull() ?: 0L
                                        viewModel.onEvent(AddEditEvent.PrincipalChanged((current + delta).toString()))
                                    }
                                }
                            }
                        }

                        // Interest Rate & Term side by side
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                MinimalInputField(
                                    value = uiState.interestRate,
                                    onValueChange = { viewModel.onEvent(AddEditEvent.InterestRateChanged(it)) },
                                    label = "Lãi suất",
                                    placeholder = "6.0",
                                    suffix = "%",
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
                                QuickPresetChip(
                                    label = "${months}T",
                                    selected = uiState.termMonths == months.toString()
                                ) {
                                    viewModel.onEvent(AddEditEvent.TermChanged(months.toString()))
                                }
                            }
                        }

                        // Deposit Date Row
                        Surface(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Ngày gửi: ${sdf.format(Date(uiState.depositDate))}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if ((uiState.termMonths.toIntOrNull() ?: 0) > 0) {
                                        Text(
                                            text = "Đáo hạn dự kiến: ${sdf.format(Date(uiState.maturityDate))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Icon(
                                    SolarIcons.Calendar,
                                    contentDescription = "Chọn ngày",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // 3. GROUPED CARD 2: TÁI TỤC & MỤC TIÊU
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "TÁI TỤC & MỤC TIÊU",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Renewal Options Segmented Pill
                        val options = listOf(
                            RenewalOption.PRINCIPAL_AND_INTEREST to "Gốc + Lãi",
                            RenewalOption.PRINCIPAL_ONLY to "Chỉ Gốc",
                            RenewalOption.NONE to "Tất toán"
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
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
                                        shape = RoundedCornerShape(11.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                        border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 10.dp),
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

                        if (availableGoals.isNotEmpty()) {
                            Surface(
                                onClick = { showGoalPickerDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedGoal != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(SolarIcons.Target, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = selectedGoal?.title ?: "Liên kết mục tiêu",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (selectedGoal != null) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selectedGoal != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (selectedGoal != null) "Tự động cộng vào tiến độ mục tiêu" else "Chạm để gắn sổ vào mục tiêu (tuỳ chọn)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // 4. GROUPED CARD 3: THÔNG TIN MỞ RỘNG (Collapsible to keep screen super clean!)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showExtraDetails = !showExtraDetails },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "THÔNG TIN MỞ RỘNG",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Chủ sổ, số sổ, ghi chú & ảnh chụp biên lai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (showExtraDetails) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = showExtraDetails) {
                            Column(
                                modifier = Modifier.padding(top = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                MinimalInputField(
                                    value = uiState.ownerName,
                                    onValueChange = { viewModel.onEvent(AddEditEvent.OwnerNameChanged(it)) },
                                    label = "Người đứng tên",
                                    placeholder = "Nhập tên chủ sổ (tuỳ chọn)"
                                )

                                MinimalInputField(
                                    value = uiState.accountNumber,
                                    onValueChange = { viewModel.onEvent(AddEditEvent.AccountNumberChanged(it)) },
                                    label = "Số sổ / Mã tài khoản",
                                    placeholder = "VD: 0123456789 (tuỳ chọn)"
                                )

                                MinimalInputField(
                                    value = uiState.note,
                                    onValueChange = { viewModel.onEvent(AddEditEvent.NoteChanged(it)) },
                                    label = "Ghi chú",
                                    placeholder = "VD: Gửi online trên app ngân hàng..."
                                )

                                // Receipt Image Attachment
                                if (uiState.receiptImageUri.isNullOrBlank()) {
                                    Surface(
                                        onClick = { receiptPickerLauncher.launch("image/*") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(SolarIcons.Camera, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = "Đính kèm ảnh sổ / biên lai",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AsyncImage(
                                                model = uiState.receiptImageUri,
                                                contentDescription = "Ảnh sổ tiết kiệm",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(58.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { showReceiptPreview = true }
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Đã đính kèm ảnh sổ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(
                                                        text = "Xem / Đổi",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.clickable { receiptPickerLauncher.launch("image/*") }
                                                    )
                                                    Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(
                                                        text = "Gỡ bỏ",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Error,
                                                        modifier = Modifier.clickable {
                                                            viewModel.onEvent(AddEditEvent.ReceiptImageSelected(null))
                                                        }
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

                // 5. Early Withdrawal Simulator (for active non-matured accounts)
                if (!isNewAccount && !uiState.isSettled && !DateUtils.isMatured(uiState.maturityDate) && uiState.expectedInterest > 0) {
                    val depositLocal = DateUtils.toLocalDate(uiState.depositDate)
                    val maturityLocal = DateUtils.toLocalDate(uiState.maturityDate)
                    val totalDays = ChronoUnit.DAYS.between(depositLocal, maturityLocal).coerceAtLeast(1L)
                    val elapsedDays = ChronoUnit.DAYS.between(depositLocal, LocalDate.now()).coerceIn(0L, totalDays)
                    val earlyInterest = principalDouble * (nonTermRate / 100.0) * (elapsedDays.toDouble() / 365.0)
                    val earlyPayout = principalDouble + earlyInterest
                    val lostInterest = (uiState.expectedInterest - earlyInterest).coerceAtLeast(0.0)

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = BrandOrange.copy(alpha = 0.07f),
                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showEarlyWithdrawSim = !showEarlyWithdrawSim },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(SolarIcons.DangerCircle, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Mô phỏng rút trước hạn hôm nay",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Đã gửi $elapsedDays/$totalDays ngày · Chạm để xem",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (showEarlyWithdrawSim) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = BrandOrange
                                )
                            }

                            AnimatedVisibility(visible = showEarlyWithdrawSim) {
                                Column(
                                    modifier = Modifier.padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HorizontalDivider(color = BrandOrange.copy(alpha = 0.18f))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Lãi suất không kỳ hạn", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${String.format(Locale.US, "%.1f", nonTermRate)}%/năm", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = BrandOrange)
                                    }

                                    Slider(
                                        value = nonTermRate,
                                        onValueChange = { nonTermRate = (kotlin.math.round(it * 10f) / 10f) },
                                        valueRange = 0.1f..1.0f,
                                        steps = 8,
                                        colors = SliderDefaults.colors(thumbColor = BrandOrange, activeTrackColor = BrandOrange)
                                    )

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Lãi nhận được hôm nay:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("+${formatter.format(earlyInterest)} đ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Tổng thực nhận hôm nay:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${formatter.format(earlyPayout)} đ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Tiền lãi bị mất so với đáo hạn:", style = MaterialTheme.typography.bodySmall, color = Error)
                                        Text("-${formatter.format(lostInterest)} đ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        CelebrationConfettiOverlay(
            trigger = uiState.showCelebration,
            modifier = Modifier.fillMaxSize()
        )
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
