package com.example.moneymind.repository

import com.example.moneymind.Budget
import com.example.moneymind.database.BudgetDao
import kotlinx.coroutines.flow.Flow

class BudgetRepository(private val budgetDao: BudgetDao) {
    val currentBudget: Flow<Budget?> = budgetDao.getCurrentBudget()

    suspend fun insert(budget: Budget) = budgetDao.insert(budget)
    suspend fun clearAll() = budgetDao.clearAll()
} 