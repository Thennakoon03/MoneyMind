package com.example.moneymind

import android.os.Bundle
import android.widget.Button
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.moneymind.viewmodel.TransactionViewModel
import com.example.moneymind.viewmodel.TransactionViewModelFactory
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class AllTransactionsActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TransactionAdapter
    private var allTransactions = mutableListOf<Transaction>()

    private val viewModel: TransactionViewModel by viewModels {
        TransactionViewModelFactory((application as MoneyMindApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_transactions)

        recyclerView = findViewById(R.id.rvAllTransactions)
        recyclerView.layoutManager = LinearLayoutManager(this)

        setupAdapter()
        setupObservers()
        setupFilterButtons()
    }

    private fun setupObservers() {
        viewModel.allTransactions.observe(this) { transactions ->
            allTransactions = transactions.toMutableList()
            adapter.submitList(transactions)
        }
    }

    private fun setupFilterButtons() {
        val btnShowIncome = findViewById<Button>(R.id.btnShowIncome)
        val btnShowExpense = findViewById<Button>(R.id.btnShowExpense)

        btnShowIncome.setOnClickListener {
            val filteredIncome = allTransactions.filter { it.type == "Income" }
            adapter.submitList(filteredIncome)
        }

        btnShowExpense.setOnClickListener {
            val filteredExpense = allTransactions.filter { it.type == "Expense" }
            adapter.submitList(filteredExpense)
        }
    }

    private fun setupAdapter() {
        adapter = TransactionAdapter { transactionToDelete ->
            lifecycleScope.launch {
                viewModel.delete(transactionToDelete)

                // Show a beautiful Snackbar with UNDO option
                Snackbar.make(
                    recyclerView,
                    "Transaction deleted",
                    Snackbar.LENGTH_LONG
                ).apply {
                    setAction("Undo") {
                        lifecycleScope.launch {
                            viewModel.insert(transactionToDelete)
                        }
                    }
                    setActionTextColor(ContextCompat.getColor(this@AllTransactionsActivity, R.color.red))
                    setBackgroundTint(ContextCompat.getColor(this@AllTransactionsActivity, R.color.lightGreen))
                    setTextColor(ContextCompat.getColor(this@AllTransactionsActivity, android.R.color.black))
                }.show()
            }
        }
        recyclerView.adapter = adapter
    }
}