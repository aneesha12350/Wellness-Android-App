package com.example.wellnessapp

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.wellnessapp.services.StepCounterService
import com.example.wellnessapp.utils.SharedPrefsHelper
import com.example.wellnessapp.widgets.StepCounterWidgetProvider

class SensorActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var stepCountText: TextView
    private lateinit var sharedPrefsHelper: SharedPrefsHelper
    private lateinit var btnStartService: Button
    private lateinit var btnStopService: Button
    private lateinit var btnResetSteps: Button

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var lastShakeTime = 0L
    private val shakeThreshold = 15f  // Increased threshold for step counting
    private var isServiceRunning = false

    // Variables for step detection via shake
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private var lastStepTime = 0L
    private val stepDetectionThreshold = 2.5f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor)

        sharedPrefsHelper = SharedPrefsHelper(this)
        stepCountText = findViewById(R.id.text_step_count)
        btnStartService = findViewById(R.id.btn_start_service)
        btnStopService = findViewById(R.id.btn_stop_service)
        btnResetSteps = findViewById(R.id.btn_reset_steps)

        // Initialize sensor manager for manual step detection (when service is off)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (accelerometer == null) {
            Toast.makeText(this, "Accelerometer not available", Toast.LENGTH_SHORT).show()
        }

        updateStepCount()
        updateButtonStates()

        btnStartService.setOnClickListener {
            if (!isServiceRunning) {
                startStepService()
                isServiceRunning = true
                updateButtonStates()
                // Stop manual step detection when service starts
                sensorManager.unregisterListener(this)
                Toast.makeText(this, "Step counter service started", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Step counter is already running", Toast.LENGTH_SHORT).show()
            }
        }

        btnStopService.setOnClickListener {
            if (isServiceRunning) {
                stopStepService()
                isServiceRunning = false
                updateButtonStates()
                // Start manual step detection when service stops
                accelerometer?.let {
                    sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
                }
                Toast.makeText(this, "Step counter service stopped", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Step counter is not running", Toast.LENGTH_SHORT).show()
            }
        }

        btnResetSteps.setOnClickListener {
            sharedPrefsHelper.saveStepCount(0)
            updateStepCount()
            // Update widget after reset
            StepCounterWidgetProvider.updateAllWidgets(this)
            Toast.makeText(this, "Steps reset to 0", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startStepService() {
        val intent = Intent(this, StepCounterService::class.java)
        intent.action = StepCounterService.ACTION_START
        ContextCompat.startForegroundService(this, intent)
    }

    private fun stopStepService() {
        val intent = Intent(this, StepCounterService::class.java)
        intent.action = StepCounterService.ACTION_STOP
        stopService(intent)
    }

    private fun updateButtonStates() {
        btnStartService.isEnabled = !isServiceRunning
        btnStopService.isEnabled = isServiceRunning
    }

    override fun onResume() {
        super.onResume()
        // Check if service is running
        isServiceRunning = isStepServiceRunning()
        updateButtonStates()

        // Only register sensor listener if service is not running (for manual step detection)
        if (!isServiceRunning) {
            accelerometer?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
                Toast.makeText(this, "Manual step detection active", Toast.LENGTH_SHORT).show()
            }
        }
        updateStepCount()
    }

    override fun onPause() {
        super.onPause()
        // Always unregister sensor listener when activity pauses
        sensorManager.unregisterListener(this)
    }

    // SensorEventListener methods for manual step detection (when service is off)
    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_ACCELEROMETER && !isServiceRunning) {
                detectStepFromAccelerometer(it)
            }
        }
    }

    private fun detectStepFromAccelerometer(event: SensorEvent) {
        val currentTime = System.currentTimeMillis()
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        if (lastX == 0f && lastY == 0f && lastZ == 0f) {
            lastX = x
            lastY = y
            lastZ = z
            lastStepTime = currentTime
            return
        }

        // Calculate magnitude change (better for step detection)
        val currentMagnitude = Math.sqrt((x * x + y * y + z * z).toDouble()).toFloat()
        val lastMagnitude = Math.sqrt((lastX * lastX + lastY * lastY + lastZ * lastZ).toDouble()).toFloat()
        val delta = Math.abs(currentMagnitude - lastMagnitude)

        // Step detection logic
        if (delta > stepDetectionThreshold && currentTime - lastStepTime > 300) {
            lastStepTime = currentTime

            // Add step to counter
            val currentSteps = sharedPrefsHelper.getStepCount() + 1
            sharedPrefsHelper.saveStepCount(currentSteps)
            updateStepCount()

            // Update widget
            StepCounterWidgetProvider.updateAllWidgets(this)

            // Show visual feedback
            Toast.makeText(this, "Step detected! Total: $currentSteps", Toast.LENGTH_SHORT).show()
        }

        lastX = x
        lastY = y
        lastZ = z
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used
    }

    private fun updateStepCount() {
        val stepCount = sharedPrefsHelper.getStepCount()
        stepCountText.text = "Steps: $stepCount"
    }

    private fun isStepServiceRunning(): Boolean {
        // Check if the step counter service is running
        // This is a simple implementation - you might want to use a more robust method
        try {
            // Try to check if service is running by attempting to start it
            val intent = Intent(this, StepCounterService::class.java)
            return ContextCompat.startForegroundService(this, intent) != null
        } catch (e: Exception) {
            return false
        }
    }

    // Optional: Add a manual step button for testing
    private fun addManualStep() {
        val currentSteps = sharedPrefsHelper.getStepCount() + 1
        sharedPrefsHelper.saveStepCount(currentSteps)
        updateStepCount()
        StepCounterWidgetProvider.updateAllWidgets(this)
        Toast.makeText(this, "Manual step added! Total: $currentSteps", Toast.LENGTH_SHORT).show()
    }
}