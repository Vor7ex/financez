package com.personal.financez.ui.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.financez.core.utils.MovementDateUtils
import com.personal.financez.core.validations.AmountValidators
import com.personal.financez.core.validations.TextValidators
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.repository.AccountRepository
import com.personal.financez.data.repository.BalanceOverflowException
import com.personal.financez.data.repository.MovementRepository
import com.personal.financez.data.repository.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class RegisterExpenseUiState(
    val accounts: List<AccountEntity> = emptyList(),
    val isLoadingAccounts: Boolean = true,
    val baseCurrency: String = "COP",
    val today: LocalDate = LocalDate.now(),
    val selectedAccountId: String? = null,
    val amountInput: String = "",
    val concept: String = "",
    val selectedDate: LocalDate = today,
    val note: String = "",
    val accountTouched: Boolean = false,
    val amountTouched: Boolean = false,
    val conceptTouched: Boolean = false,
    val noteTouched: Boolean = false,
    val accountError: String? = null,
    val amountError: String? = null,
    val conceptError: String? = null,
    val noteError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false
) {
    val selectedAccount: AccountEntity?
        get() = accounts.find { it.id == selectedAccountId }

    val currency: String
        get() = selectedAccount?.currency ?: baseCurrency

    val isFormValid: Boolean
        get() {
            val accountOk = selectedAccount != null
            val amountOk = AmountValidators.validatePositiveAmountToCents(amountInput, "El monto").isValid
            val trimmedConcept = concept.trim()
            val conceptOk = TextValidators.notBlank(trimmedConcept, "El concepto").isValid &&
                TextValidators.maxLength(trimmedConcept, 80, "El concepto").isValid
            val noteOk = TextValidators.maxLength(note.trim(), 200, "La nota").isValid
            val dateOk = MovementDateUtils.isValidMovementDate(selectedDate, today)
            return accountOk && amountOk && conceptOk && noteOk && dateOk
        }

    val canSubmit: Boolean
        get() = isFormValid && !isSubmitting
}

