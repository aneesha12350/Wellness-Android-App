package com.example.wellnessapp.data

data class MoodOption(
    val emoji: String,
    val name: String,
    val category: String
)

object MoodData {
    val moodCategories = listOf(
        "Happy" to listOf(
            MoodOption("😊", "Happy", "Happy"),
            MoodOption("😄", "Joyful", "Happy"),
            MoodOption("😁", "Cheerful", "Happy"),
            MoodOption("😍", "Love", "Happy"),
            MoodOption("🥳", "Celebration", "Happy")
        ),
        "Calm" to listOf(
            MoodOption("😌", "Calm", "Calm"),
            MoodOption("🙂", "Content", "Calm"),
            MoodOption("😇", "Peaceful", "Calm"),
            MoodOption("🤗", "Grateful", "Calm"),
            MoodOption("😚", "Affectionate", "Calm")
        ),
        "Neutral" to listOf(
            MoodOption("😐", "Neutral", "Neutral"),
            MoodOption("😑", "Indifferent", "Neutral"),
            MoodOption("🤷", "Uncertain", "Neutral"),
            MoodOption("🙄", "Bored", "Neutral")
        ),
        "Sad" to listOf(
            MoodOption("😢", "Sad", "Sad"),
            MoodOption("😭", "Crying", "Sad"),
            MoodOption("😞", "Disappointed", "Sad"),
            MoodOption("☹️", "Unhappy", "Sad"),
            MoodOption("💔", "Heartbroken", "Sad")
        ),
        "Stressed" to listOf(
            MoodOption("😰", "Anxious", "Stressed"),
            MoodOption("😱", "Panic", "Stressed"),
            MoodOption("😤", "Frustrated", "Stressed"),
            MoodOption("😠", "Angry", "Stressed"),
            MoodOption("😡", "Furious", "Stressed")
        ),
        "Tired" to listOf(
            MoodOption("😴", "Sleepy", "Tired"),
            MoodOption("😪", "Tired", "Tired"),
            MoodOption("🥱", "Yawning", "Tired"),
            MoodOption("🤧", "Sick", "Tired")
        )
    )

    fun getAllMoods() = moodCategories.flatMap { it.second }
}