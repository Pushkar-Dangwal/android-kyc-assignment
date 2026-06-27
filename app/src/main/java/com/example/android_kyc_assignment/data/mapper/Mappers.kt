package com.example.android_kyc_assignment.data.mapper

import com.example.android_kyc_assignment.data.remote.dto.IfscDto
import com.example.android_kyc_assignment.data.remote.dto.UserDto
import com.example.android_kyc_assignment.domain.model.AccountType
import com.example.android_kyc_assignment.domain.model.BankBranch
import com.example.android_kyc_assignment.domain.model.CustomerAccount
import com.example.android_kyc_assignment.domain.model.KycStatus
import kotlin.math.absoluteValue

private val ifscPool = listOf("HDFC0CAGSBK", "SBIN0000001", "ICIC0000001", "PUNB0244200", "UTIB0000001")
private val accountTypes = AccountType.entries

fun UserDto.toAccount(selfiePath: String?): CustomerAccount {
    val cityLine = listOf(address.address, address.city, address.state, address.postalCode)
        .filter { it.isNotBlank() }
        .joinToString(", ")
    return CustomerAccount(
        id = id,
        name = "$firstName $lastName",
        avatarUrl = image,
        dateOfBirth = birthDate,
        nationality = address.country ?: "India",
        address = cityLine,
        email = email,
        phone = phone,
        accountNumber = bank.iban,
        currency = bank.currency.ifBlank { "INR" },
        balance = seededBalance(id),
        ifsc = ifscPool[id % ifscPool.size],
        accountType = accountTypes[id % accountTypes.size],
        kycStatus = if (selfiePath == null) KycStatus.Pending else KycStatus.Verified,
        selfiePath = selfiePath
    )
}

fun IfscDto.toBankBranch(): BankBranch = BankBranch(
    ifsc = ifsc,
    bank = bank,
    branch = branch,
    city = city,
    state = state,
    micr = micr
)

private fun seededBalance(id: Int): Long {
    val seed = (id * 48271L + 114_209L).absoluteValue
    return 8_000L + seed % 240_000L
}
