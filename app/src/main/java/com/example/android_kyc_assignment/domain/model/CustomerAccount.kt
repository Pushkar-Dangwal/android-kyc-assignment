package com.example.android_kyc_assignment.domain.model

data class CustomerAccount(
    val id: Int,
    val name: String,
    val avatarUrl: String,
    val dateOfBirth: String,
    val nationality: String,
    val address: String,
    val email: String,
    val phone: String,
    val accountNumber: String,
    val currency: String,
    val balance: Long,
    val ifsc: String,
    val accountType: AccountType,
    val kycStatus: KycStatus,
    val selfiePath: String?
) {
    val maskedAccountNumber: String
        get() = accountNumber.takeLast(4).padStart(8, '*')
}
