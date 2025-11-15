package com.example.wellnessapp.fragments

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.R
import com.example.wellnessapp.adapters.MoodSelectorAdapter
import com.example.wellnessapp.data.MoodData
import com.example.wellnessapp.data.MoodOption
import com.example.wellnessapp.models.MoodEntry
import com.example.wellnessapp.utils.SharedPrefsHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class MoodFragment : Fragment() {

    private lateinit var sharedPrefsHelper: SharedPrefsHelper
    private lateinit var rvMoodSelector: RecyclerView
    private lateinit var etNote: EditText
    private lateinit var btnDateTime: MaterialButton
    private lateinit var btnSave: MaterialButton
    private lateinit var tvSelectedMood: TextView
    private lateinit var categorySpinner: Spinner

    private var selectedMood: MoodOption? = null
    private var selectedDateTime: Calendar = Calendar.getInstance()
    private lateinit var moodAdapter: MoodSelectorAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        setupMoodSelector()
        setupDateTime()
        setupCategorySpinner()
        setupSaveButton()
    }

    private fun initializeViews(view: View) {
        sharedPrefsHelper = SharedPrefsHelper(requireContext())
        rvMoodSelector = view.findViewById(R.id.rv_mood_selector)
        etNote = view.findViewById(R.id.et_note)
        btnDateTime = view.findViewById(R.id.btn_date_time)
        btnSave = view.findViewById(R.id.btn_save)
        tvSelectedMood = view.findViewById(R.id.tv_selected_mood)
        categorySpinner = view.findViewById(R.id.spinner_category)

        updateDateTimeButton()
    }

    private fun setupMoodSelector() {
        rvMoodSelector.layoutManager = GridLayoutManager(requireContext(), 5)
        moodAdapter = MoodSelectorAdapter(MoodData.getAllMoods()) { mood ->
            selectedMood = mood
            tvSelectedMood.text = "${mood.emoji} ${mood.name}"
            tvSelectedMood.visibility = View.VISIBLE
            validateForm()
        }
        rvMoodSelector.adapter = moodAdapter
    }

    private fun setupCategorySpinner() {
        val categories = listOf("All") + MoodData.moodCategories.map { it.first }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedCategory = categories[position]
                val filteredMoods = if (selectedCategory == "All") {
                    MoodData.getAllMoods()
                } else {
                    MoodData.moodCategories.find { it.first == selectedCategory }?.second ?: emptyList()
                }
                moodAdapter.updateMoods(filteredMoods)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun setupDateTime() {
        btnDateTime.setOnClickListener {
            showDateTimePicker()
        }
    }

    private fun showDateTimePicker() {
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                selectedDateTime.set(Calendar.YEAR, year)
                selectedDateTime.set(Calendar.MONTH, month)
                selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                showTimePicker()
            },
            selectedDateTime.get(Calendar.YEAR),
            selectedDateTime.get(Calendar.MONTH),
            selectedDateTime.get(Calendar.DAY_OF_MONTH)
        )

        // Don't allow future dates
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    private fun showTimePicker() {
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedDateTime.set(Calendar.MINUTE, minute)
                updateDateTimeButton()
            },
            selectedDateTime.get(Calendar.HOUR_OF_DAY),
            selectedDateTime.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun updateDateTimeButton() {
        val formatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        btnDateTime.text = formatter.format(selectedDateTime.time)
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            saveMoodEntry()
        }
        validateForm()
    }

    private fun validateForm() {
        btnSave.isEnabled = selectedMood != null
    }

    private fun saveMoodEntry() {
        selectedMood?.let { mood ->
            val moodEntry = MoodEntry(
                emoji = mood.emoji,
                moodName = mood.name,
                note = etNote.text.toString().trim(),
                timestamp = selectedDateTime.timeInMillis,
                intensity = MoodEntry("", mood.emoji, mood.name).getIntensityFromEmoji()
            )

            sharedPrefsHelper.saveMood(moodEntry)

            Toast.makeText(requireContext(), "Mood saved successfully!", Toast.LENGTH_SHORT).show()
            resetForm()
        }
    }

    private fun resetForm() {
        selectedMood = null
        tvSelectedMood.visibility = View.GONE
        etNote.text?.clear()
        selectedDateTime = Calendar.getInstance()
        updateDateTimeButton()
        categorySpinner.setSelection(0)
        validateForm()
    }
}