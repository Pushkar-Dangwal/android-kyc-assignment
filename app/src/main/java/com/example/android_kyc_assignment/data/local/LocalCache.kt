package com.example.android_kyc_assignment.data.local

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

class LocalCache(
    context: Context,
    private val moshi: Moshi
) {
    private val prefs = context.getSharedPreferences("kyc_cache", Context.MODE_PRIVATE)
    private val kycAdapter = moshi.adapter<List<KycRecord>>(
        Types.newParameterizedType(List::class.java, KycRecord::class.java)
    )

    fun getString(key: String): String? = prefs.getString(key, null)

    fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun getLong(key: String): Long = prefs.getLong(key, 0L)

    fun putLong(key: String, value: Long) {
        prefs.edit().putLong(key, value).apply()
    }

    fun kycRecords(): List<KycRecord> {
        val raw = prefs.getString(KEY_KYC, null) ?: return emptyList()
        return kycAdapter.fromJson(raw).orEmpty()
    }

    fun saveKycRecord(customerId: Int, selfiePath: String) {
        val updated = kycRecords()
            .filterNot { it.customerId == customerId }
            .plus(KycRecord(customerId, selfiePath))
        prefs.edit().putString(KEY_KYC, kycAdapter.toJson(updated)).apply()
    }

    companion object {
        const val KEY_USERS_JSON = "users_json"
        const val KEY_USERS_CACHED_AT = "users_cached_at"
        private const val KEY_KYC = "kyc_records"
    }
}

data class KycRecord(
    val customerId: Int,
    val selfiePath: String
)
