package com.example.moneymind

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.moneymind.database.AppDatabase
import com.example.moneymind.databinding.ActivityMainBinding
import com.example.moneymind.repository.BudgetRepository
import com.example.moneymind.viewmodel.BudgetViewModel
import com.example.moneymind.viewmodel.BudgetViewModelFactory
import com.example.moneymind.viewmodel.TransactionViewModel
import com.example.moneymind.viewmodel.TransactionViewModelFactory
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var recyclerView: RecyclerView
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var pieChart: PieChart
    private var transactionList = mutableListOf<Transaction>()

    private val transactionViewModel by viewModels<TransactionViewModel> {
        TransactionViewModelFactory((application as MoneyMindApplication).repository)
    }

    private val budgetViewModel by viewModels<BudgetViewModel> {
        BudgetViewModelFactory((application as MoneyMindApplication).budgetRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recyclerView = findViewById(R.id.rvRecentTransactions)
        recyclerView.layoutManager = LinearLayoutManager(this)
        pieChart = findViewById(R.id.pieChart)

        val btnAddIncome = findViewById<Button>(R.id.btnAddIncome)
        val btnAddExpense = findViewById<Button>(R.id.btnAddExpense)
        val viewAllTransBtn = findViewById<Button>(R.id.viewAllTransBtn)

        setupObservers()

        btnAddIncome.setOnClickListener {
            val intent = Intent(this, AddTransactionActivity::class.java)
            intent.putExtra("TYPE", "Income")
            startActivity(intent)
        }

        btnAddExpense.setOnClickListener {
            lifecycleScope.launch {
                val transactions = transactionViewModel.allTransactions.value ?: emptyList()
                val income = transactions.filter { it.type == "Income" }.sumOf { it.amount }
                val expense = transactions.filter { it.type == "Expense" }.sumOf { it.amount }
                val balance = income - expense

                val intent = Intent(this@MainActivity, AddTransactionActivity::class.java)
                intent.putExtra("TYPE", "Expense")
                intent.putExtra("CURRENT_BALANCE", balance)
                startActivity(intent)
            }
        }

        viewAllTransBtn.setOnClickListener {
            startActivity(Intent(this, AllTransactionsActivity::class.java))
        }

        setupNavigation()
    }

    private fun setupObservers() {
        transactionViewModel.allTransactions.observe(this) { transactions ->
            transactionList = transactions.take(3).toMutableList()
            transactionAdapter = TransactionAdapter { /* No delete in home */ }
            transactionAdapter.submitList(transactionList)
            recyclerView.adapter = transactionAdapter
            updateBalanceDisplay(transactions)
            updateExpensePieChart(transactions)
        }

        budgetViewModel.currentBudget.observe(this) { budget ->
            updateBudgetDisplay(budget)
        }
    }

    private fun setupNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.navhome)
        val navBudget = findViewById<LinearLayout>(R.id.navbudget)
        val navProfile = findViewById<LinearLayout>(R.id.navprofile)
        val navSettings = findViewById<LinearLayout>(R.id.navsettings)
        val navbackup = findViewById<LinearLayout>(R.id.navbackup)

        navHome.setOnClickListener {
            // Already on home screen
        }

        navBudget.setOnClickListener {
            startActivity(Intent(this, SetBudgetActivity::class.java))
        }

        navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        navSettings.setOnClickListener {
            startActivity(Intent(this, SupportActivity::class.java))
        }

        navbackup.setOnClickListener {
            startActivity(Intent(this, BackupActivity::class.java))
        }
    }

    private fun updateBalanceDisplay(transactions: List<Transaction>) {
        val income = transactions.filter { it.type == "Income" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "Expense" }.sumOf { it.amount }
        val balance = income - expense

        val balanceTextView = findViewById<TextView>(R.id.balanceAmt)
        balanceTextView.text = String.format("%.2f", balance)
    }

    private fun updateExpensePieChart(transactions: List<Transaction>) {
        val expenseCategories = transactions
            .filter { it.type == "Expense" }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val pieEntries = ArrayList<PieEntry>()
        expenseCategories.forEach { (category, amount) ->
            pieEntries.add(PieEntry(amount.toFloat(), category))
        }

        val pieDataSet = PieDataSet(pieEntries, "Expense Categories")
        pieDataSet.colors = ColorTemplate.COLORFUL_COLORS.toList()

        val pieData = PieData(pieDataSet)

        pieChart.data = pieData
        pieChart.setUsePercentValues(true)
        pieChart.setEntryLabelTextSize(12f)
        pieChart.setDrawHoleEnabled(false)
        pieChart.description.isEnabled = false
        pieChart.invalidate()
    }

    private fun updateBudgetDisplay(budget: Budget?) {
        val budgetAmtTextView = findViewById<TextView>(R.id.budgetAmt)
        val spentAmtTextView = findViewById<TextView>(R.id.spentAmt)
        val progressBar = findViewById<ProgressBar>(R.id.progressBarBudget)

        if (budget != null) {
            budgetAmtTextView.text = String.format("%.2f", budget.amount)

            // Calculate monthly expenses
            lifecycleScope.launch {
                val calendar = Calendar.getInstance()
                val currentMonth = calendar.get(Calendar.MONTH) + 1
                val currentYear = calendar.get(Calendar.YEAR)

                val transactions = transactionViewModel.allTransactions.value ?: emptyList()
                val monthlyExpenses = transactions
                    .filter { it.type == "Expense" }
                    .filter { transaction ->
                        val cal = Calendar.getInstance().apply {
                            time = transaction.date
                        }
                        (cal.get(Calendar.MONTH) + 1 == currentMonth) &&
                                (cal.get(Calendar.YEAR) == currentYear)
                    }
                    .sumOf { it.amount }

                spentAmtTextView.text = String.format("%.2f", monthlyExpenses)

                // Update progress bar
                val progress = ((monthlyExpenses / budget.amount) * 100).toInt()
                progressBar.progress = progress.coerceIn(0, 100)

                // Update progress bar color based on spending
                val colorResId = when {
                    progress >= 90 -> R.color.red
                    progress >= 75 -> R.color.yellow
                    else -> R.color.green
                }
                progressBar.progressTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this@MainActivity, colorResId)
                )
            }
        } else {
            budgetAmtTextView.text = "0.00"
            spentAmtTextView.text = "0.00"
            progressBar.progress = 0
        }
    }
}
