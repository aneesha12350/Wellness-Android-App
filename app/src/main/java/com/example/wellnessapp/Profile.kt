package com.example.wellnessapp

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

class Profile : AppCompatActivity() {
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        if (!sharedPreferences.getBoolean("isLoggedIn", false)) {
            redirectToLogin()
            return
        }

        setupViews()
        setupBottomNavigation()
    }

    private fun setupViews() {
        val userName = sharedPreferences.getString("userName", "") ?: ""
        val userEmail = sharedPreferences.getString("userEmail", "") ?: ""

        findViewById<EditText>(R.id.userName).setText(userName)
        findViewById<EditText>(R.id.userEmail).setText(userEmail)

        findViewById<ImageView>(R.id.backArrow).setOnClickListener {
            finish()
        }

        findViewById<CardView>(R.id.logoutCardView).setOnClickListener {
            with(sharedPreferences.edit()) {
                putBoolean("isLoggedIn", false)
                apply()
            }
            redirectToLogin()
        }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nvg)
        bottomNav.selectedItemId = R.id.nav_profile // highlight profile tab

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_habits -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    true
                }
                R.id.nav_mood -> {
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        putExtra("openFragment", "mood")
                    })
                    true
                }
                R.id.nav_step -> {
                    startActivity(Intent(this, SensorActivity::class.java))
                    true
                }
                R.id.nav_profile -> true // already here
                R.id.nav_settings -> {
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        putExtra("openFragment", "settings")
                    })
                    true
                }
                else -> false
            }
        }
    }

    private fun redirectToLogin() {
        startActivity(Intent(this, login::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
