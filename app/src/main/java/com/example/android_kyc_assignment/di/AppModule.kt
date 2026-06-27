package com.example.android_kyc_assignment.di

import com.example.android_kyc_assignment.data.local.LocalCache
import com.example.android_kyc_assignment.data.remote.DummyJsonApi
import com.example.android_kyc_assignment.data.remote.IfscApi
import com.example.android_kyc_assignment.data.repository.CustomerRepositoryImpl
import com.example.android_kyc_assignment.data.repository.IfscRepositoryImpl
import com.example.android_kyc_assignment.domain.repository.CustomerRepository
import com.example.android_kyc_assignment.domain.repository.IfscRepository
import com.example.android_kyc_assignment.presentation.accounts.AccountsViewModel
import com.example.android_kyc_assignment.presentation.details.AccountDetailsViewModel
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

val appModule = module {
    single {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }
    single {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()
    }
    single(named("dummy")) {
        Retrofit.Builder()
            .baseUrl("https://dummyjson.com/")
            .client(get())
            .addConverterFactory(MoshiConverterFactory.create(get()))
            .build()
    }
    single(named("ifsc")) {
        Retrofit.Builder()
            .baseUrl("https://ifsc.razorpay.com/")
            .client(get())
            .addConverterFactory(MoshiConverterFactory.create(get()))
            .build()
    }
    single { get<Retrofit>(named("dummy")).create(DummyJsonApi::class.java) }
    single { get<Retrofit>(named("ifsc")).create(IfscApi::class.java) }
    single { LocalCache(androidContext(), get()) }
    single<CustomerRepository> { CustomerRepositoryImpl(get(), get(), get()) }
    single<IfscRepository> { IfscRepositoryImpl(get(), get(), get()) }
    viewModel { AccountsViewModel(get()) }
    viewModel { parameters -> AccountDetailsViewModel(parameters.get(), get(), get()) }
}
