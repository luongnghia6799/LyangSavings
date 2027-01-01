package com.lyang.savings.ui.screens.addedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.lyang.savings.data.local.UserPreferences
import com.lyang.savings.data.local.entity.ActivityLog
import com.lyang.savings.data.local.entity.ActivityType
import com.lyang.savings.data.local.entity.RenewalOption
import com.lyang.savings.data.local.entity.SavingAccount
import com.lyang.savings.data.local.entity.SavingGoal
import com.lyang.savings.data.repository.ActivityLogRepository
import com.lyang.savings.data.repository.SavingAccountRepository
import com.lyang.savings.data.repository.SavingGoalRepository
import com.lyang.savings.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AddEditAccountViewModel @Inject constructor(
    private val accountRepository: SavingAccountRepository,
    private val goalRepository: SavingGoalRepository,
    private val logRepository: ActivityLogRepository,
    private val userPreferences: UserPreferences,
    private val auth: FirebaseAuth,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val accountId: String? = savedStateHandle.get<String>("accountId")

    private var loadedAccount: SavingAccount? = null
    private var loadedBankShortName: String = ""

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    val availableGoals: StateFlow<List<SavingGoal>> = goalRepository.getAllGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        if ((accountId != null) && (accountId != "-1")) {
            viewModelScope.launch {
                val matched = accountRepository.getAllAccountsWithBank()
                    .firstOrNull { list -> list.any { it.account.id == accountId } }
                    ?.find { it.account.id == accountId }

                if (matched != null) {
                    val acc = matched.account
                    loadedAccount = acc
                    loadedBankShortName = matched.bank.shortName
                    val rateFormat = DecimalFormat("#.##", DecimalFormatSymbols(Locale.US)).apply {
                        isGroupingUsed = false
                    }
                    val normalizedDeposit = DateUtils.startOfDayMillis(acc.depositDate)
                    val normalizedMaturity = DateUtils.startOfDayMillis(acc.maturityDate)
                    _uiState.value = _uiState.value.copy(
                        selectedBankId = acc.bankId,
                        selectedBankName = matched.bank.shortName,
                        selectedBankLogo = matched.bank.logoUrl,
                        ownerName = acc.ownerName,
                        accountNumber = acc.accountNumber,
                        note = acc.note,
                        receiptImageUri = acc.receiptImageUri,
                        selectedGoalId = acc.goalId,
                        principalAmount = acc.principalAmount.toLong().toString(),
                        interestRate = rateFormat.format(acc.interestRate),
                        termMonths = acc.termMonths.toString(),
                        depositDate = normalizedDeposit,
                        maturityDate = normalizedMaturity,
                        expectedInterest = acc.expectedInterest,
                        renewalOption = acc.renewalOption,
                        isSettled = acc.isSettled
                    )
                }
            }
        }
    }

    fun onEvent(event: AddEditEvent) {
        when (event) {
            is AddEditEvent.BankSelected -> {
                _uiState.value = _uiState.value.copy(
                    selectedBankId = event.bankId,
                    selectedBankName = event.bankName,
                    selectedBankLogo = event.bankLogo
                )
            }
            is AddEditEvent.OwnerNameChanged -> _uiState.value = _uiState.value.copy(ownerName = event.name)
            is AddEditEvent.AccountNumberChanged -> _uiState.value = _uiState.value.copy(accountNumber = event.number)
            is AddEditEvent.NoteChanged -> _uiState.value = _uiState.value.copy(note = event.note)
            is AddEditEvent.ReceiptImageSelected -> {
                val persisted = userPreferences.persistReceiptImage(event.uri)
                _uiState.value = _uiState.value.copy(receiptImageUri = persisted)
            }
            is AddEditEvent.GoalSelected -> _uiState.value = _uiState.value.copy(selectedGoalId = event.goalId)
            is AddEditEvent.PrincipalChanged -> {
                val digitsOnly = event.amount.filter { it.isDigit() }
                _uiState.value = _uiState.value.copy(principalAmount = digitsOnly)
                calculateExpectedInterest()
            }
            is AddEditEvent.InterestRateChanged -> {
                val normalized = event.rate.replace(',', '.')
                _uiState.value = _uiState.value.copy(interestRate = normalized)
                calculateExpectedInterest()
            }
            is AddEditEvent.TermChanged -> {
                val digitsOnly = event.months.filter { it.isDigit() }
                _uiState.value = _uiState.value.copy(termMonths = digitsOnly)
                calculateMaturityDate()
                calculateExpectedInterest()
            }
            is AddEditEvent.DepositDateChanged -> {
                val normalizedDate = DateUtils.fromUtcPickerMillis(event.dateMillis)
                _uiState.value = _uiState.value.copy(depositDate = normalizedDate)
                calculateMaturityDate()
            }
            is AddEditEvent.RenewalOptionChanged -> _uiState.value = _uiState.value.copy(renewalOption = event.option)
            is AddEditEvent.RolloverAccount -> rolloverAccount(event.newRate, event.newTermMonths, event.includeInterest)
            AddEditEvent.SaveAccount -> saveAccount()
            AddEditEvent.DeleteAccount -> deleteAccount()
            AddEditEvent.SettleAccount -> settleAccount()
            AddEditEvent.ResetToast -> _uiState.value = _uiState.value.copy(toastMessage = null)
        }
    }

    private fun deleteAccount() {
        val id = accountId ?: return
        if (id == "-1") return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val account = loadedAccount ?: accountRepository.getAccountById(id)
                if (account != null) {
                    accountRepository.deleteAccount(account)
                    _uiState.value = _uiState.value.copy(
                        isSaved = true,
                        toastMessage = "Đã xóa sổ tiết kiệm",
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Lỗi: Không tìm thấy sổ để xóa",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    toastMessage = "Lỗi khi xóa: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    private fun settleAccount() {
        val id = accountId ?: return
        if (id == "-1") return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val account = loadedAccount ?: accountRepository.getAccountById(id)
                if (account != null) {
                    val settledAccount = account.copy(
                        id = id,
                        isSettled = true
                    )
                    accountRepository.updateAccount(settledAccount)
                    loadedAccount = settledAccount

                    val bankName = loadedBankShortName.ifEmpty { _uiState.value.selectedBankName }
                    logRepository.logActivity(
                        ActivityLog(
                            type = ActivityType.ACCOUNT_SETTLED,
                            title = "Tất toán sổ tiết kiệm",
                            description = "Đã tất toán sổ tại $bankName",
                            amount = account.principalAmount + account.expectedInterest
                        )
                    )

                    _uiState.value = _uiState.value.copy(
                        isSettled = true,
                        showCelebration = true,
                        isSaved = true,
                        toastMessage = "Chúc mừng! Đã tất toán sổ tiết kiệm",
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Lỗi: Không tìm thấy sổ để tất toán",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    toastMessage = "Lỗi khi tất toán: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    private fun rolloverAccount(newRate: Double, newTermMonths: Int, includeInterest: Boolean) {
        val id = accountId ?: return
        if (id == "-1") return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val account = loadedAccount ?: accountRepository.getAccountById(id)
                if (account == null) {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Lỗi: Không tìm thấy sổ để tái tục",
                        isLoading = false
                    )
                    return@launch
                }

                // 1. Mark current account settled
                val settledOld = account.copy(id = id, isSettled = true)
                accountRepository.updateAccount(settledOld)
                loadedAccount = settledOld

                // 2. Create rolled-over account
                val newPrincipal = if (includeInterest) {
                    kotlin.math.round(account.principalAmount + account.expectedInterest)
                } else {
                    account.principalAmount
                }
                val newDeposit = if (DateUtils.isMatured(account.maturityDate)) {
                    DateUtils.startOfDayMillis(account.maturityDate)
                } else {
                    DateUtils.todayStartMillis()
                }
                val effectiveTerm = newTermMonths.coerceAtLeast(1)
                val newMaturity = DateUtils.addMonthsStartOfDay(newDeposit, effectiveTerm)
                val newExpectedInterest = newPrincipal * (newRate / 100.0) * (effectiveTerm / 12.0)

                val newAccount = SavingAccount(
                    id = "",
                    bankId = account.bankId,
                    ownerName = account.ownerName,
                    accountNumber = account.accountNumber,
                    note = account.note,
                    receiptImageUri = account.receiptImageUri,
                    goalId = account.goalId,
                    principalAmount = newPrincipal,
                    interestRate = newRate,
                    termMonths = effectiveTerm,
                    depositDate = newDeposit,
                    maturityDate = newMaturity,
                    expectedInterest = newExpectedInterest,
                    isSettled = false,
                    renewalOption = account.renewalOption
                )
                accountRepository.insertAccount(newAccount)

                val bankName = loadedBankShortName.ifEmpty { _uiState.value.selectedBankName }
                val modeText = if (includeInterest) "gốc + lãi" else "chỉ gốc"
                logRepository.logActivity(
                    ActivityLog(
                        type = ActivityType.ACCOUNT_ROLLED_OVER,
                        title = "Tái tục sổ tiết kiệm",
                        description = "Tái tục ($modeText) tại $bankName · ${effectiveTerm}T · $newRate%",
                        amount = newPrincipal
                    )
                )

                _uiState.value = _uiState.value.copy(
                    isSettled = true,
                    showCelebration = true,
                    isSaved = true,
                    toastMessage = "Đã tái tục thành công sang kỳ hạn mới!",
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    toastMessage = "Lỗi khi tái tục: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    private fun calculateMaturityDate() {
        val state = _uiState.value
        val term = state.termMonths.toIntOrNull() ?: 0
        if (term > 0) {
            val maturityMillis = DateUtils.addMonthsStartOfDay(state.depositDate, term)
            _uiState.value = state.copy(maturityDate = maturityMillis)
        }
    }

    private fun calculateExpectedInterest() {
        val state = _uiState.value
        val principal = state.principalAmount.toDoubleOrNull() ?: 0.0
        val rate = state.interestRate.toDoubleOrNull() ?: 0.0
        val term = state.termMonths.toIntOrNull() ?: 0

        if (principal > 0 && rate > 0 && term > 0) {
            val interest = principal * (rate / 100.0) * (term / 12.0)
            _uiState.value = state.copy(expectedInterest = interest)
        } else {
            _uiState.value = state.copy(expectedInterest = 0.0)
        }
    }

    private fun saveAccount() {
        val currentState = _uiState.value
        if (currentState.selectedBankId == null || currentState.principalAmount.isEmpty()) return

        val normalizedDeposit = DateUtils.startOfDayMillis(currentState.depositDate)
        val term = currentState.termMonths.toIntOrNull() ?: 0
        val normalizedMaturity = if (term > 0) {
            DateUtils.addMonthsStartOfDay(normalizedDeposit, term)
        } else {
            DateUtils.startOfDayMillis(currentState.maturityDate)
        }

        val account = SavingAccount(
            id = if (accountId == "-1" || accountId == null) "" else accountId,
            bankId = currentState.selectedBankId,
            ownerName = currentState.ownerName.trim(),
            accountNumber = currentState.accountNumber.trim(),
            note = currentState.note.trim(),
            receiptImageUri = currentState.receiptImageUri,
            goalId = currentState.selectedGoalId,
            principalAmount = currentState.principalAmount.toDoubleOrNull() ?: 0.0,
            interestRate = currentState.interestRate.toDoubleOrNull() ?: 0.0,
            termMonths = term,
            depositDate = normalizedDeposit,
            maturityDate = normalizedMaturity,
            expectedInterest = currentState.expectedInterest,
            renewalOption = currentState.renewalOption,
            isSettled = currentState.isSettled
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                if (auth.currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Bạn cần đăng nhập để thực hiện",
                        isLoading = false
                    )
                    return@launch
                }

                if ((accountId != null) && (accountId != "-1")) {
                    accountRepository.updateAccount(account)
                    _uiState.value = _uiState.value.copy(
                        isSaved = true,
                        toastMessage = "Đã cập nhật sổ tiết kiệm",
                        isLoading = false
                    )
                } else {
                    accountRepository.insertAccount(account)

                    logRepository.logActivity(
                        ActivityLog(
                            type = ActivityType.ACCOUNT_OPENED,
                            title = "Mở sổ tiết kiệm mới",
                            description = "Đã gửi tiết kiệm tại ${currentState.selectedBankName}",
                            amount = account.principalAmount
                        )
                    )

                    _uiState.value = _uiState.value.copy(
                        isSaved = true,
                        toastMessage = "Đã thêm sổ tiết kiệm mới",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    toastMessage = "Lỗi: ${e.message}",
                    isLoading = false
                )
            }
        }
    }
}

data class AddEditUiState(
    val selectedBankId: Long? = null,
    val selectedBankName: String = "",
    val selectedBankLogo: String? = null,
    val ownerName: String = "",
    val accountNumber: String = "",
    val note: String = "",
    val receiptImageUri: String? = null,
    val selectedGoalId: String? = null,
    val principalAmount: String = "",
    val interestRate: String = "",
    val termMonths: String = "",
    val depositDate: Long = DateUtils.todayStartMillis(),
    val maturityDate: Long = DateUtils.todayStartMillis(),
    val expectedInterest: Double = 0.0,
    val renewalOption: RenewalOption = RenewalOption.NONE,
    val isSettled: Boolean = false,
    val showCelebration: Boolean = false,
    val isSaved: Boolean = false,
    val isLoading: Boolean = false,
    val toastMessage: String? = null
)

sealed class AddEditEvent {
    data class BankSelected(val bankId: Long, val bankName: String, val bankLogo: String?) : AddEditEvent()
    data class OwnerNameChanged(val name: String) : AddEditEvent()
    data class AccountNumberChanged(val number: String) : AddEditEvent()
    data class NoteChanged(val note: String) : AddEditEvent()
    data class ReceiptImageSelected(val uri: String?) : AddEditEvent()
    data class GoalSelected(val goalId: String?) : AddEditEvent()
    data class PrincipalChanged(val amount: String) : AddEditEvent()
    data class InterestRateChanged(val rate: String) : AddEditEvent()
    data class TermChanged(val months: String) : AddEditEvent()
    data class DepositDateChanged(val dateMillis: Long) : AddEditEvent()
    data class RenewalOptionChanged(val option: RenewalOption) : AddEditEvent()
    data class RolloverAccount(val newRate: Double, val newTermMonths: Int, val includeInterest: Boolean) : AddEditEvent()
    object SaveAccount : AddEditEvent()
    object DeleteAccount : AddEditEvent()
    object SettleAccount : AddEditEvent()
    object ResetToast : AddEditEvent()
}