class RegisterExpenseViewModel(
    private val accountRepository: AccountRepository,
    private val movementRepository: MovementRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val todayProvider: () -> LocalDate = { LocalDate.now() },
    private val nowMillisProvider: () -> Long = { System.currentTimeMillis() },
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val initialToday: LocalDate = todayProvider()
    private val _uiState = MutableStateFlow(
        RegisterExpenseUiState(
            today = initialToday,
            selectedDate = initialToday
        )
    )
    val uiState: StateFlow<RegisterExpenseUiState> = _uiState.asStateFlow()

    private val _dismissEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val dismissEvent: SharedFlow<Unit> = _dismissEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            val baseCurrency = preferencesRepository.baseCurrency.first() ?: "COP"
            _uiState.update { it.copy(baseCurrency = baseCurrency) }
        }
        viewModelScope.launch {
            accountRepository.observeAccounts().collect { accounts ->
                _uiState.update { current ->
                    val currentStillExists = current.selectedAccountId != null &&
                        accounts.any { it.id == current.selectedAccountId }
                    val resolvedSelection = when {
                        currentStillExists -> current.selectedAccountId
                        accounts.size == 1 -> accounts.first().id
                        else -> null
                    }
                    current.copy(
                        accounts = accounts,
                        isLoadingAccounts = false,
                        selectedAccountId = resolvedSelection,
                        accountError = if (resolvedSelection != null) null else current.accountError
                    )
                }
            }
        }
    }

    fun selectAccount(accountId: String) {
        _uiState.update { current ->
            current.copy(
                selectedAccountId = accountId,
                accountTouched = true,
                accountError = null,
                submitError = null
            )
        }
    }

    fun onAccountSelectorDismissed() {
        _uiState.update { current ->
            current.copy(
                accountTouched = true,
                accountError = if (current.selectedAccount == null) "Selecciona una cuenta" else null
            )
        }
    }

    fun updateAmount(amount: String) {
        val sanitized = AmountValidators.sanitizeAmountInput(amount)
        val validation = AmountValidators.validatePositiveAmountToCents(sanitized, "El monto")
        val overflowCheck = AmountValidators.validateAndParseToCents(sanitized, allowNegative = false, fieldName = "El monto")
        _uiState.update { current ->
            val error = when {
                current.amountTouched -> if (validation.isValid) null else validation.errorMessage
                !overflowCheck.isValid -> overflowCheck.errorMessage
                else -> null
            }
            current.copy(
                amountInput = sanitized,
                amountError = error,
                submitError = null
            )
        }
    }

    fun onAmountFocusLost() {
        _uiState.update { current ->
            val validation = AmountValidators.validatePositiveAmountToCents(current.amountInput, "El monto")
            current.copy(
                amountTouched = true,
                amountError = if (validation.isValid) null else validation.errorMessage
            )
        }
    }

    fun updateConcept(concept: String) {
        _uiState.update { current ->
            val shouldValidate = current.conceptTouched || concept.trim().length > 80
            current.copy(
                concept = concept,
                conceptError = if (shouldValidate) validateConcept(concept) else null,
                submitError = null
            )
        }
    }

    fun onConceptFocusLost() {
        _uiState.update { current ->
            current.copy(
                conceptTouched = true,
                conceptError = validateConcept(current.concept)
            )
        }
    }

    fun updateDate(date: LocalDate) {
        _uiState.update { current ->
            if (!MovementDateUtils.isValidMovementDate(date, current.today)) {
                return@update current
            }
            current.copy(selectedDate = date, submitError = null)
        }
    }

    fun updateNote(note: String) {
        _uiState.update { current ->
            val shouldValidate = current.noteTouched || note.trim().length > 200
            current.copy(
                note = note,
                noteError = if (shouldValidate) validateNote(note) else null,
                submitError = null
            )
        }
    }

    fun onNoteFocusLost() {
        _uiState.update { current ->
            current.copy(
                noteTouched = true,
                noteError = validateNote(current.note)
            )
        }
    }

    fun onConfirmClick() {
        viewModelScope.launch {
            submit()
        }
    }

    suspend fun submit(): Boolean {
        val currentState = _uiState.value
        if (currentState.isSubmitting) return false

        val selectedAccount = currentState.selectedAccount
        val accountErrorMessage = if (selectedAccount == null) "Selecciona una cuenta" else null
        val amountResult = AmountValidators.validatePositiveAmountToCents(currentState.amountInput, "El monto")
        val conceptErrorMessage = validateConcept(currentState.concept)
        val noteErrorMessage = validateNote(currentState.note)

        if (accountErrorMessage != null || !amountResult.isValid || conceptErrorMessage != null || noteErrorMessage != null) {
            _uiState.update {
                it.copy(
                    accountTouched = true,
                    amountTouched = true,
                    conceptTouched = true,
                    noteTouched = true,
                    accountError = accountErrorMessage,
                    amountError = if (amountResult.isValid) null else amountResult.errorMessage,
                    conceptError = conceptErrorMessage,
                    noteError = noteErrorMessage
                )
            }
            return false
        }

        val amountCents = amountResult.cents ?: return false
        val timestamp = MovementDateUtils.resolveMovementTimestamp(
            selectedDate = currentState.selectedDate,
            today = currentState.today,
            nowMillis = nowMillisProvider(),
            zoneId = zoneId
        )

        _uiState.update { it.copy(isSubmitting = true, submitError = null) }

        return try {
            movementRepository.registerExpense(
                accountId = selectedAccount!!.id,
                amountCents = amountCents,
                concept = currentState.concept.trim(),
                timestamp = timestamp,
                note = currentState.note.trim().takeIf { it.isNotEmpty() }
            )
            _dismissEvent.emit(Unit)
            _uiState.update { it.copy(isSubmitting = false) }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: BalanceOverflowException) {
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    submitError = "El saldo resultante excede el límite mínimo permitido."
                )
            }
            false
        } catch (_: Exception) {
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    submitError = "No se pudo guardar el gasto. Intenta de nuevo."
                )
            }
            false
        }
    }

    private fun validateConcept(concept: String): String? {
        val trimmed = concept.trim()
        val blankResult = TextValidators.notBlank(trimmed, fieldName = "El concepto")
        if (!blankResult.isValid) return blankResult.errorMessage
        val lengthResult = TextValidators.maxLength(trimmed, maxLength = 80, fieldName = "El concepto")
        return if (!lengthResult.isValid) lengthResult.errorMessage else null
    }

    private fun validateNote(note: String): String? {
        val lengthResult = TextValidators.maxLength(note.trim(), maxLength = 200, fieldName = "La nota")
        return if (!lengthResult.isValid) lengthResult.errorMessage else null
    }
}
