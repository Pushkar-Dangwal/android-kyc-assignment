package com.example.android_kyc_assignment.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.android_kyc_assignment.presentation.navigation.KycNavHost
import com.example.android_kyc_assignment.ui.theme.AndroidkycassignmentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val darkTheme = remember { mutableStateOf(false) }
            AndroidkycassignmentTheme(darkTheme = darkTheme.value, dynamicColor = false) {
                KycNavHost(
                    darkTheme = darkTheme.value,
                    onToggleTheme = { darkTheme.value = !darkTheme.value }
                )
            }
        }
    }
}
