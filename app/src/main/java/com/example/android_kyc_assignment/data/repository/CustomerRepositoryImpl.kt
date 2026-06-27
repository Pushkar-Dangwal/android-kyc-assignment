package com.example.android_kyc_assignment.data.repository

import com.example.android_kyc_assignment.data.local.LocalCache
import com.example.android_kyc_assignment.data.mapper.toAccount
import com.example.android_kyc_assignment.data.remote.DummyJsonApi
import com.example.android_kyc_assignment.data.remote.dto.UsersResponseDto
import com.example.android_kyc_assignment.domain.model.CustomerAccount
import com.example.android_kyc_assignment.domain.repository.CustomerRepository
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CustomerRepositoryImpl(
    private val api: DummyJsonApi,
    private val cache: LocalCache,
    moshi: Moshi
) : CustomerRepository {
    private val adapter = moshi.adapter(UsersResponseDto::class.java)
    private val accounts = MutableStateFlow<List<CustomerAccount>>(emptyList())

    override fun observeAccounts(): Flow<List<CustomerAccount>> = accounts.asStateFlow()

    override suspend fun refreshAccounts() {
        val cached = cache.getString(LocalCache.KEY_USERS_JSON)
        val cachedAt = cache.getLong(LocalCache.KEY_USERS_CACHED_AT)
        val fresh = System.currentTimeMillis() - cachedAt < CACHE_TTL_MS
        if (cached != null && fresh) {
            accounts.value = mapAccounts(adapter.fromJson(cached))
            return
        }

        try {
            val response = api.users()
            cache.putString(LocalCache.KEY_USERS_JSON, adapter.toJson(response))
            cache.putLong(LocalCache.KEY_USERS_CACHED_AT, System.currentTimeMillis())
            accounts.value = mapAccounts(response)
        } catch (error: Exception) {
            if (cached != null) {
                accounts.value = mapAccounts(adapter.fromJson(cached))
            } else {
                throw error
            }
        }
    }

    override suspend fun getAccount(id: Int): CustomerAccount? {
        if (accounts.value.isEmpty()) refreshAccounts()
        return accounts.value.firstOrNull { it.id == id }
    }

    override suspend fun markVerified(id: Int, selfiePath: String) {
        cache.saveKycRecord(id, selfiePath)
        accounts.value = accounts.value.map {
            if (it.id == id) it.copy(
                kycStatus = com.example.android_kyc_assignment.domain.model.KycStatus.Verified,
                selfiePath = selfiePath
            ) else it
        }
    }

    private fun mapAccounts(response: UsersResponseDto?): List<CustomerAccount> {
        val selfies = cache.kycRecords().associate { it.customerId to it.selfiePath }
        return response?.users.orEmpty().map { it.toAccount(selfies[it.id]) }
    }

    companion object {
        private const val CACHE_TTL_MS = 1000L * 60L * 30L
    }
}
