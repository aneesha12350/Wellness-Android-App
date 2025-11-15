package com.example.wellnessapp.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.wellnessapp.models.Habit
import com.example.wellnessapp.models.MoodEntry
import com.example.wellnessapp.models.MoodStats
import java.util.*

class SharedPrefsHelper(context: Context) {

    companion object {
        private const val PREFS_NAME = "wellness_app_prefs"
        private const val KEY_HABITS = "habits"
        private const val KEY_MOODS = "moods"
        private const val KEY_HYDRATION_INTERVAL = "hydration_interval"
        private const val KEY_HYDRATION_ENABLED = "hydration_enabled"
        private const val KEY_STEP_COUNT = "step_count"
        private const val KEY_STEP_GOAL = "step_goal"
        private const val KEY_LAST_RESET_DATE = "last_reset_date"
        private const val KEY_MOOD_STREAK = "mood_streak"
        private const val KEY_LAST_MOOD_DATE = "last_mood_date"
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    // ====== HABITS MANAGEMENT ======
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        prefs.edit().putString(KEY_HABITS, json).apply()
    }

    fun getHabits(): List<Habit> {
        val json = prefs.getString(KEY_HABITS, null)
        return if (json != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // ====== ENHANCED MOOD MANAGEMENT ======

    // Save a single mood entry
    fun saveMood(mood: MoodEntry) {
        val moods = getMoods().toMutableList()

        // Check if updating existing mood or adding new
        val existingIndex = moods.indexOfFirst { it.id == mood.id }
        if (existingIndex != -1) {
            moods[existingIndex] = mood
        } else {
            moods.add(mood)
        }

        saveMoods(moods)
        updateMoodStreak()
    }

    // Save all moods (legacy support)
    fun saveMoods(moods: List<MoodEntry>) {
        val json = gson.toJson(moods)
        prefs.edit().putString(KEY_MOODS, json).apply()
    }

    // Get all moods
    fun getMoods(): List<MoodEntry> {
        val json = prefs.getString(KEY_MOODS, null)
        return if (json != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // Delete a specific mood entry
    fun deleteMood(moodId: String) {
        val moods = getMoods().filter { it.id != moodId }
        saveMoods(moods)
        updateMoodStreak()
    }

    // Update an existing mood entry
    fun updateMood(updatedMood: MoodEntry) {
        val moods = getMoods().map {
            if (it.id == updatedMood.id) updatedMood else it
        }
        saveMoods(moods)
    }

    // Get moods for a specific date range
    fun getMoodsInRange(startTime: Long, endTime: Long): List<MoodEntry> {
        return getMoods().filter { mood ->
            mood.timestamp >= startTime && mood.timestamp <= endTime
        }.sortedBy { it.timestamp }
    }

    // Get today's moods
    fun getTodayMoods(): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        val startOfDay = calendar.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endOfDay = startOfDay + 24 * 60 * 60 * 1000L
        return getMoodsInRange(startOfDay, endOfDay)
    }

    // Get this week's moods
    fun getThisWeekMoods(): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val startOfWeek = calendar.timeInMillis
        return getMoods().filter { it.timestamp >= startOfWeek }
    }

    // Get this month's moods
    fun getThisMonthMoods(): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val startOfMonth = calendar.timeInMillis
        return getMoods().filter { it.timestamp >= startOfMonth }
    }

    // Get mood statistics
    fun getMoodStats(days: Int = 7): MoodStats {
        val cutoffTime = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L)
        val recentMoods = getMoods().filter { it.timestamp >= cutoffTime }

        return MoodStats(
            totalEntries = recentMoods.size,
            averageIntensity = if (recentMoods.isNotEmpty()) {
                recentMoods.map { it.intensity }.average()
            } else 0.0,
            mostCommonMood = recentMoods.groupBy { it.emoji }
                .maxByOrNull { it.value.size }?.key ?: "",
            moodDistribution = recentMoods.groupBy { it.moodName }
                .mapValues { it.value.size },
            streak = getMoodStreak(),
            averageMoodByDay = getAverageMoodByDay(recentMoods)
        )
    }

    private fun getAverageMoodByDay(moods: List<MoodEntry>): Map<String, Double> {
        val dayFormat = java.text.SimpleDateFormat("EEEE", Locale.getDefault())
        return moods.groupBy { mood ->
            dayFormat.format(Date(mood.timestamp))
        }.mapValues { (_, moodsForDay) ->
            moodsForDay.map { it.intensity }.average()
        }
    }

