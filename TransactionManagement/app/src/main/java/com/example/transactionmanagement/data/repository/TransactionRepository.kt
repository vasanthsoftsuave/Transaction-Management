package com.example.transactionmanagement.data.repository

import com.example.transactionmanagement.data.local.TransactionDao
import com.example.transactionmanagement.data.model.Transaction
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    fun getTransactionsByAccountId(accountId: String): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByAccountId(accountId)
    }

    suspend fun insertTransaction(transaction: Transaction): Long {
        return transactionDao.insertTransaction(transaction)
    }

    suspend fun insertTransactions(transactions: List<Transaction>) {
        transactions.forEach { transaction ->
            transactionDao.insertTransaction(transaction)
        }
    }

    suspend fun deleteTransactionsByAccountId(accountId: String) {
        transactionDao.deleteTransactionsByAccountId(accountId)
    }
}
