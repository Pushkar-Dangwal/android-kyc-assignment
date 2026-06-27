package com.example.android_kyc_assignment.presentation.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_kyc_assignment.domain.model.AccountType
import com.example.android_kyc_assignment.domain.model.CustomerAccount
import com.example.android_kyc_assignment.domain.model.KycStatus
import com.example.android_kyc_assignment.domain.repository.CustomerRepository
import com.example.android_kyc_assignment.presentation.model.ScreenState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class AccountsViewModel(
    private val customerRepository: CustomerRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedType = MutableStateFlow<AccountType?>(null)
    private val selectedStatus = MutableStateFlow(KycStatus.Pending)
    private val loading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)

    val uiState = combine(
        customerRepository.observeAccounts(),
        query.debounce(250),
        selectedType,
        selectedStatus,
        loading
    ) { accounts, search, type, status, isLoading ->
        AccountsInputs(accounts, search, type, status, isLoading)
    }.combine(error) { inputs, message ->
        when {
            inputs.isLoading -> ScreenState.Loading
            message != null && inputs.accounts.isEmpty() -> ScreenState.Error(message)
            else -> ScreenState.Data(
                AccountsUiState(
                    accounts = inputs.accounts.filterBy(inputs.search, inputs.type, inputs.status),
                    selectedStatus = inputs.status,
                    selectedType = inputs.type,
                    query = inputs.search,
                    offlineMessage = message
                )
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ScreenState.Loading)

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            runCatching { customerRepository.refreshAccounts() }
                .onFailure { error.value = it.message ?: "Unable to load accounts" }
            loading.value = false
        }
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onTypeSelected(value: AccountType?) {
        selectedType.value = value
    }

    fun onStatusSelected(value: KycStatus) {
        selectedStatus.value = value
    }

    private fun List<CustomerAccount>.filterBy(
        search: String,
        type: AccountType?,
        status: KycStatus
    ): List<CustomerAccount> {
        val normalized = search.trim().lowercase()
        return filter { it.kycStatus == status }
            .filter { type == null || it.accountType == type }
            .filter {
                normalized.isBlank() ||
                    it.name.lowercase().contains(normalized) ||
                    it.accountNumber.lowercase().contains(normalized) ||
                    it.maskedAccountNumber.lowercase().contains(normalized)
            }
    }
}

data class AccountsUiState(
    val accounts: List<CustomerAccount>,
    val selectedStatus: KycStatus,
    val selectedType: AccountType?,
    val query: String,
    val offlineMessage: String?
)

private data class AccountsInputs(
    val accounts: List<CustomerAccount>,
    val search: String,
    val type: AccountType?,
    val status: KycStatus,
    val isLoading: Boolean
)
