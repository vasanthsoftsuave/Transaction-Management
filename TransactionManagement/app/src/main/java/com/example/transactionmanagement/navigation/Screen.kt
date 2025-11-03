package com.example.transactionmanagement.navigation

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object AddTransaction : Screen("add_transaction/{accountId}") {
        fun createRoute(accountId: String) = "add_transaction/$accountId"
    }
}
