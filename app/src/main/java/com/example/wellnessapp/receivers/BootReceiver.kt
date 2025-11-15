package com.example.wellnessapp.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.wellnessapp.services.StepCounterService
import com.example.wellnessapp.utils.SharedPrefsHelper

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val sharedPrefsHelper = SharedPrefsHelper(context)
            // Restart step counter service if it was running
            if (sharedPrefsHelper.getStepCount() > 0) {
                val serviceIntent = Intent(context, StepCounterService::class.java)
                serviceIntent.action = StepCounterService.ACTION_START
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            }
        }
    }
}