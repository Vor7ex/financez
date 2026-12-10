package com.personal.financez.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.financez.core.validations.AmountValidators
import com.personal.financez.core.validations.TextValidators
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountType
import com.personal.financez.data.repository.AccountRepository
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

data class CreateAccountUiState(
    val name: String = "",
    val type: AccountType = AccountType.CUENTA_BANCARIA,
    val balanceInput: String = "",
    val currency: String = "COP",
    val nameTouched: Boolean = false,
    val balanceTouched: Boolean = false,
    val nameError: String? = null,
    val balanceError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false
) {
    val isFormValid: Boolean
        get() {
            val trimmedName = name.trim()
            val nameOk = TextValidators.notBlank(trimmedName, "El nombre de la cuenta").isValid &&
                TextValidators.maxLength(trimmedName, 50, "El nombre de la cuenta").isValid
            val balanceOk = AmountValidators.validateAndParseToCents(
                input = balanceInput,
                allowNegative = false,
                fieldName = "El saldo inicial"
            ).isValid
            return nameOk && balanceOk
        }

    val canSubmit: Boolean
        get() = isFormValid && !isSubmitting
}

class CreateAccountViewModel(
    private val accountRepository: AccountRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateAccountUiState())
    val uiState: StateFlow<CreateAccountUiState> = _uiState.asStateFlow()

    private val _dismissEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val dismissEvent: SharedFlow<Unit> = _dismissEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            val baseCurrency = preferencesRepository.baseCurrency.first() ?: "COP"
            _uiState.update { it.copy(currency = baseCurrency) }
        }
    }

    fun updateName(name: String) {
        _uiState.update { current ->
            val shouldValidate = current.nameTouched || name.trim().length > 50
            current.copy(
                name = name,
                nameError = if (shouldValidate) validateName(name) else null,
                submitError = null
            )
        }
    }

    fun onNameFocusLost() {
        _uiState.update { current ->
            current.copy(
                nameTouched = true,
                nameError = validateName(current.name)
            )
        }
    }

    fun updateType(type: AccountType) {
        _uiState.update { it.copy(type = type, submitError = null) }
    }

    fun updateBalance(balance: String) {
        val sanitized = AmountValidators.sanitizeAmountInput(balance)
        val validation = AmountValidators.validateAndParseToCents(
            input = sanitized,
            allowNegative = false,
            fieldName = "El saldo inicial"
        )
        _uiState.update {
            it.copy(
                balanceInput = sanitized,
                balanceError = if (validation.isValid) null else validation.errorMessage,
                submitError = null
            )
        }
    }

    fun onBalanceFocusLost() {
        _uiState.update { current ->
            val validation = AmountValidators.validateAndParseToCents(
                input = current.balanceInput,
                allowNegative = false,
                fieldName = "El saldo inicial"
            )
            current.copy(
                balanceTouched = true,
                balanceError = if (validation.isValid) null else validation.errorMessage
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

        val nameErrorMessage = validateName(currentState.name)
        val amountResult = AmountValidators.validateAndParseToCents(
            input = currentState.balanceInput,
            allowNegative = false,
            fieldName = "El saldo inicial"
        )

        if (nameErrorMessage != null || !amountResult.isValid) {
            _uiState.update {
                it.copy(
                    nameTouched = true,
                    balanceTouched = true,
                    nameError = nameErrorMessage,
                    balanceError = if (amountResult.isValid) null else amountResult.errorMessage
                )
            }
            return false
        }

        _uiState.update { it.copy(isSubmitting = true, submitError = null) }

        val entity = AccountEntity(
            name = currentState.name.trim(),
            type = currentState.type,
            institutionId = null,
            balance = amountResult.cents ?: 0L,
            currency = currentState.currency,
            isGmfExempt = false,
            annualEffectiveRate = null
        )

        return try {
            accountRepository.createAccount(entity)
            _dismissEvent.emit(Unit)
            _uiState.update { it.copy(isSubmitting = false) }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    submitError = "No se pudo guardar la cuenta. Intenta de nuevo."
                )
            }
            false
        }
    }

    private fun validateName(name: String): String? {
        val trimmed = name.trim()
        val blankResult = TextValidators.notBlank(trimmed, fieldName = "El nombre de la cuenta")
        if (!blankResult.isValid) return blankResult.errorMessage
        val lengthResult = TextValidators.maxLength(trimmed, maxLength = 50, fieldName = "El nombre de la cuenta")
        return if (!lengthResult.isValid) lengthResult.errorMessage else null
    }
}
