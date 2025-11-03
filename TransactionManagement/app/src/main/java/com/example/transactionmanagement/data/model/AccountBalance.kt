package com.example.transactionmanagement.data.model

data class AccountBalance(
    val totalBalance: Double,
    val currency: String = "USD"
)
