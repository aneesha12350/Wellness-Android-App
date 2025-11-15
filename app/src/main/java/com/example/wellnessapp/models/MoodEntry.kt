package com.example.wellnessapp.models

import java.util.*

data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val emoji: String,
    val moodName: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val intensity: Int = 5 // 1-10 scale for better charting
) {
    fun getIntensityFromEmoji(): Int {
        return when (emoji) {
            "😭", "💔", "😞" -> 1 // Very Sad
            "😢", "☹️", "😔" -> 2 // Sad
            "😐", "😑", "🤷" -> 3 // Neutral/Low
            "🙂", "😊", "😌" -> 4 // Content
            "😄", "😃", "😁" -> 5 // Happy
            "🤩", "😍", "🥳" -> 6 // Very Happy
            "😤", "😠", "😡" -> 2 // Angry (mapped to sad level)
            "😰", "😨", "😱" -> 2 // Anxious (mapped to sad level)
            "😴", "😪", "🥱" -> 3 // Tired (neutral)
            "🤔", "🧠", "🤨" -> 4 // Thoughtful
            else -> 3
        }
    }
}