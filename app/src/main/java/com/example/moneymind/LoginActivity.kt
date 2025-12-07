package com.example.moneymind

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {
    private lateinit var usernameInputLayout: TextInputLayout
    private lateinit var passwordInputLayout: TextInputLayout
    private lateinit var loginButton: Button
    private lateinit var signUpButton: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        usernameInputLayout = findViewById(R.id.tiluser)
        passwordInputLayout = findViewById(R.id.tilpwd)
        loginButton = findViewById(R.id.loginButton)


        loginButton.setOnClickListener {
            val username = usernameInputLayout.editText?.text.toString()
            val password = passwordInputLayout.editText?.text.toString()

            if (areFieldsFilled(username, password)) {
                if (username == "johnDave" && password == "1234") {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show()
            }
        }

    }

    private fun areFieldsFilled(username: String, password: String): Boolean {
        return username.isNotEmpty() && password.isNotEmpty()
    }
}