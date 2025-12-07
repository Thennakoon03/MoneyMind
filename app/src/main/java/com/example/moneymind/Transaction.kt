package com.example.moneymind

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable
import java.util.Date

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val type: String,
    val category: String,
    val date: Date
) : Serializable {
    // Add these for proper comparison
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Transaction

        if (title != other.title) return false
        if (amount != other.amount) return false
        if (type != other.type) return false
        if (category != other.category) return false
        if (date.time != other.date.time) return false

        return true
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + amount.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + category.hashCode()
        result = 31 * result + date.hashCode()
        return result
    }
}