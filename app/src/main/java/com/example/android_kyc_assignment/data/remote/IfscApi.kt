package com.example.android_kyc_assignment.data.remote

import com.example.android_kyc_assignment.data.remote.dto.IfscDto
import retrofit2.http.GET
import retrofit2.http.Path

interface IfscApi {
    @GET("{ifsc}")
    suspend fun resolve(@Path("ifsc") ifsc: String): IfscDto
}
