package com.example.android_kyc_assignment.domain.repository

import com.example.android_kyc_assignment.domain.model.CustomerAccount
import kotlinx.coroutines.flow.Flow

interface CustomerRepository {
    fun observeAccounts(): Flow<List<CustomerAccount>>
    suspend fun refreshAccounts()
    suspend fun getAccount(id: Int): CustomerAccount?
    suspend fun markVerified(id: Int, selfiePath: String)
}
