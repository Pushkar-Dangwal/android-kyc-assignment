package com.example.android_kyc_assignment.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_kyc_assignment.domain.model.BankBranch
import com.example.android_kyc_assignment.domain.model.CustomerAccount
import com.example.android_kyc_assignment.domain.repository.CustomerRepository
import com.example.android_kyc_assignment.domain.repository.IfscRepository
import com.example.android_kyc_assignment.presentation.model.ScreenState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AccountDetailsViewModel(
    private val accountId: Int,
    private val customerRepository: CustomerRepository,
    private val ifscRepository: IfscRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<ScreenState<AccountDetailsUiState>>(ScreenState.Loading)
    val uiState: StateFlow<ScreenState<AccountDetailsUiState>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = ScreenState.Loading
            val account = customerRepository.getAccount(accountId)
            if (account == null) {
                _uiState.value = ScreenState.Error("Account not found")
                return@launch
            }
            _uiState.value = ScreenState.Data(AccountDetailsUiState(account, ScreenState.Loading))
            val branch = ifscRepository.resolve(account.ifsc)
            val current = customerRepository.getAccount(accountId) ?: account
            _uiState.value = ScreenState.Data(
                AccountDetailsUiState(
                    account = current,
                    branch = branch.fold(
                        onSuccess = { ScreenState.Data(it) },
                        onFailure = { ScreenState.Error(it.message ?: "Unable to resolve IFSC") }
                    )
                )
            )
        }
    }

    fun completeKyc(selfiePath: String) {
        viewModelScope.launch {
            customerRepository.markVerified(accountId, selfiePath)
            load()
        }
    }
}

data class AccountDetailsUiState(
    val account: CustomerAccount,
    val branch: ScreenState<BankBranch>
)
