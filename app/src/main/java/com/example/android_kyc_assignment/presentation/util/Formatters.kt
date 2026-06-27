package com.example.android_kyc_assignment.presentation.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Long.asMoney(currency: String): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))
    formatter.maximumFractionDigits = 0
    formatter.currency = runCatching { java.util.Currency.getInstance(currency) }.getOrNull()
    return formatter.format(this)
}

fun String.asDisplayDate(): String = runCatching {
    LocalDate.parse(this).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
}.getOrDefault(this)
