package com.personal.financez.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.financez.core.validations.AmountValidators
import com.personal.financez.core.validations.PercentageValidators
import com.personal.financez.core.validations.TextValidators
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountType
import com.personal.financez.data.local.FinancialInstitutionEntity
import com.personal.financez.data.repository.AccountRepository
import com.personal.financez.data.repository.UserPreferencesRepository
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
    val institutionId: String? = null,
    val institutions: List<FinancialInstitutionEntity> = emptyList(),
    val balanceInput: String = "",
    val currency: String = "COP",
    val annualEffectiveRateInput: String = "",
    val isGmfExempt: Boolean = false,
    val nameError: String? = null,
    val balanceError: String? = null,
    val rateError: String? = null,
    val institutionError: String? = null,
    val isSubmitting: Boolean = false
)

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
        viewModelScope.launch {
            accountRepository.seedInstitutionsIfEmpty()
            accountRepository.observeInstitutions().collect { list ->
                _uiState.update { it.copy(institutions = list) }
            }
        }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name, nameError = null) }
    }

    fun updateType(type: AccountType) {
        _uiState.update {
            it.copy(
                type = type,
                institutionId = if (type == AccountType.EFECTIVO) null else it.institutionId,
                institutionError = null
            )
        }
    }

    fun selectInstitution(institutionId: String?) {
        _uiState.update { it.copy(institutionId = institutionId, institutionError = null) }
    }

    fun updateBalance(balance: String) {
        val validation = AmountValidators.validateAndParseToCents(
            input = balance,
            allowNegative = false,
            fieldName = "El saldo inicial"
        )
        _uiState.update {
            it.copy(
                balanceInput = balance,
                balanceError = if (validation.isValid) null else validation.errorMessage
            )
        }
    }

    fun updateCurrency(currency: String) {
        _uiState.update { it.copy(currency = currency) }
    }

    fun updateAnnualEffectiveRate(rate: String) {
        _uiState.update { it.copy(annualEffectiveRateInput = rate, rateError = null) }
    }

    fun setGmfExempt(isExempt: Boolean) {
        _uiState.update { it.copy(isGmfExempt = isExempt) }
    }

    suspend fun submit(): Boolean {
        val currentState = _uiState.value

        var hasError = false

        val nameBlankResult = TextValidators.notBlank(currentState.name, fieldName = "El nombre de la cuenta")
        val nameLengthResult = TextValidators.maxLength(currentState.name.trim(), maxLength = 50, fieldName = "El nombre de la cuenta")

        val nameErrorMessage = when {
            !nameBlankResult.isValid -> nameBlankResult.errorMessage
            !nameLengthResult.isValid -> nameLengthResult.errorMessage
            else -> null
        }

        if (nameErrorMessage != null) {
            _uiState.update { it.copy(nameError = nameErrorMessage) }
            hasError = true
        }

        val amountResult = AmountValidators.validateAndParseToCents(
            input = currentState.balanceInput,
            allowNegative = false,
            fieldName = "El saldo inicial"
        )
        if (!amountResult.isValid) {
            _uiState.update { it.copy(balanceError = amountResult.errorMessage) }
            hasError = true
        }

        val percentageResult = PercentageValidators.validateAndParse(
            input = currentState.annualEffectiveRateInput,
            min = 0.0,
            max = 100.0,
            fieldName = "El rendimiento anual"
        )
        if (!percentageResult.isValid) {
            _uiState.update { it.copy(rateError = percentageResult.errorMessage) }
            hasError = true
        }

        if (hasError) return false

        _uiState.update { it.copy(isSubmitting = true) }

        val balanceInCents = amountResult.cents ?: 0L
        val rate = percentageResult.rate

        val entity = AccountEntity(
            name = currentState.name.trim(),
            type = currentState.type,
            institutionId = if (currentState.type == AccountType.CUENTA_BANCARIA) currentState.institutionId else null,
            balance = balanceInCents,
            currency = currentState.currency,
            isGmfExempt = currentState.isGmfExempt,
            annualEffectiveRate = rate
        )

        accountRepository.createAccount(entity)
        _dismissEvent.emit(Unit)
        _uiState.update { it.copy(isSubmitting = false) }
        return true
    }
}
