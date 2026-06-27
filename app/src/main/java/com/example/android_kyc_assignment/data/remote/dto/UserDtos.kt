package com.example.android_kyc_assignment.data.remote.dto

import com.squareup.moshi.Json

data class UsersResponseDto(
    val users: List<UserDto>
)

data class UserDto(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val image: String,
    val birthDate: String,
    val gender: String?,
    val address: AddressDto,
    val email: String,
    val phone: String,
    val bank: BankDto
)

data class AddressDto(
    val address: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val country: String?
)

data class BankDto(
    @Json(name = "iban") val iban: String,
    @Json(name = "cardNumber") val cardNumber: String?,
    @Json(name = "cardType") val cardType: String?,
    val currency: String
)
