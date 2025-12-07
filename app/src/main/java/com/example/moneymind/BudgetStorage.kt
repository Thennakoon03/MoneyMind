package com.example.moneymind

import android.content.Context
import com.google.gson.Gson

object BudgetStorage {
    private const val PREFS_NAME = "budget_prefs"
    private const val KEY_BUDGET = "monthly_budget"

    fun saveBudget(context: Context, budget: Budget) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = Gson().toJson(budget)
        prefs.edit().putString(KEY_BUDGET, json).apply()
    }

    fun getCurrentBudget(context: Context): Budget? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_BUDGET, null)
        return if (json != null) Gson().fromJson(json, Budget::class.java) else null
    }
}
