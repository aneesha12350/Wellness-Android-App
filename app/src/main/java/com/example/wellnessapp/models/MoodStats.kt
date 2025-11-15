package com.example.wellnessapp.models

data class MoodStats(
    val totalEntries: Int,
    val averageIntensity: Double,
    val mostCommonMood: String,
    val moodDistribution: Map<String, Int>,
    val streak: Int = 0,
    val averageMoodByDay: Map<String, Double> = emptyMap()
) {
    // Helper functions for better data presentation
    fun getFormattedAverageIntensity(): String {
        return String.format("%.1f", averageIntensity)
    }

    fun getMostActiveDay(): String? {
        return averageMoodByDay.maxByOrNull { it.value }?.key
    }

    fun getStreakMessage(): String {
        return when (streak) {
            0 -> "Start your mood tracking streak today!"
            1 -> "Great start! 1 day streak"
            in 2..6 -> "Nice progress! $streak days streak"
            in 7..13 -> "Excellent! $streak days streak 🔥"
            in 14..29 -> "Amazing! $streak days streak 🔥🔥"
            else -> "Incredible! $streak days streak 🔥🔥🔥"
        }
    }

    fun isEmpty(): Boolean {
        return totalEntries == 0
    }
}