import android.content.Context
import com.example.moneymind.GsonProvider
import com.example.moneymind.Transaction
import com.google.gson.*
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type
import java.util.*

object TransactionStorage {
    private const val PREFS_NAME = "finance_tracker_prefs" // Use consistently
    private const val TRANSACTIONS_KEY = "transaction_data"

    fun saveTransactions(context: Context, transactions: List<Transaction>) {
        val sharedPref = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = GsonProvider.gson.toJson(transactions)
        sharedPref.edit().apply {
            putString(TRANSACTIONS_KEY, json)
            apply()
        }
    }

    fun loadTransactions(context: Context): List<Transaction> {
        val sharedPref = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = sharedPref.getString(TRANSACTIONS_KEY, null) ?: return emptyList()

        return try {
            val type = object : TypeToken<List<Transaction>>() {}.type
            GsonProvider.gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            // Clear corrupted data
            sharedPref.edit().remove(TRANSACTIONS_KEY).apply()
            emptyList()
        }
    }

    fun clearTransactions(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(TRANSACTIONS_KEY)
            .apply()
    }

    // New function to add a single transaction
    fun addTransaction(context: Context, transaction: Transaction) {
        val current = loadTransactions(context).toMutableList()
        current.add(transaction)
        saveTransactions(context, current)
    }

    /*private class DateSerializer : JsonSerializer<Date> {
        override fun serialize(
            src: Date,
            typeOfSrc: Type,
            context: JsonSerializationContext
        ): JsonElement {
            return JsonPrimitive(src.time)  // Store as timestamp
        }
    }

    private class DateDeserializer : JsonDeserializer<Date> {
        override fun deserialize(
            json: JsonElement,
            typeOfT: Type,
            context: JsonDeserializationContext
        ): Date {
            return Date(json.asLong)
        }
    }*/
}