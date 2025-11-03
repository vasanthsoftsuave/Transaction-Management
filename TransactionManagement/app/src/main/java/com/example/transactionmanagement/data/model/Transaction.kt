package com.example.transactionmanagement.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountId: String,
    val description: String,
    val amount: Double,
    val date: Long,
    val type: TransactionType
)

enum class TransactionType {
    IN,
    OUT
}
