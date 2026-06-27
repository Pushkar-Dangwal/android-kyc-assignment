package com.example.android_kyc_assignment.domain.repository

import com.example.android_kyc_assignment.domain.model.BankBranch

interface IfscRepository {
    suspend fun resolve(ifsc: String): Result<BankBranch>
}