    // Mood streak management
    private fun updateMoodStreak() {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todayMoods = getTodayMoods()
        val lastMoodDate = prefs.getLong(KEY_LAST_MOOD_DATE, 0)
        val currentStreak = prefs.getInt(KEY_MOOD_STREAK, 0)

        if (todayMoods.isNotEmpty()) {
            if (lastMoodDate == today) {
                // Already logged today, no change to streak
                return
            } else if (lastMoodDate == today - (24 * 60 * 60 * 1000L)) {
                // Logged yesterday, continue streak
                prefs.edit()
                    .putInt(KEY_MOOD_STREAK, currentStreak + 1)
                    .putLong(KEY_LAST_MOOD_DATE, today)
                    .apply()
            } else {
                // Gap in logging, reset streak
                prefs.edit()
                    .putInt(KEY_MOOD_STREAK, 1)
                    .putLong(KEY_LAST_MOOD_DATE, today)
                    .apply()
            }
        }
    }

    fun getMoodStreak(): Int {
        return prefs.getInt(KEY_MOOD_STREAK, 0)
    }

    // Export moods to JSON string (for backup/sharing)
    fun exportMoods(): String {
        return gson.toJson(getMoods())
    }

    // Import moods from JSON string (for restore)
    fun importMoods(jsonData: String): Boolean {
        return try {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            val importedMoods: List<MoodEntry> = gson.fromJson(jsonData, type)

            // Merge with existing moods, avoiding duplicates
            val existingMoods = getMoods()
            val existingIds = existingMoods.map { it.id }.toSet()
            val newMoods = importedMoods.filter { it.id !in existingIds }

            saveMoods(existingMoods + newMoods)
            true
        } catch (e: Exception) {
            false
        }
    }

    // ====== HYDRATION SETTINGS ======
    fun setHydrationInterval(minutes: Int) {
        prefs.edit().putInt(KEY_HYDRATION_INTERVAL, minutes).apply()
    }

    fun getHydrationInterval(): Int {
        return prefs.getInt(KEY_HYDRATION_INTERVAL, 60) // Default 60 minutes
    }

    fun setHydrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HYDRATION_ENABLED, enabled).apply()
    }

    fun isHydrationEnabled(): Boolean {
        return prefs.getBoolean(KEY_HYDRATION_ENABLED, true)
    }

    // ====== STEP COUNTER METHODS ======
    fun saveStepCount(steps: Int) {
        prefs.edit().putInt(KEY_STEP_COUNT, steps).apply()
    }

    fun getStepCount(): Int {
        return prefs.getInt(KEY_STEP_COUNT, 0)
    }

    fun saveStepGoal(goal: Int) {
        prefs.edit().putInt(KEY_STEP_GOAL, goal).apply()
    }

    fun getStepGoal(): Int {
        return prefs.getInt(KEY_STEP_GOAL, 10000) // Default 10,000 steps
    }

    fun resetDailySteps() {
        prefs.edit().putInt(KEY_STEP_COUNT, 0).apply()
        prefs.edit().putLong(KEY_LAST_RESET_DATE, System.currentTimeMillis()).apply()
    }

    fun getLastResetDate(): Long {
        return prefs.getLong(KEY_LAST_RESET_DATE, 0)
    }

    // ====== DATA MANAGEMENT ======

    // Clear all mood data
    fun clearAllMoods() {
        prefs.edit()
            .remove(KEY_MOODS)
            .remove(KEY_MOOD_STREAK)
            .remove(KEY_LAST_MOOD_DATE)
            .apply()
    }

    // Clear all app data
    fun clearAllData() {
        prefs.edit().clear().apply()
    }

    // Get app usage statistics
    fun getAppStats(): Map<String, Any> {
        val allMoods = getMoods()
        val habits = getHabits()

        return mapOf(
            "total_moods" to allMoods.size,
            "total_habits" to habits.size,
            "mood_streak" to getMoodStreak(),
            "first_mood_date" to (allMoods.minByOrNull { it.timestamp }?.timestamp ?: 0),
            "last_mood_date" to (allMoods.maxByOrNull { it.timestamp }?.timestamp ?: 0),
            "average_daily_moods" to calculateAverageDailyMoods(allMoods)
        )
    }

    private fun calculateAverageDailyMoods(moods: List<MoodEntry>): Double {
        if (moods.isEmpty()) return 0.0

        val firstMood = moods.minByOrNull { it.timestamp }?.timestamp ?: return 0.0
        val lastMood = moods.maxByOrNull { it.timestamp }?.timestamp ?: return 0.0

        val daysDiff = ((lastMood - firstMood) / (24 * 60 * 60 * 1000L)) + 1
        return if (daysDiff > 0) moods.size.toDouble() / daysDiff else 0.0
    }
}