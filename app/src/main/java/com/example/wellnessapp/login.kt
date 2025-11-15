package com.example.wellnessapp

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class login : AppCompatActivity() {
    private lateinit var sharedPreferences: SharedPreferences
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        // Auto-login if already logged in
        if (sharedPreferences.getBoolean("isLoggedIn", false)) {
            navigateToMain()
            return
        }

        val passwordEditText = findViewById<EditText>(R.id.logPw)
        val showPasswordIcon = findViewById<ImageView>(R.id.pwshow)

        // Set default password transformation (hidden)
        passwordEditText.transformationMethod = PasswordTransformationMethod.getInstance()

        // Toggle password visibility when eye icon is clicked
        showPasswordIcon.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                // Show password
                passwordEditText.transformationMethod = HideReturnsTransformationMethod.getInstance()
                showPasswordIcon.setImageResource(R.drawable.eye)
            } else {
                // Hide password
                passwordEditText.transformationMethod = PasswordTransformationMethod.getInstance()
                showPasswordIcon.setImageResource(R.drawable.eye)
            }
            // Move cursor to the end of the text
            passwordEditText.setSelection(passwordEditText.text.length)
        }

        findViewById<TextView>(R.id.signupBtn).setOnClickListener {
            startActivity(Intent(this, register::class.java))
        }

        findViewById<Button>(R.id.logBtn).setOnClickListener {
            val name = findViewById<EditText>(R.id.logname).text.toString()
            val password = passwordEditText.text.toString()
            val rememberMe = findViewById<androidx.appcompat.widget.AppCompatRadioButton>(R.id.rememberBtn).isChecked

            if (validateLogin(name, password)) {
                val savedName = sharedPreferences.getString("userName", "")
                val savedPassword = sharedPreferences.getString("userPassword", "")

                if (name == savedName && password == savedPassword) {
                    with(sharedPreferences.edit()) {
                        putBoolean("isLoggedIn", true)
                        if (rememberMe) {
                            putBoolean("rememberMe", true)
                        }
                        apply()
                    }
                    navigateToMain()
                } else {
                    Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun validateLogin(name: String, password: String): Boolean {
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show()
            return false
        }
        if (password.isEmpty()) {
            Toast.makeText(this, "Please enter your password", Toast.LENGTH_SHORT).show()
            return false
        }
        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}