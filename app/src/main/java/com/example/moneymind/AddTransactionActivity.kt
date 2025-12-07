package com.example.moneymind

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.moneymind.databinding.ActivityAddTransactionBinding
import com.example.moneymind.respository.TransactionRepository
import com.example.moneymind.viewmodel.TransactionViewModel
import com.example.moneymind.viewmodel.TransactionViewModelFactory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddTransactionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTransactionBinding
    private var selectedDate: Date? = null
    private var currentBalance: Double = 0.0

    // Initialize ViewModel
    private val viewModel: TransactionViewModel by viewModels {
        val app = application as MoneyMindApplication
        TransactionViewModelFactory(app.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentBalance = intent.getDoubleExtra("CURRENT_BALANCE", 0.0)

        setupTypeSpinner()
        setupDatePicker()
        setupSaveButton()

        val defaultType = intent.getStringExtra("TYPE")
        val position = if (defaultType == "Expense") 1 else 0
        binding.spnType.setSelection(position)
    }

    private fun setupTypeSpinner() {
        val types = listOf("Income", "Expense")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnType.adapter = adapter
    }

    private fun setupDatePicker() {
        binding.etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    selectedDate = calendar.time
                    val formatted = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        .format(selectedDate!!)
                    binding.etDate.setText(formatted)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupSaveButton() {
        binding.formAddBtn.setOnClickListener {
            if (validateInputs()) {
                val transaction = createTransaction()
                // Insert transaction using ViewModel
                viewModel.insert(transaction)
                Toast.makeText(this, "Transaction saved", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true

        val title = binding.etTitle.text.toString().trim()
        val amountText = binding.etAmount.text.toString().trim()
        val type = binding.spnType.selectedItem.toString()

        if (title.isEmpty()) {
            binding.tilTitle.error = "Title required"
            isValid = false
        } else {
            binding.tilTitle.error = null
        }

        val amount = amountText.toDoubleOrNull()
        if (amount == null) {
            binding.tilAmount.error = "Valid amount required"
            isValid = false
        } else if (amount <= 0) {
            binding.tilAmount.error = "Amount must be greater than 0"
            isValid = false
        } else if (type == "Expense" && amount > currentBalance) {
            binding.tilAmount.error = null
            Toast.makeText(this, "Not enough balance for this expense", Toast.LENGTH_LONG).show()
            isValid = false
        } else {
            binding.tilAmount.error = null
        }

        return isValid
    }

    private fun createTransaction(): Transaction {
        return Transaction(
            title = binding.etTitle.text.toString(),
            amount = binding.etAmount.text.toString().toDouble(),
            type = binding.spnType.selectedItem.toString(),
            category = binding.etCategory.text.toString(),
            date = selectedDate ?: Date()
        )
    }
}