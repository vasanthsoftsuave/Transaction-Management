package com.example.transactionmanagement.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.transactionmanagement.ui.addtransaction.AddTransactionScreen
import com.example.transactionmanagement.ui.dashboard.DashboardScreen
import com.example.transactionmanagement.ui.dashboard.DashboardViewModel

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            val dashboardViewModel: DashboardViewModel = hiltViewModel()
            val currentAccountId by dashboardViewModel.currentAccountId.collectAsState()

            DashboardScreen(
                onAddTransactionClick = {
                    currentAccountId?.let { accountId ->
                        navController.navigate(Screen.AddTransaction.createRoute(accountId))
                    }
                }
            )
        }

        composable(
            route = Screen.AddTransaction.route,
            arguments = listOf(
                navArgument("accountId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val accountId = backStackEntry.arguments?.getString("accountId") ?: ""
            AddTransactionScreen(
                accountId = accountId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
