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

class register : AppCompatActivity() {
    private lateinit var sharedPreferences: SharedPreferences
    private var isPassword1Visible = false
    private var isPassword2Visible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        val passwordEditText = findViewById<EditText>(R.id.pw)
        val confirmPasswordEditText = findViewById<EditText>(R.id.rePw)
        val showPasswordIcon1 = findViewById<ImageView>(R.id.showpw)
        val showPasswordIcon2 = findViewById<ImageView>(R.id.reShowpw)

        // Set default password transformation (hidden)
        passwordEditText.transformationMethod = PasswordTransformationMethod.getInstance()
        confirmPasswordEditText.transformationMethod = PasswordTransformationMethod.getInstance()

        // Toggle password visibility for first password field
        showPasswordIcon1.setOnClickListener {
            isPassword1Visible = !isPassword1Visible
            togglePasswordVisibility(passwordEditText, showPasswordIcon1, isPassword1Visible)
        }

        // Toggle password visibility for confirm password field
        showPasswordIcon2.setOnClickListener {
            isPassword2Visible = !isPassword2Visible
            togglePasswordVisibility(confirmPasswordEditText, showPasswordIcon2, isPassword2Visible)
        }

        findViewById<TextView>(R.id.signinBtn).setOnClickListener {
            startActivity(Intent(this, login::class.java))
            finish()
        }

        findViewById<Button>(R.id.regBtn).setOnClickListener {
            val name = findViewById<EditText>(R.id.regname).text.toString()
            val email = findViewById<EditText>(R.id.regmail).text.toString()
            val password = passwordEditText.text.toString()
            val confirmPassword = confirmPasswordEditText.text.toString()

            if (validateRegistration(name, email, password, confirmPassword)) {
                with(sharedPreferences.edit()) {
                    putString("userName", name)
                    putString("userEmail", email)
                    putString("userPassword", password)
                    putBoolean("isLoggedIn", true)
                    apply()
                }
                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show()
                navigateToHome()
            }
        }
    }

    private fun togglePasswordVisibility(
        editText: EditText,
        icon: ImageView,
        isVisible: Boolean
    ) {
        if (isVisible) {
            editText.transformationMethod = HideReturnsTransformationMethod.getInstance()
            icon.setImageResource(R.drawable.eye)
        } else {
            editText.transformationMethod = PasswordTransformationMethod.getInstance()
            icon.setImageResource(R.drawable.eye)
        }
        // Move cursor to the end of the text
        editText.setSelection(editText.text.length)
    }

    private fun validateRegistration(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show()
            return false
        }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()
            return false
        }
        if (password.isEmpty() || password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return false
        }
        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun navigateToHome() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}