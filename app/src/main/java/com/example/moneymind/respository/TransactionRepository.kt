package com.example.moneymind.respository

import com.example.moneymind.Transaction
import com.example.moneymind.database.TransactionDao
import kotlinx.coroutines.flow.Flow

class TransactionRepository (private val transactionDao: TransactionDao) {
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()

    suspend fun insert(transaction: Transaction) = transactionDao.insert(transaction)
    suspend fun update(transaction: Transaction) = transactionDao.update(transaction)
    suspend fun delete(transaction: Transaction) = transactionDao.delete(transaction)
    suspend fun clearAll() = transactionDao.clearAll()
}