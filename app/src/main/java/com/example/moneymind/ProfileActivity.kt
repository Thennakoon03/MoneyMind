package com.example.moneymind

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import es.dmoral.toasty.Toasty

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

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

        navSettings.setOnClickListener {
            startActivity(Intent(this, SupportActivity::class.java))
        }
    }
}