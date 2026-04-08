package com.example.tasks.ui.taskedit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.tasks.R
import com.example.tasks.data.repository.TaskRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskEditActivity : AppCompatActivity() {

    private lateinit var viewModel: TaskEditViewModel
    private var taskId: Long? = null

    private lateinit var nameEditText: EditText
    private lateinit var dateButton: Button
    private lateinit var timeStartButton: Button
    private lateinit var timeFinishButton: Button
    private lateinit var descriptionEditText: EditText
    private lateinit var saveButton: Button
    private lateinit var deleteButton: Button

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private var selectedDate: Calendar = Calendar.getInstance()
    private var selectedStartTime: Calendar = Calendar.getInstance()
    private var selectedFinishTime: Calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_edit)

        taskId = intent.getLongExtra("TASK_ID", -1).takeIf { it != -1L }

        val repository = TaskRepository(applicationContext)
        viewModel = ViewModelProvider(
            this,
            TaskEditViewModelFactory(repository, taskId)
        )[TaskEditViewModel::class.java]

        initViews()
        observeViewModel()
    }

    private fun initViews() {
        nameEditText = findViewById(R.id.nameEditText)
        dateButton = findViewById(R.id.dateButton)
        timeStartButton = findViewById(R.id.timeStartButton)
        timeFinishButton = findViewById(R.id.timeFinishButton)
        descriptionEditText = findViewById(R.id.descriptionEditText)
        saveButton = findViewById(R.id.saveButton)
        deleteButton = findViewById(R.id.deleteButton)

        dateButton.setOnClickListener { showDatePicker() }
        timeStartButton.setOnClickListener { showTimePicker(true) }
        timeFinishButton.setOnClickListener { showTimePicker(false) }
        saveButton.setOnClickListener { saveTask() }
        deleteButton.setOnClickListener { deleteTask() }
    }

    private fun observeViewModel() {
        viewModel.task.observe(this) { task ->
            task?.let {
                nameEditText.setText(it.name)
                descriptionEditText.setText(it.description)
                selectedDate.timeInMillis = it.dateStart * 1000
                selectedStartTime.timeInMillis = it.dateStart * 1000
                selectedFinishTime.timeInMillis = it.dateFinish * 1000
                updateButtonsText()
                deleteButton.visibility = View.VISIBLE
            }
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate.set(year, month, dayOfMonth)
                updateButtonsText()
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker(isStartTime: Boolean) {
        val calendar = if (isStartTime) selectedStartTime else selectedFinishTime

        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                if (isStartTime) {
                    selectedStartTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    selectedStartTime.set(Calendar.MINUTE, minute)
                } else {
                    selectedFinishTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    selectedFinishTime.set(Calendar.MINUTE, minute)
                }
                updateButtonsText()
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun updateButtonsText() {
        dateButton.text = dateFormat.format(selectedDate.time)
        timeStartButton.text = timeFormat.format(selectedStartTime.time)
        timeFinishButton.text = timeFormat.format(selectedFinishTime.time)
    }

    private fun saveTask() {
        val name = nameEditText.text.toString()

        if (name.isBlank()) {
            nameEditText.error = "Введите название"
            return
        }

        // Собираем timestamp из выбранных даты и времени
        val startTimestamp = combineDateTime(selectedDate, selectedStartTime)
        val finishTimestamp = combineDateTime(selectedDate, selectedFinishTime)

        if (finishTimestamp <= startTimestamp) {
            Toast.makeText(this, "Время окончания должно быть позже времени начала", Toast.LENGTH_SHORT).show()
            return
        }

        val description = descriptionEditText.text.toString()

        if (taskId == null) {
            // Создание новой задачи
            val newId = System.currentTimeMillis() / 1000 // временный ID
            viewModel.createTask(newId, startTimestamp, finishTimestamp, name, description)
        } else {
            // Обновление существующей
            viewModel.updateTask(taskId!!, startTimestamp, finishTimestamp, name, description)
        }

        Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun deleteTask() {
        taskId?.let {
            viewModel.deleteTask(it)
            Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun combineDateTime(date: Calendar, time: Calendar): Long {
        val result = Calendar.getInstance()
        result.set(Calendar.YEAR, date.get(Calendar.YEAR))
        result.set(Calendar.MONTH, date.get(Calendar.MONTH))
        result.set(Calendar.DAY_OF_MONTH, date.get(Calendar.DAY_OF_MONTH))
        result.set(Calendar.HOUR_OF_DAY, time.get(Calendar.HOUR_OF_DAY))
        result.set(Calendar.MINUTE, time.get(Calendar.MINUTE))
        result.set(Calendar.SECOND, 0)
        return result.timeInMillis / 1000
    }
}