package com.example.wellnessapp.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.wellnessapp.R
import com.example.wellnessapp.utils.SharedPrefsHelper
import com.example.wellnessapp.widgets.StepCounterWidgetProvider
import kotlin.math.sqrt

class StepCounterService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    private var accelerometer: Sensor? = null
    private lateinit var sharedPrefsHelper: SharedPrefsHelper

    // Improved step detection variables
    private var lastStepTime = 0L
    private val stepThreshold = 2.5f  // Increased threshold for better filtering
    private var lastMagnitude = 0f
    private var stepCountAtStart = 0
    private var initialStepCount = 0
    private var isStepCounterSensor = false

    // Low-pass filter variables
    private val alpha = 0.8f
    private var filteredMagnitude = 0f

    companion object {
        private const val TAG = "StepCounterService"
        const val ACTION_START = "START_STEP_SERVICE"
        const val ACTION_STOP = "STOP_STEP_SERVICE"
        private const val MIN_STEP_INTERVAL = 300L  // Minimum time between steps (ms)
        private const val MAX_STEP_INTERVAL = 2000L // Maximum time between steps (ms)
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate")

        try {
            sharedPrefsHelper = SharedPrefsHelper(this)
            sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

            // Try to get step counter sensor first (more accurate)
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            if (stepSensor == null) {
                // Fall back to accelerometer if step counter not available
                accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                isStepCounterSensor = false
                Log.d(TAG, "Using accelerometer as fallback")
            } else {
                isStepCounterSensor = true
                Log.d(TAG, "Using step counter sensor")
            }

            // Get current step count from shared preferences
            stepCountAtStart = sharedPrefsHelper.getStepCount()

            createNotificationChannel()
        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate: ${e.message}")
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service onStartCommand")

        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
        }

        try {
            startForeground(1, createNotification())

            if (isStepCounterSensor) {
                stepSensor?.let {
                    sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                    Log.d(TAG, "Step counter sensor registered")
                }
            } else {
                accelerometer?.let {
                    sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                    Log.d(TAG, "Accelerometer sensor registered")
                    // Initialize with current values
                    lastMagnitude = 0f
                    filteredMagnitude = 0f
                } ?: run {
                    Log.w(TAG, "No step sensors available")
                    stopSelf()
                }
            }

            return START_STICKY
        } catch (e: Exception) {
            Log.e(TAG, "Error in onStartCommand: ${e.message}")
            stopSelf()
            return START_NOT_STICKY
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "step_counter_channel",
                "Step Counter Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Step counter service running in background"
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, "step_counter_channel")
            .setContentTitle("Step Counter")
            .setContentText("Counting your steps...")
            .setSmallIcon(R.drawable.ic_foot)
            .setContentIntent(null)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            when (it.sensor.type) {
                Sensor.TYPE_STEP_COUNTER -> {
                    // Step counter sensor provides total steps since reboot
                    val totalStepsSinceReboot = it.values[0].toInt()

                    if (initialStepCount == 0) {
                        // First reading - store initial value
                        initialStepCount = totalStepsSinceReboot
                    } else {
                        // Calculate steps taken since service started
                        val stepsSinceStart = totalStepsSinceReboot - initialStepCount
                        val currentTotalSteps = stepCountAtStart + stepsSinceStart

                        sharedPrefsHelper.saveStepCount(currentTotalSteps)
                        StepCounterWidgetProvider.updateAllWidgets(this)
                    }
                }

                Sensor.TYPE_ACCELEROMETER -> {
                    val currentTime = System.currentTimeMillis()
                    val x = it.values[0]
                    val y = it.values[1]
                    val z = it.values[2]

                    // Calculate magnitude with gravity removed
                    val magnitude = sqrt(x*x + y*y + z*z) - SensorManager.GRAVITY_EARTH

                    // Apply low-pass filter to smooth data
                    filteredMagnitude = alpha * filteredMagnitude + (1 - alpha) * magnitude

                    if (lastMagnitude == 0f) {
                        lastMagnitude = filteredMagnitude
                        return
                    }

                    val delta = filteredMagnitude - lastMagnitude
                    lastMagnitude = filteredMagnitude

                    // Improved step detection logic
                    if (isRealStep(currentTime, delta)) {
                        lastStepTime = currentTime
                        val currentSteps = sharedPrefsHelper.getStepCount() + 1
                        sharedPrefsHelper.saveStepCount(currentSteps)
                        StepCounterWidgetProvider.updateAllWidgets(this)
                        Log.d(TAG, "Step detected! Total: $currentSteps")
                    }
                }
            }
        }
    }

    private fun isRealStep(currentTime: Long, delta: Float): Boolean {
        val timeSinceLastStep = currentTime - lastStepTime

        // Check if it's a valid step based on multiple criteria
        return (delta > stepThreshold &&                    // Significant positive acceleration change
                timeSinceLastStep > MIN_STEP_INTERVAL &&   // Minimum time between steps
                timeSinceLastStep < MAX_STEP_INTERVAL)     // Maximum time between steps
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy")
        try {
            sensorManager.unregisterListener(this)
        } catch (e: Exception) {
            Log.e(TAG, "Error unregistering sensor listener: ${e.message}")
        }
    }
}