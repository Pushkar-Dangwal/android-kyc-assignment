package com.example.android_kyc_assignment

import android.app.Application
import com.example.android_kyc_assignment.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin


class KycBankingApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@KycBankingApp)
            modules(appModule)
        }
    }
}
