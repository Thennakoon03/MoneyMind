package com.example.moneymind

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.moneymind.util.GsonProvider
import com.example.moneymind.viewmodel.TransactionViewModel
import com.example.moneymind.viewmodel.TransactionViewModelFactory
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BackupActivity : AppCompatActivity() {
    private lateinit var createDocumentLauncher: ActivityResultLauncher<String>
    private lateinit var openDocumentLauncher: ActivityResultLauncher<Array<String>>

    private val viewModel: TransactionViewModel by viewModels {
        TransactionViewModelFactory((application as MoneyMindApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_backup)

            val exportBtn = findViewById<Button>(R.id.btn_export)
            val importBtn = findViewById<Button>(R.id.btn_import)

            setupLaunchers()
            
            // Observe transactions to ensure data is loaded
            viewModel.allTransactions.observe(this) { transactions ->
                Log.d("BackupActivity", "Transactions updated: ${transactions.size} items")
            }
            
            exportBtn.setOnClickListener { exportData() }
            importBtn.setOnClickListener { importData() }

        } catch (e: Exception) {
            Log.e("BackupActivity", "Initialization failed", e)
            showToast("Failed to initialize backup")
            finish()
        }
        setupNavigation()
    }

    private fun setupNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.navhome)
        val navBudget = findViewById<LinearLayout>(R.id.navbudget)
        val navProfile = findViewById<LinearLayout>(R.id.navprofile)
        val navSettings = findViewById<LinearLayout>(R.id.navsettings)
        val navbackup = findViewById<LinearLayout>(R.id.navbackup)

        navHome.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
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

    private fun setupLaunchers() {
        createDocumentLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            uri?.let {
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        exportTransactionsToJson(it)
                        withContext(Dispatchers.Main) {
                            showToast("Backup created successfully")
                        }
                    } catch (e: Exception) {
                        Log.e("BackupActivity", "Export failed", e)
                        withContext(Dispatchers.Main) {
                            showToast("Export failed: ${e.localizedMessage}")
                        }
                    }
                }
            }
        }

        openDocumentLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        importTransactionsFromJson(it)
                        withContext(Dispatchers.Main) {
                            showToast("Data restored successfully")
                        }
                    } catch (e: Exception) {
                        Log.e("BackupActivity", "Import failed", e)
                        withContext(Dispatchers.Main) {
                            showToast("Import failed: ${e.localizedMessage}")
                        }
                    }
                }
            }
        }
    }

    private fun exportData() {
        val fileName = "MoneyMind_Backup_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"
        createDocumentLauncher.launch(fileName)
    }

    private fun importData() {
        openDocumentLauncher.launch(arrayOf("application/json"))
    }

    private suspend fun exportTransactionsToJson(uri: Uri) {
        val transactions = viewModel.allTransactions.value
        if (transactions.isNullOrEmpty()) {
            throw IllegalStateException("No transactions to backup")
        }

        val backupData = mapOf(
            "version" to 1,
            "createdAt" to SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
            "transactions" to transactions
        )

        withContext(Dispatchers.IO) {
            try {
                contentResolver.openOutputStream(uri)?.use { outputStream ->
                    val jsonString = GsonProvider.gson.toJson(backupData)
                    outputStream.write(jsonString.toByteArray())
                } ?: throw IOException("Could not create backup file")
            } catch (e: Exception) {
                Log.e("BackupActivity", "Failed to write backup file", e)
                throw IOException("Failed to create backup file: ${e.message}")
            }
        }
    }

    private suspend fun importTransactionsFromJson(uri: Uri) {
        withContext(Dispatchers.IO) {
            try {
                // Read the file content
                val jsonString = contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader().use { it.readText() }
                } ?: throw IOException("Could not read backup file")

                // Log the JSON content for debugging
                Log.d("BackupActivity", "Read JSON content: $jsonString")

                // Parse the backup data
                val backupData = try {
                    GsonProvider.gson.fromJson<Map<String, Any>>(
                        jsonString,
                        object : TypeToken<Map<String, Any>>() {}.type
                    ) ?: throw IllegalArgumentException("Invalid backup file format")
                } catch (e: JsonSyntaxException) {
                    Log.e("BackupActivity", "JSON parsing error", e)
                    throw IllegalArgumentException("Invalid JSON format in backup file: ${e.message}")
                }

                // Extract and parse transactions
                val transactionsJson = backupData["transactions"] ?: throw IllegalArgumentException("No transactions found in backup")
                val transactions = try {
                    GsonProvider.gson.fromJson<List<Transaction>>(
                        GsonProvider.gson.toJson(transactionsJson),
                        object : TypeToken<List<Transaction>>() {}.type
                    ) ?: throw IllegalArgumentException("Failed to parse transactions")
                } catch (e: JsonSyntaxException) {
                    Log.e("BackupActivity", "Transaction parsing error", e)
                    throw IllegalArgumentException("Failed to parse transactions: ${e.message}")
                }

                if (transactions.isEmpty()) {
                    throw IllegalArgumentException("Backup file contains no transactions")
                }

                // Clear existing data and insert new transactions
                viewModel.clearAll()
                transactions.forEach { transaction ->
                    viewModel.insert(transaction)
                }

                Log.d("BackupActivity", "Successfully imported ${transactions.size} transactions")
            } catch (e: Exception) {
                Log.e("BackupActivity", "Restore failed", e)
                throw e
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}