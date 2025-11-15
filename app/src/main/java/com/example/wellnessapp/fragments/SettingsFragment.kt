package com.example.wellnessapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.wellnessapp.R
import com.example.wellnessapp.utils.NotificationHelper
import com.example.wellnessapp.utils.SharedPrefsHelper

class SettingsFragment : Fragment() {

    private lateinit var sharedPrefsHelper: SharedPrefsHelper
    private lateinit var notificationHelper: NotificationHelper

    private lateinit var hydrationSwitch: Switch
    private lateinit var intervalSeekBar: SeekBar
    private lateinit var intervalText: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        sharedPrefsHelper = SharedPrefsHelper(requireContext())
        notificationHelper = NotificationHelper(requireContext())

        setupViews(view)
        loadSettings()

        return view
    }

    private fun setupViews(view: View) {
        hydrationSwitch = view.findViewById(R.id.switch_hydration)
        intervalSeekBar = view.findViewById(R.id.seekbar_interval)
        intervalText = view.findViewById(R.id.text_interval)

        hydrationSwitch.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefsHelper.setHydrationEnabled(isChecked)
            updateHydrationReminder()
        }

        intervalSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val minutes = (progress + 1) * 5 // 15, 30, 45, 60, 75, 90, 105, 120 minutes
                intervalText.text = "$minutes minutes"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val minutes = (seekBar?.progress!! + 1) * 5
                sharedPrefsHelper.setHydrationInterval(minutes)
                updateHydrationReminder()
            }
        })
    }

    private fun loadSettings() {
        val isEnabled = sharedPrefsHelper.isHydrationEnabled()
        val interval = sharedPrefsHelper.getHydrationInterval()

        hydrationSwitch.isChecked = isEnabled
        intervalSeekBar.progress = (interval / 5) - 1 // Convert back to seekbar position
        intervalText.text = "$interval minutes"
    }

    private fun updateHydrationReminder() {
        if (sharedPrefsHelper.isHydrationEnabled()) {
            val interval = sharedPrefsHelper.getHydrationInterval()
            notificationHelper.scheduleHydrationReminder(interval)
        } else {
            notificationHelper.cancelHydrationReminder()
        }
    }
}