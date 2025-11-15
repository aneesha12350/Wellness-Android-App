package com.example.wellnessapp.models

data class Habit(
    val id: String,
    val name: String,
    val description: String,
    val targetCount: Int,
    var currentCount: Int = 0, // Changed from val to var
    val isCompleted: Boolean = false,
    val dateCreated: Long = System.currentTimeMillis()
) {
    // Helper function to check if habit should be completed
    fun shouldBeCompleted(): Boolean {
        return currentCount >= targetCount
    }
}