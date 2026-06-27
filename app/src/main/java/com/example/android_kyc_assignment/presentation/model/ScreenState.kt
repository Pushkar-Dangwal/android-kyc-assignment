package com.example.android_kyc_assignment.presentation.model

sealed interface ScreenState<out T> {
    data object Loading : ScreenState<Nothing>
    data class Error(val message: String) : ScreenState<Nothing>
    data class Data<T>(val value: T) : ScreenState<T>
}
