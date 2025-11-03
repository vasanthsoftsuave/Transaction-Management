package com.example.transactionmanagement.data.model

import java.text.SimpleDateFormat
import java.util.*

object TransactionMapper {

    fun apiTransactionToEntity(
        apiTransaction: ApiTransaction,
        accountId: String
    ): Transaction {
        return Transaction(
            accountId = accountId,
            description = apiTransaction.description,
            amount = apiTransaction.amount,
            date = parseDate(apiTransaction.date),
            type = parseType(apiTransaction.type)
        )
    }

    private fun parseDate(dateString: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            sdf.parse(dateString)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    private fun parseType(typeString: String): TransactionType {
        return when (typeString.lowercase()) {
            "in" -> TransactionType.IN
            "out" -> TransactionType.OUT
            else -> TransactionType.OUT
        }
    }
}
