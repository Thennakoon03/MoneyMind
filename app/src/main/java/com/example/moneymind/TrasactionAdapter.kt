package com.example.moneymind

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(
    private val onDelete: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    inner class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etTitle: TextView = itemView.findViewById(R.id.etTitle)
        val etAmount: TextView = itemView.findViewById(R.id.etAmount)
        val etCategory: TextView = itemView.findViewById(R.id.etCategory)
        val etDate: TextView = itemView.findViewById(R.id.etDate)
        val etType: TextView = itemView.findViewById(R.id.etType)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)
    }

    private class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = getItem(position)

        with(holder) {
            etTitle.text = transaction.title
            etAmount.text = "%.2f".format(transaction.amount)
            etCategory.text = transaction.category
            etDate.text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(transaction.date)
            etType.text = transaction.type

            val typeColor = if (transaction.type.equals("Income", ignoreCase = true))
                R.color.green else R.color.red
            etType.setTextColor(ContextCompat.getColor(itemView.context, typeColor))

            btnDelete.setOnClickListener { onDelete(transaction) }
        }
    }
}