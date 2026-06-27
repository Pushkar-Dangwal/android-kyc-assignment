package com.example.android_kyc_assignment.domain.model

data class BankBranch(
    val ifsc: String,
    val bank: String,
    val branch: String,
    val city: String,
    val state: String,
    val micr: String?
)
