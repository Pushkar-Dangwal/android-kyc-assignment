package com.example.android_kyc_assignment.data.repository

import com.example.android_kyc_assignment.data.local.LocalCache
import com.example.android_kyc_assignment.data.mapper.toBankBranch
import com.example.android_kyc_assignment.data.remote.IfscApi
import com.example.android_kyc_assignment.data.remote.dto.IfscDto
import com.example.android_kyc_assignment.domain.model.BankBranch
import com.example.android_kyc_assignment.domain.repository.IfscRepository
import com.squareup.moshi.Moshi

class IfscRepositoryImpl(
    private val api: IfscApi,
    private val cache: LocalCache,
    moshi: Moshi
) : IfscRepository {
    private val adapter = moshi.adapter(IfscDto::class.java)

    override suspend fun resolve(ifsc: String): Result<BankBranch> = runCatching {
        val jsonKey = jsonKey(ifsc)
        val timeKey = timeKey(ifsc)
        val cached = cache.getString(jsonKey)
        val fresh = System.currentTimeMillis() - cache.getLong(timeKey) < CACHE_TTL_MS
        if (cached != null && fresh) return@runCatching adapter.fromJson(cached)!!.toBankBranch()

        try {
            val response = api.resolve(ifsc)
            cache.putString(jsonKey, adapter.toJson(response))
            cache.putLong(timeKey, System.currentTimeMillis())
            response.toBankBranch()
        } catch (error: Exception) {
            if (cached != null) adapter.fromJson(cached)!!.toBankBranch() else throw error
        }
    }

    private fun jsonKey(ifsc: String) = "ifsc_json_$ifsc"

    private fun timeKey(ifsc: String) = "ifsc_cached_at_$ifsc"

    companion object {
        private const val CACHE_TTL_MS = 1000L * 60L * 60L * 24L
    }
}
