package com.example.transactionmanagement.data.model

import com.google.gson.annotations.SerializedName

data class ApiTransaction(
    @SerializedName("Description")
    val description: String,
    @SerializedName("Amount")
    val amount: Double,
    @SerializedName("Date")
    val date: String,
    @SerializedName("Type")
    val type: String
)
