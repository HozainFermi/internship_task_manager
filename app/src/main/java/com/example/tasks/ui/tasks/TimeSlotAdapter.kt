package com.example.tasks.ui.tasks

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.tasks.R
import com.example.tasks.data.local.entity.TaskEntity
import com.example.tasks.utils.DateUtils

data class TimeSlot(
    val hourStart: Int,
    val hourEnd: Int,
    val task: TaskEntity? = null
)

class TimeSlotsAdapter(private val onTaskClick: (TaskEntity) -> Unit) : RecyclerView.Adapter<TimeSlotsAdapter.TimeSlotViewHolder>() {

    private var timeSlots: List<TimeSlot> = emptyList()

    fun submitList(slots: List<TimeSlot>) {
        timeSlots = slots
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimeSlotViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_time_slot, parent, false)
        return TimeSlotViewHolder(view)
    }

    override fun onBindViewHolder(holder: TimeSlotViewHolder, position: Int) {
        holder.bind(timeSlots[position], onTaskClick)
    }

    override fun getItemCount(): Int = timeSlots.size

    class TimeSlotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val timeRangeTextView: TextView = itemView.findViewById(R.id.timeRangeTextView)
        private val taskNameTextView: TextView = itemView.findViewById(R.id.taskNameTextView)
        private val taskTimeTextView: TextView = itemView.findViewById(R.id.taskTimeTextView)

        fun bind(timeSlot: TimeSlot, onTaskClick: (TaskEntity) -> Unit) {
            timeRangeTextView.text = String.format("%02d:00 - %02d:00", timeSlot.hourStart, timeSlot.hourEnd)

            if (timeSlot.task != null) {
                taskNameTextView.text = timeSlot.task.name
                taskNameTextView.visibility = View.VISIBLE
                taskTimeTextView.text = "${DateUtils.formatTime(timeSlot.task.dateStart)} - ${DateUtils.formatTime(timeSlot.task.dateFinish)}"
                taskTimeTextView.visibility = View.VISIBLE
                itemView.setOnClickListener { onTaskClick(timeSlot.task) }
            } else {
                taskNameTextView.visibility = View.GONE
                taskTimeTextView.visibility = View.GONE
                itemView.setOnClickListener(null)
            }
        }


    }
}