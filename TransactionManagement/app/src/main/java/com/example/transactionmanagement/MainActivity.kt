package com.example.transactionmanagement

import android.os.Bundle
import com.example.transactionmanagement.navigation.NavGraph
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.transactionmanagement.ui.theme.TransactionManagementTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TransactionManagementTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
                }

        }
    }
}
