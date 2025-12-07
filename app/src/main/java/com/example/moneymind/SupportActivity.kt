package com.example.moneymind

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SupportActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_support)

        val navHome = findViewById<LinearLayout>(R.id.navhome)
        val navBudget = findViewById<LinearLayout>(R.id.navbudget)
        val navProfile = findViewById<LinearLayout>(R.id.navprofile)
        val navSettings = findViewById<LinearLayout>(R.id.navsettings)

        navHome.setOnClickListener{
            startActivity(Intent(this,MainActivity::class.java))
        }

        navBudget.setOnClickListener{
            startActivity(Intent(this, SetBudgetActivity::class.java))
        }

        navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}