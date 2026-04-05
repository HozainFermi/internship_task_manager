package com.example.tasks.ui.tasks

import android.content.Intent
import android.os.Bundle
import android.widget.CalendarView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tasks.R
import com.example.tasks.data.local.entity.TaskEntity
import com.example.tasks.data.repository.TaskRepository
import com.example.tasks.ui.taskedit.TaskEditActivity
import com.example.tasks.utils.DateUtils
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.time.LocalDate
import java.time.ZoneId

class TasksActivity : AppCompatActivity() {

    private lateinit var viewModel: TasksViewModel
    private lateinit var adapter: TimeSlotsAdapter
    private lateinit var calendarView: CalendarView
    private lateinit var recyclerView: RecyclerView

    private var currentSelectedDate: LocalDate = LocalDate.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tasks)

        val repository = TaskRepository(applicationContext)
        viewModel = ViewModelProvider(
            this,
            TasksViewModelFactory(repository)
        )[TasksViewModel::class.java]

        initViews()
        setupCalendar()
        setupRecyclerView()
        observeViewModel()

        // Загружаем начальные данные из JSON
        viewModel.loadInitialData()

        // Загружаем задачи для сегодняшнего дня
        val todayTimestamp = DateUtils.localDateToTimestamp(currentSelectedDate)
        viewModel.loadTasksForDay(todayTimestamp)
    }

    private fun initViews() {
        calendarView = findViewById(R.id.calendarView)
        recyclerView = findViewById(R.id.timeSlotsRecyclerView)

        val addTaskFab = findViewById<FloatingActionButton>(R.id.addTaskFab)
        addTaskFab.setOnClickListener {
            val intent = Intent(this, TaskEditActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupCalendar() {
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->

            val selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
            currentSelectedDate = selectedDate
            val timestamp = DateUtils.localDateToTimestamp(selectedDate)
            viewModel.loadTasksForDay(timestamp)
        }

        val today = LocalDate.now()
        calendarView.date = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun setupRecyclerView() {
        adapter = TimeSlotsAdapter { task ->

            val intent = Intent(this, TaskEditActivity::class.java)
            intent.putExtra("TASK_ID", task.id)
            startActivity(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.tasksForSelectedDay.observe(this) { tasks ->
            updateTimeSlots(tasks)
        }
    }

    private fun updateTimeSlots(tasks: List<TaskEntity>) {
        val timeSlots = generateTimeSlotsForDay(currentSelectedDate, tasks)
        adapter.submitList(timeSlots)
    }

    private fun generateTimeSlotsForDay(date: LocalDate, tasks: List<TaskEntity>): List<TimeSlot> {
        val slots = mutableListOf<TimeSlot>()
        val startOfDayTimestamp = DateUtils.localDateToTimestamp(date)

        for (hour in 0..23) {
            val hourStart = hour
            val hourEnd = hour + 1
            val slotStartTimestamp = startOfDayTimestamp + (hour * 3600L)
            val slotEndTimestamp = startOfDayTimestamp + ((hour + 1) * 3600L)


            val taskInSlot = tasks.find { task ->
                (task.dateStart >= slotStartTimestamp && task.dateStart < slotEndTimestamp) ||
                        (task.dateFinish > slotStartTimestamp && task.dateFinish <= slotEndTimestamp) ||
                        (task.dateStart <= slotStartTimestamp && task.dateFinish >= slotEndTimestamp)
            }

            slots.add(TimeSlot(hourStart, hourEnd, taskInSlot))
        }
        return slots
    }
}