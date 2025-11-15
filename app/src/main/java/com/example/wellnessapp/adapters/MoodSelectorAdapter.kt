package com.example.wellnessapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.R
import com.example.wellnessapp.data.MoodOption

class MoodSelectorAdapter(
    private var moods: List<MoodOption>,
    private val onMoodSelected: (MoodOption) -> Unit
) : RecyclerView.Adapter<MoodSelectorAdapter.MoodViewHolder>() {

    private var selectedPosition = -1

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emojiText: TextView = itemView.findViewById(R.id.tv_emoji)
        val nameText: TextView = itemView.findViewById(R.id.tv_mood_name)

        init {
            itemView.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = adapterPosition
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)
                onMoodSelected(moods[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mood_selector, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moods[position]
        holder.emojiText.text = mood.emoji
        holder.nameText.text = mood.name

        // Highlight selected item
        if (position == selectedPosition) {
            holder.itemView.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.mood_selected)
            )
        } else {
            holder.itemView.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, android.R.color.transparent)
            )
        }
    }

    override fun getItemCount() = moods.size

    fun updateMoods(newMoods: List<MoodOption>) {
        moods = newMoods
        selectedPosition = -1
        notifyDataSetChanged()
    }
}