package com.example.android_kyc_assignment.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.android_kyc_assignment.presentation.accounts.AccountsRoute
import com.example.android_kyc_assignment.presentation.details.AccountDetailsRoute

@Composable
fun KycNavHost(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "accounts") {
        composable("accounts") {
            AccountsRoute(
                darkTheme = darkTheme,
                onToggleTheme = onToggleTheme,
                onOpenAccount = { navController.navigate("details/$it") }
            )
        }
        composable(
            route = "details/{accountId}",
            arguments = listOf(navArgument("accountId") { type = NavType.StringType })
        ) { entry ->
            AccountDetailsRoute(
                accountId = checkNotNull(entry.arguments?.getString("accountId")).toInt(),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
