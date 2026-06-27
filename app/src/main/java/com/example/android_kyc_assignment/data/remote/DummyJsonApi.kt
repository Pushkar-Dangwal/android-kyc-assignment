package com.example.android_kyc_assignment.data.remote

import com.example.android_kyc_assignment.data.remote.dto.UsersResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface DummyJsonApi {
    @GET("users")
    suspend fun users(
        @Query("limit") limit: Int = 30,
        @Query("select") select: String = "id,firstName,lastName,image,birthDate,gender,address,email,phone,bank"
    ): UsersResponseDto
}
