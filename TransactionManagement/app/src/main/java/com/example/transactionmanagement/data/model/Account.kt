package com.example.transactionmanagement.data.model

import com.google.gson.annotations.SerializedName

data class Account(
    val id: String,
    val name: String,
    val type: AccountType,
    val balance: AccountBalance,
    val transactions: List<ApiTransaction>? = null
)

enum class AccountType {
    @SerializedName("PRIMARY")
    PRIMARY,

    @SerializedName("SECONDARY")
    SECONDARY,

    @SerializedName("EXPENSE")
    EXPENSE
}
