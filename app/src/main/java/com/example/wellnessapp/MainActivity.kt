package com.example.wellnessapp

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.wellnessapp.fragments.*

class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var sharedPreferences: SharedPreferences
    private var currentMoodFragment: Fragment? = null

    // Card views for dashboard
    private lateinit var habitsCard: CardView
    private lateinit var moodCard: CardView
    private lateinit var stepCard: CardView
    private lateinit var profileCard: CardView
    private lateinit var welcomeText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Setup custom toolbar
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        // Check if user is logged in
        if (isUserLoggedIn()) {
            showMainApp()
        } else {
            redirectToLogin()
        }
    }

    override fun onResume() {
        super.onResume()
        // Check login status when returning from login/register activities
        if (isUserLoggedIn()) {
            showMainApp()
        }
    }

    private fun isUserLoggedIn(): Boolean {
        return sharedPreferences.getBoolean("isLoggedIn", false)
    }

    private fun redirectToLogin() {
        // Navigate to your existing LoginActivity
        val intent = Intent(this, login::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    fun showMainApp() {
        // Initialize bottom navigation first
        bottomNavigation = findViewById(R.id.bottom_navigation)

        // Show main app UI
        setupDashboardCards()

        // Set up bottom navigation if it exists in your layout
        setupBottomNavigation()

        // Update welcome text with user name
        updateWelcomeText()

        // Show dashboard initially
        showDashboard()
    }

    private fun updateWelcomeText() {
        val userName = sharedPreferences.getString("userName", "User")
        welcomeText.text = "Welcome, $userName!"
    }

    private fun setupDashboardCards() {
        // Initialize card views
        habitsCard = findViewById(R.id.habitsCard)
        moodCard = findViewById(R.id.moodCard)
        stepCard = findViewById(R.id.stepCard)
        profileCard = findViewById(R.id.profileCard)
        welcomeText = findViewById(R.id.welcomeText)

        // Set click listeners for dashboard cards
        habitsCard.setOnClickListener {
            loadFragment(HabitsFragment())
            setupHabitsToolbar()
            currentMoodFragment = null
            showFragmentContainer() // Switch to fragment view
        }

        moodCard.setOnClickListener {
            val moodFragment = MoodFragment()
            loadFragment(moodFragment)
            currentMoodFragment = moodFragment
            setupMoodToolbar()
            showFragmentContainer() // Switch to fragment view
        }

        stepCard.setOnClickListener {
            val intent = Intent(this, SensorActivity::class.java)
            startActivity(intent)
        }

        profileCard.setOnClickListener {
            startActivity(Intent(this, Profile::class.java))
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_habits -> {
                    loadFragment(HabitsFragment())
                    setupHabitsToolbar()
                    currentMoodFragment = null
                    showFragmentContainer()
                    true
                }
                R.id.nav_mood -> {
                    val moodFragment = MoodFragment()
                    loadFragment(moodFragment)
                    currentMoodFragment = moodFragment
                    setupMoodToolbar()
                    showFragmentContainer()
                    true
                }
                R.id.nav_step -> {
                    val intent = Intent(this, SensorActivity::class.java)
                    startActivity(intent)
                    currentMoodFragment = null
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, Profile::class.java))
                    true
                }
                R.id.nav_settings -> {
                    loadFragment(SettingsFragment())
                    setupSettingsToolbar()
                    currentMoodFragment = null
                    showFragmentContainer()
                    true
                }

                else -> false
            }
        }
    }

    private fun showFragmentContainer() {
        // Hide dashboard and show fragment container
        findViewById<View>(R.id.dashboard_container).visibility = View.GONE
        findViewById<View>(R.id.fragment_container).visibility = View.VISIBLE
        // Ensure bottom navigation is visible in fragment view
        bottomNavigation.visibility = View.VISIBLE
    }

    private fun showDashboard() {
        // Show dashboard and hide fragment container
        findViewById<View>(R.id.dashboard_container).visibility = View.VISIBLE
        findViewById<View>(R.id.fragment_container).visibility = View.GONE
        // Show bottom navigation in dashboard view
        bottomNavigation.visibility = View.VISIBLE

        toolbar.title = "Wellness Dashboard"
        toolbar.menu.clear()
        // Remove back button from toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(false)

        // Clear any selected item in bottom navigation when showing dashboard
        bottomNavigation.menu.setGroupCheckable(0, true, false)
        for (i in 0 until bottomNavigation.menu.size()) {
            bottomNavigation.menu.getItem(i).isChecked = false
        }
        bottomNavigation.menu.setGroupCheckable(0, true, true)
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun setupHabitsToolbar() {
        toolbar.title = "Daily Habits"
        toolbar.menu.clear()
        toolbar.setOnMenuItemClickListener(null)

        // Add back button to return to dashboard
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            showDashboard()
        }
    }

    private fun setupMoodToolbar() {
        toolbar.title = "Mood Journal"
        toolbar.menu.clear()
        toolbar.inflateMenu(R.menu.mood_toolbar_menu)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            showDashboard()
        }

        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_mood_history -> {
                    loadFragment(MoodHistoryFragment())
                    currentMoodFragment = MoodHistoryFragment()
                    toolbar.title = "Mood History"
                    true
                }
                R.id.action_mood_analytics -> {
                    loadFragment(ChartFragment())
                    currentMoodFragment = ChartFragment()
                    toolbar.title = "Mood Chart"
                    true
                }
                else -> false
            }
        }
    }

    private fun setupSettingsToolbar() {
        toolbar.title = "Settings"
        toolbar.menu.clear()
        toolbar.setOnMenuItemClickListener(null)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            showDashboard()
        }
    }

    // Public method for fragments to clear toolbar
    fun clearToolbarForHabits() {
        setupHabitsToolbar()
    }

    fun clearToolbarForSettings() {
        setupSettingsToolbar()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // If fragment container is visible, handle back navigation
        if (findViewById<View>(R.id.fragment_container).visibility == View.VISIBLE) {
            // Handle back navigation within mood section
            if (currentMoodFragment != null) {
                when (currentMoodFragment) {
                    is MoodHistoryFragment, is ChartFragment -> {
                        // Go back to main mood entry
                        loadFragment(MoodFragment())
                        currentMoodFragment = MoodFragment()
                        toolbar.title = "Mood Journal"
                        return
                    }
                }
            }

            // If not handling mood navigation, return to dashboard
            showDashboard()
        } else {
            super.onBackPressed()
        }
    }

    // Public method to switch between mood sub-fragments
    fun navigateToMoodFragment(fragmentType: String) {
        when (fragmentType) {
            "entry" -> {
                loadFragment(MoodFragment())
                currentMoodFragment = MoodFragment()
                toolbar.title = "Add Mood"
            }
            "history" -> {
                loadFragment(MoodHistoryFragment())
                currentMoodFragment = MoodHistoryFragment()
                toolbar.title = "Mood History"
            }
            "analytics" -> {
                loadFragment(ChartFragment())
                currentMoodFragment = ChartFragment()
                toolbar.title = "Mood Chart"
            }
        }
    }
}