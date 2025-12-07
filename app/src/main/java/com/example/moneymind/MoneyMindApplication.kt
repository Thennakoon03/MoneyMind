package com.example.moneymind

import android.app.Application
import com.example.moneymind.database.AppDatabase
import com.example.moneymind.repository.BudgetRepository
import com.example.moneymind.respository.TransactionRepository

class MoneyMindApplication : Application() {
    private val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { TransactionRepository(database.transactionDao()) }
    val budgetRepository by lazy { BudgetRepository(database.budgetDao()) }
} 