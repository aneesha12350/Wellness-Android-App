package com.example.wellnessapp.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.wellnessapp.MainActivity
import com.example.wellnessapp.R
import com.example.wellnessapp.utils.SharedPrefsHelper

class HabitWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val sharedPrefsHelper = SharedPrefsHelper(context)
        val habits = sharedPrefsHelper.getHabits()

        val completedHabits = habits.count { it.isCompleted }
        val totalHabits = habits.size
        val progressPercentage = if (totalHabits > 0) (completedHabits * 100) / totalHabits else 0

        val views = RemoteViews(context.packageName, R.layout.widget_habit_progress)
        views.setTextViewText(R.id.widget_progress_text, "$progressPercentage%")
        views.setTextViewText(R.id.widget_habits_count, "$completedHabits/$totalHabits habits")
        views.setProgressBar(R.id.widget_progress_bar, 100, progressPercentage, false)

        // Create an Intent to launch MainActivity
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}