package com.example.remittance_tracker.data.repository

import com.example.remittance_tracker.data.local.TransactionDao
import com.example.remittance_tracker.data.model.FailedNotification
import com.example.remittance_tracker.data.model.Transaction
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val transactionDao: TransactionDao) {

    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val allFailedNotifications: Flow<List<FailedNotification>> = transactionDao.getAllFailedNotifications()

    suspend fun insertTransaction(transaction: Transaction): Long {
        return transactionDao.insertTransaction(transaction)
    }

    suspend fun isDuplicate(hash: String): Boolean {
        return transactionDao.isDuplicate(hash)
    }

    suspend fun insertFailedNotification(failed: FailedNotification) {
        transactionDao.insertFailedNotification(failed)
    }
}
