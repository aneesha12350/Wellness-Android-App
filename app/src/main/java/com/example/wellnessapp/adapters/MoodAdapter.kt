package com.example.wellnessapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.R
import com.example.wellnessapp.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

class MoodAdapter(
    private val moods: List<MoodEntry>,
    private val onMoodDelete: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emojiText: TextView = itemView.findViewById(R.id.text_mood_emoji)
        val nameText: TextView = itemView.findViewById(R.id.text_mood_name)
        val noteText: TextView = itemView.findViewById(R.id.text_mood_note)
        val dateText: TextView = itemView.findViewById(R.id.text_mood_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moods[position]

        holder.emojiText.text = mood.emoji
        holder.nameText.text = mood.moodName
        holder.noteText.text = if (mood.note.isNotEmpty()) mood.note else "No notes"
        holder.dateText.text = dateFormat.format(Date(mood.timestamp))

        holder.itemView.setOnLongClickListener {
            onMoodDelete(mood)
            true
        }
    }

    override fun getItemCount() = moods.size
}