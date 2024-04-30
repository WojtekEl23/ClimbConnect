package com.example.mob_dev_portfolio

import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.text.SimpleDateFormat


class TrackingActivity : AppCompatActivity() {

    private val savedTexts = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tracking)

        val backButton: ImageButton = findViewById(R.id.backButton)
        val notebookEditText: EditText = findViewById(R.id.notebookEditText)
        val saveButton: Button = findViewById(R.id.saveButton)
        val viewNotebooks: Button = findViewById(R.id.saved_tracking)
        val startTimeEditText: EditText = findViewById(R.id.startTimeEditText)
        val endTimeEditText: EditText = findViewById(R.id.endTimeEditText)
        val gradeSpinner: Spinner = findViewById(R.id.gradeSpinner)
        val ropeGradeSpinner: Spinner = findViewById(R.id.ropeGradeSpinner)


        backButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        startTimeEditText.setOnClickListener {
            showTimePickerDialog { time -> startTimeEditText.setText(time) }
        }

        endTimeEditText.setOnClickListener {
            showTimePickerDialog { time -> endTimeEditText.setText(time) }
        }

        ArrayAdapter.createFromResource(
            this,
            R.array.bouldering_grades,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            gradeSpinner.adapter = adapter
        }

        ArrayAdapter.createFromResource(
            this,
            R.array.rope_grades,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            ropeGradeSpinner.adapter = adapter
        }

        saveButton.setOnClickListener {
            val startTime = startTimeEditText.text.toString()
            val endTime = endTimeEditText.text.toString()
            val grade = gradeSpinner.selectedItem.toString()
            val ropeGrade = ropeGradeSpinner.selectedItem.toString()
            val notes = notebookEditText.text.toString()

            saveSessionData(startTime, endTime, grade, ropeGrade, notes)
            Toast.makeText(this, "Session saved successfully!", Toast.LENGTH_SHORT).show()
            clearInputs()
        }

        viewNotebooks.setOnClickListener {
            val intent = Intent(this, SavedTrackingActivity::class.java)
            intent.putStringArrayListExtra("savedNotebooks", ArrayList(savedTexts))
            startActivity(intent)
        }
    }


    private fun saveSessionData(startTime: String, endTime: String, grade: String, ropeGrade: String, notes: String) {
        val sharedPreferences = getSharedPreferences("SessionData", Context.MODE_PRIVATE)

        // Format the current date and time as a string
        val dateFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
        val sessionId = "Session_${dateFormat.format(System.currentTimeMillis())}"  // E.g., "Session_2024-04-12_14-08-53"

        val sessionInfo = JSONObject().apply {
            put("startTime", startTime)
            put("endTime", endTime)
            put("grade", grade)
            put("ropeGrade", ropeGrade)
            put("notes", notes)
        }.toString()

        with(sharedPreferences.edit()) {
            putString(sessionId, sessionInfo)
            apply()
        }
    }


    private fun showTimePickerDialog(onTimeSet: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val timePickerDialog = TimePickerDialog(
            this,
            TimePickerDialog.OnTimeSetListener { _, hourOfDay, minute ->
                val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)
                onTimeSet(formattedTime)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
        timePickerDialog.show()
    }

    private fun clearInputs() {
        findViewById<EditText>(R.id.startTimeEditText).setText("")
        findViewById<EditText>(R.id.endTimeEditText).setText("")
        findViewById<EditText>(R.id.notebookEditText).setText("")
        findViewById<Spinner>(R.id.gradeSpinner).setSelection(0)
        findViewById<Spinner>(R.id.ropeGradeSpinner).setSelection(0)
    }
}

