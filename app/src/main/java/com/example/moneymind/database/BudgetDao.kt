package com.example.moneymind.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.moneymind.Budget
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: Budget)

    @Query("SELECT * FROM budgets ORDER BY id DESC LIMIT 1")
    fun getCurrentBudget(): Flow<Budget?>

    @Query("DELETE FROM budgets")
    suspend fun clearAll()
} 