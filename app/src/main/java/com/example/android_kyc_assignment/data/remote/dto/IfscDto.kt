package com.example.android_kyc_assignment.data.remote.dto

import com.squareup.moshi.Json

data class IfscDto(
    @Json(name = "IFSC") val ifsc: String,
    @Json(name = "BANK") val bank: String,
    @Json(name = "BRANCH") val branch: String,
    @Json(name = "CITY") val city: String,
    @Json(name = "STATE") val state: String,
    @Json(name = "MICR") val micr: String?
)
