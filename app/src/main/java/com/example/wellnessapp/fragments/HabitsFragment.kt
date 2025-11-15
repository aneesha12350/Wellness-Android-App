package com.example.wellnessapp.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.example.wellnessapp.R
import com.example.wellnessapp.adapters.HabitAdapter
import com.example.wellnessapp.models.Habit
import com.example.wellnessapp.utils.SharedPrefsHelper
import com.example.wellnessapp.MainActivity
import java.util.*

class HabitsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HabitAdapter
    private lateinit var sharedPrefsHelper: SharedPrefsHelper
    private lateinit var progressIndicator: LinearProgressIndicator
    private var habits = mutableListOf<Habit>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_habits, container, false)

        sharedPrefsHelper = SharedPrefsHelper(requireContext())

        setupViews(view)
        loadHabits()
        setupRecyclerView()

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        clearToolbarMenu()
    }

    override fun onResume() {
        super.onResume()
        // Clear any toolbar menus that might be left from other fragments
        clearToolbarMenu()
    }

    private fun clearToolbarMenu() {
        val activity = activity as? MainActivity
        activity?.clearToolbarForHabits()
    }

    private fun setupViews(view: View) {
        recyclerView = view.findViewById(R.id.recycler_habits)
        progressIndicator = view.findViewById(R.id.progress_daily)

        val fab = view.findViewById<FloatingActionButton>(R.id.fab_add_habit)
        fab.setOnClickListener { showAddHabitDialog() }

        val shareButton = view.findViewById<View>(R.id.btn_share_progress)
        shareButton.setOnClickListener { shareProgress() }
    }

    private fun setupRecyclerView() {
        adapter = HabitAdapter(habits) { habit, action ->
            when (action) {
                "complete" -> toggleHabitComplete(habit)
                "edit" -> showEditHabitDialog(habit)
                "delete" -> deleteHabit(habit)
                "increment" -> incrementHabitCount(habit)
                "decrement" -> decrementHabitCount(habit)
            }
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun loadHabits() {
        habits.clear()
        habits.addAll(sharedPrefsHelper.getHabits())
        updateProgress()
    }

    private fun saveHabits() {
        sharedPrefsHelper.saveHabits(habits)
        updateProgress()
    }

    private fun updateProgress() {
        if (habits.isEmpty()) {
            progressIndicator.progress = 0
            return
        }

        val completedHabits = habits.count { it.isCompleted }
        val progress = (completedHabits * 100) / habits.size
        progressIndicator.progress = progress
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        val nameEdit = dialogView.findViewById<EditText>(R.id.edit_habit_name)
        val descEdit = dialogView.findViewById<EditText>(R.id.edit_habit_description)
        val targetEdit = dialogView.findViewById<EditText>(R.id.edit_habit_target)

        AlertDialog.Builder(requireContext())
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = nameEdit.text.toString().trim()
                val desc = descEdit.text.toString().trim()
                val target = targetEdit.text.toString().toIntOrNull() ?: 1

                if (name.isNotEmpty()) {
                    val habit = Habit(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        description = desc,
                        targetCount = target
                    )
                    habits.add(habit)
                    adapter.notifyItemInserted(habits.size - 1)
                    saveHabits()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        val nameEdit = dialogView.findViewById<EditText>(R.id.edit_habit_name)
        val descEdit = dialogView.findViewById<EditText>(R.id.edit_habit_description)
        val targetEdit = dialogView.findViewById<EditText>(R.id.edit_habit_target)

        nameEdit.setText(habit.name)
        descEdit.setText(habit.description)
        targetEdit.setText(habit.targetCount.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val name = nameEdit.text.toString().trim()
                val desc = descEdit.text.toString().trim()
                val target = targetEdit.text.toString().toIntOrNull() ?: 1

                if (name.isNotEmpty()) {
                    val index = habits.indexOfFirst { it.id == habit.id }
                    if (index != -1) {
                        val updatedHabit = habit.copy(
                            name = name,
                            description = desc,
                            targetCount = target,
                            // Reset completion if target changed
                            isCompleted = habit.currentCount >= target
                        )
                        habits[index] = updatedHabit
                        adapter.notifyItemChanged(index)
                        saveHabits()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun toggleHabitComplete(habit: Habit) {
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits[index] = habit.copy(isCompleted = !habit.isCompleted)
            adapter.notifyItemChanged(index)
            saveHabits()
        }
    }

    private fun incrementHabitCount(habit: Habit) {
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            val newCount = habit.currentCount + 1
            val isCompleted = newCount >= habit.targetCount

            habits[index] = habit.copy(
                currentCount = newCount,
                isCompleted = isCompleted
            )
            adapter.notifyItemChanged(index)
            saveHabits()

            // Show completion message
            if (isCompleted && !habit.isCompleted) {
                Toast.makeText(requireContext(), "🎉 ${habit.name} completed!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun decrementHabitCount(habit: Habit) {
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1 && habit.currentCount > 0) {
            val newCount = habit.currentCount - 1
            val isCompleted = newCount >= habit.targetCount

            habits[index] = habit.copy(
                currentCount = newCount,
                isCompleted = isCompleted
            )
            adapter.notifyItemChanged(index)
            saveHabits()
        }
    }

    private fun deleteHabit(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete this habit?")
            .setPositiveButton("Delete") { _, _ ->
                val index = habits.indexOfFirst { it.id == habit.id }
                if (index != -1) {
                    habits.removeAt(index)
                    adapter.notifyItemRemoved(index)
                    saveHabits()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun shareProgress() {
        val completedHabits = habits.count { it.isCompleted }
        val totalHabits = habits.size
        val progressText = "My daily wellness progress: $completedHabits/$totalHabits habits completed! 🌟"

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, progressText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Progress"))
    }
}