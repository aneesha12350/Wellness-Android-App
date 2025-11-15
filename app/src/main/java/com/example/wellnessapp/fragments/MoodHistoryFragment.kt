package com.example.wellnessapp.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.R
import com.example.wellnessapp.models.MoodEntry
import com.example.wellnessapp.utils.SharedPrefsHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MoodHistoryFragment : Fragment() {

    private lateinit var sharedPrefsHelper: SharedPrefsHelper
    private lateinit var rvMoodHistory: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var spinnerFilter: Spinner
    private lateinit var tvTotalEntries: TextView
    private lateinit var tvAvgMood: TextView

    private lateinit var historyAdapter: MoodHistoryAdapter
    private var allMoods = listOf<MoodEntry>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_mood_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        setupRecyclerView()
        setupFilterSpinner()
        loadMoods()
    }

    private fun initializeViews(view: View) {
        sharedPrefsHelper = SharedPrefsHelper(requireContext())
        rvMoodHistory = view.findViewById(R.id.rv_mood_history)
        spinnerFilter = view.findViewById(R.id.spinner_filter)
        tvEmptyState = view.findViewById(R.id.tv_empty_state)
        tvTotalEntries = view.findViewById(R.id.tv_total_entries)
        tvAvgMood = view.findViewById(R.id.tv_avg_mood)
    }

    private fun setupRecyclerView() {
        rvMoodHistory.layoutManager = LinearLayoutManager(requireContext())
        historyAdapter = MoodHistoryAdapter(emptyList()) { mood ->
            showDeleteDialog(mood)
        }
        rvMoodHistory.adapter = historyAdapter
    }

    private fun setupFilterSpinner() {
        val filters = listOf("All Time", "Today", "This Week", "This Month")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, filters)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFilter.adapter = adapter

        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                filterMoods(position)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun loadMoods() {
        allMoods = sharedPrefsHelper.getMoods().sortedByDescending { it.timestamp }
        filterMoods(0) // Show all by default
    }

    private fun filterMoods(filterType: Int) {
        val filteredMoods = when (filterType) {
            0 -> allMoods // All time
            1 -> getTodayMoods()
            2 -> getThisWeekMoods()
            3 -> getThisMonthMoods()
            else -> allMoods
        }

        if (filteredMoods.isEmpty()) {
            showEmptyState()
        } else {
            hideEmptyState()
            historyAdapter.updateMoods(filteredMoods)
        }

        updateStatsSummary(filteredMoods) // Update the stats summary
    }

    private fun getTodayMoods(): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        val startOfDay = calendar.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endOfDay = startOfDay + 24 * 60 * 60 * 1000L

        return allMoods.filter { it.timestamp >= startOfDay && it.timestamp < endOfDay }
    }

    private fun getThisWeekMoods(): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val startOfWeek = calendar.timeInMillis
        return allMoods.filter { it.timestamp >= startOfWeek }
    }

    private fun getThisMonthMoods(): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val startOfMonth = calendar.timeInMillis
        return allMoods.filter { it.timestamp >= startOfMonth }
    }

    private fun updateStatsSummary(moods: List<MoodEntry>) {
        tvTotalEntries.text = moods.size.toString()

        if (moods.isNotEmpty()) {
            // Calculate average mood based on emoji values
            val moodValues = mapOf(
                "😢" to 1, "😭" to 1, "☹️" to 1, // Sad
                "😤" to 2, "😠" to 2, "😡" to 2, "💢" to 2, // Angry/Anxious
                "😨" to 2, "😰" to 2, "😓" to 2, // Anxious/Stressed
                "😴" to 3, "😪" to 3, "🥱" to 3, // Tired
                "🤔" to 4, "🧠" to 4, "🤨" to 4, // Thoughtful
                "😌" to 5, "🙂" to 5, "☺️" to 5, // Calm/Neutral
                "😊" to 6, "😄" to 6, "😃" to 6, // Happy
                "😍" to 7, "🥰" to 7, "😘" to 7, // Loving/Excited
                "😂" to 7, "🤣" to 7 // Laughing/Joyful
            )

            val validMoods = moods.filter { moodValues.containsKey(it.emoji) }

            if (validMoods.isNotEmpty()) {
                val avgValue = validMoods.map { moodValues[it.emoji] ?: 4 }.average().toInt()
                val avgEmoji = when (avgValue) {
                    1 -> "😢" // Very Sad
                    2 -> "😤" // Anxious/Stressed
                    3 -> "😴" // Tired
                    4 -> "🤔" // Thoughtful
                    5 -> "😌" // Calm
                    6 -> "😊" // Happy
                    7 -> "😍" // Very Happy
                    else -> "😊" // Default to happy
                }
                tvAvgMood.text = avgEmoji
            } else {
                tvAvgMood.text = "😊" // Default if no recognizable emojis
            }
        } else {
            tvAvgMood.text = "😊" // Default for empty list
        }
    }

    private fun showEmptyState() {
        rvMoodHistory.visibility = View.GONE
        tvEmptyState.visibility = View.VISIBLE
    }

    private fun hideEmptyState() {
        rvMoodHistory.visibility = View.VISIBLE
        tvEmptyState.visibility = View.GONE
    }

    private fun showDeleteDialog(mood: MoodEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { _, _ ->
                deleteMood(mood)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteMood(mood: MoodEntry) {
        sharedPrefsHelper.deleteMood(mood.id)
        loadMoods()
        Toast.makeText(requireContext(), "Mood entry deleted", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        loadMoods()
    }

    // Inner Adapter Class
    inner class MoodHistoryAdapter(
        private var moods: List<MoodEntry>,
        private val onMoodDelete: (MoodEntry) -> Unit
    ) : RecyclerView.Adapter<MoodHistoryAdapter.MoodViewHolder>() {

        private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val emojiText: TextView = itemView.findViewById(R.id.tv_mood_emoji)
            val nameText: TextView = itemView.findViewById(R.id.tv_mood_name)
            val noteText: TextView = itemView.findViewById(R.id.tv_mood_note)
            val dateText: TextView = itemView.findViewById(R.id.tv_mood_date)
            val timeText: TextView = itemView.findViewById(R.id.tv_mood_time)
            val intensityIndicator: View = itemView.findViewById(R.id.view_intensity_indicator)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mood_history, parent, false)
            return MoodViewHolder(view)
        }

        override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
            val mood = moods[position]

            holder.emojiText.text = mood.emoji
            holder.nameText.text = mood.moodName
            holder.noteText.text = if (mood.note.isNotEmpty()) mood.note else "No notes"

            val date = Date(mood.timestamp)
            holder.dateText.text = dateFormat.format(date)
            holder.timeText.text = timeFormat.format(date)

            // Set intensity indicator color based on mood intensity
            val intensityColor = when (mood.intensity) {
                1, 2 -> ContextCompat.getColor(requireContext(), android.R.color.holo_red_light)
                3, 4 -> ContextCompat.getColor(requireContext(), android.R.color.holo_orange_light)
                5, 6 -> ContextCompat.getColor(requireContext(), android.R.color.holo_green_light)
                else -> ContextCompat.getColor(requireContext(), android.R.color.holo_blue_light)
            }
            holder.intensityIndicator.setBackgroundColor(intensityColor)

            holder.itemView.setOnLongClickListener {
                onMoodDelete(mood)
                true
            }
        }

        override fun getItemCount() = moods.size

        fun updateMoods(newMoods: List<MoodEntry>) {
            moods = newMoods
            notifyDataSetChanged()
        }
    }
}