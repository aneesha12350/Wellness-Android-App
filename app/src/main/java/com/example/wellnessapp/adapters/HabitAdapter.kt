package com.example.wellnessapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.example.wellnessapp.R
import com.example.wellnessapp.models.Habit

class HabitAdapter(
    private val habits: MutableList<Habit>,
    private val onHabitAction: (Habit, String) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    inner class HabitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val checkboxComplete: CheckBox = view.findViewById(R.id.checkbox_complete)
        val textHabitName: TextView = view.findViewById(R.id.text_habit_name)
        val textHabitDesc: TextView = view.findViewById(R.id.text_habit_desc)
        val textHabitProgress: TextView = view.findViewById(R.id.text_habit_progress)
        val btnHabitMenu: MaterialButton = view.findViewById(R.id.btn_habit_menu)
        val btnDecrement: MaterialButton = view.findViewById(R.id.btn_decrement)
        val btnIncrement: MaterialButton = view.findViewById(R.id.btn_increment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]

        holder.textHabitName.text = habit.name
        holder.textHabitDesc.text = habit.description
        holder.textHabitProgress.text = "${habit.currentCount}/${habit.targetCount}"
        holder.checkboxComplete.isChecked = habit.isCompleted

        // Update text appearance based on completion
        if (habit.isCompleted) {
            holder.textHabitName.alpha = 0.6f
            holder.textHabitDesc.alpha = 0.6f
        } else {
            holder.textHabitName.alpha = 1.0f
            holder.textHabitDesc.alpha = 1.0f
        }

        // Handle checkbox clicks
        holder.checkboxComplete.setOnCheckedChangeListener { _, _ ->
            onHabitAction(habit, "complete")
        }

        // Handle increment/decrement buttons
        holder.btnIncrement.setOnClickListener {
            onHabitAction(habit, "increment")
        }

        holder.btnDecrement.setOnClickListener {
            onHabitAction(habit, "decrement")
        }

        // Enable/disable decrement button based on current count
        holder.btnDecrement.isEnabled = habit.currentCount > 0
        holder.btnDecrement.alpha = if (habit.currentCount > 0) 1.0f else 0.5f

        // Handle menu button
        holder.btnHabitMenu.setOnClickListener { view ->
            showPopupMenu(view, habit)
        }
    }

    private fun showPopupMenu(view: View, habit: Habit) {
        val popup = PopupMenu(view.context, view)
        popup.menuInflater.inflate(R.menu.habit_menu, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_edit -> {
                    onHabitAction(habit, "edit")
                    true
                }
                R.id.action_delete -> {
                    onHabitAction(habit, "delete")
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    override fun getItemCount() = habits.size
}