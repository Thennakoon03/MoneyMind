package com.example.moneymind

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.moneymind.database.AppDatabase
import com.example.moneymind.repository.BudgetRepository
import com.example.moneymind.viewmodel.BudgetViewModel
import com.example.moneymind.viewmodel.BudgetViewModelFactory
import es.dmoral.toasty.Toasty

class SetBudgetActivity : AppCompatActivity() {

    private val viewModel: BudgetViewModel by viewModels {
        BudgetViewModelFactory(BudgetRepository(AppDatabase.getDatabase(this).budgetDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_set_budget)

        // Request notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val etBudget = findViewById<EditText>(R.id.etBudget)
        val btnSave = findViewById<Button>(R.id.btnSaveBudget)

        val navHome = findViewById<LinearLayout>(R.id.navhome)
        val navBudget = findViewById<LinearLayout>(R.id.navbudget)
        val navProfile = findViewById<LinearLayout>(R.id.navprofile)
        val navSettings = findViewById<LinearLayout>(R.id.navsettings)

        btnSave.setOnClickListener {
            val amount = etBudget.text.toString().toDoubleOrNull()
            if (amount != null && amount > 0) {
                val budget = Budget(amount = amount)
                viewModel.insert(budget)
                Toasty.success(this, "Monthly budget set!", Toasty.LENGTH_SHORT).show()

                // Send notification
                sendBudgetNotification(amount)

                finish()
            } else {
                Toasty.error(this, "Enter a valid amount", Toasty.LENGTH_SHORT).show()
            }
        }

        // Navigation setup
        navHome.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        navBudget.setOnClickListener {
            // Already on budget screen
        }

        navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }

        navSettings.setOnClickListener {
            startActivity(Intent(this, SupportActivity::class.java))
            finish()
        }
    }

    private fun sendBudgetNotification(amount: Double) {
        val channelId = "budget_notification"
        val notificationId = 1

        // Create notification channel for Android 8.0 and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Budget Notifications"
            val descriptionText = "Notifications about budget updates"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        // Create an intent for when notification is tapped
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification
        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.notificationnew)
            .setContentTitle("Budget Updated")
            .setContentText("Your monthly budget has been set to $${String.format("%.2f", amount)}")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        // Show the notification
        try {
            with(NotificationManagerCompat.from(this)) {
                notify(notificationId, builder.build())
            }
        } catch (e: SecurityException) {
            // Handle the case where notification permission is not granted
            e.printStackTrace()
        }
    }
}
