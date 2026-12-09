package com.personal.financez.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.financez.core.utils.Currency
import com.personal.financez.core.utils.CurrencyLoader
import com.personal.financez.data.repository.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface OnboardingUiState {
    data object Loading : OnboardingUiState
    data class SelectCurrency(
        val selectedCurrency: Currency,
        val quickSelectionCurrencies: List<Currency>,
        val isSubmitting: Boolean = false,
        val errorMessage: String? = null
    ) : OnboardingUiState

    data object Completed : OnboardingUiState
}

private data class SelectionDraft(
    val selectedCurrency: Currency,
    val extraCurrency: Currency? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class OnboardingViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    catalog: List<Currency> = CurrencyLoader.defaultCurrencies,
    defaultLocaleProvider: () -> Locale = { Locale.getDefault() }
) : ViewModel() {

    private val initialCurrency = CurrencyLoader.resolveInitialCurrency(
        locale = defaultLocaleProvider(),
        catalog = catalog
    )

    private val initialExtraCurrency = initialCurrency.takeIf { currency ->
        CurrencyLoader.defaultCurrencies.none { it.code.equals(currency.code, ignoreCase = true) }
    }

    private val _selectionState = MutableStateFlow(
        SelectionDraft(
            selectedCurrency = initialCurrency,
            extraCurrency = initialExtraCurrency
        )
    )

    val uiState: StateFlow<OnboardingUiState> = combine(
        preferencesRepository.baseCurrency,
        _selectionState
    ) { savedCurrency, draft ->
        if (savedCurrency != null) {
            OnboardingUiState.Completed
        } else {
            OnboardingUiState.SelectCurrency(
                selectedCurrency = draft.selectedCurrency,
                quickSelectionCurrencies = buildQuickSelection(draft.extraCurrency),
                isSubmitting = draft.isSubmitting,
                errorMessage = draft.errorMessage
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = OnboardingUiState.Loading
    )

    fun selectCurrency(currency: Currency) {
        _selectionState.update { current ->
            if (current.isSubmitting) return@update current
            val isDefault = CurrencyLoader.defaultCurrencies.any {
                it.code.equals(currency.code, ignoreCase = true)
            }
            current.copy(
                selectedCurrency = currency,
                extraCurrency = if (isDefault) current.extraCurrency else currency,
                errorMessage = null
            )
        }
    }

    fun confirmSelection() {
        var codeToPersist: String? = null
        _selectionState.update { current ->
            if (current.isSubmitting) {
                return@update current
            }
            codeToPersist = current.selectedCurrency.code
            current.copy(isSubmitting = true, errorMessage = null)
        }

        val targetCode = codeToPersist ?: return

        viewModelScope.launch {
            try {
                preferencesRepository.setBaseCurrency(targetCode)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                _selectionState.update { current ->
                    current.copy(
                        isSubmitting = false,
                        errorMessage = SAVE_ERROR_MESSAGE
                    )
                }
            }
        }
    }

    private fun buildQuickSelection(extraCurrency: Currency?): List<Currency> {
        val base = CurrencyLoader.defaultCurrencies
        return if (extraCurrency != null && base.none { it.code.equals(extraCurrency.code, ignoreCase = true) }) {
            base + extraCurrency
        } else {
            base
        }
    }

    companion object {
        const val SAVE_ERROR_MESSAGE = "No se pudo guardar tu moneda. Intenta de nuevo."
    }
}
