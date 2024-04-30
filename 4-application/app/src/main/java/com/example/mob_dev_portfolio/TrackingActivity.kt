package com.example.mob_dev_portfolio

import android.app.TimePickerDialog
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.EditText
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import java.io.FileOutputStream
import java.io.IOException
import java.util.*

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

        // Load saved texts from SharedPreferences
        loadSavedTexts()

        backButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Setup start time picker
        startTimeEditText.setOnClickListener {
            showTimePickerDialog { time -> startTimeEditText.setText(time) }
        }

        // Setup end time picker
        endTimeEditText.setOnClickListener {
            showTimePickerDialog { time -> endTimeEditText.setText(time) }
        }


        // Set up bouldering grade spinner
        ArrayAdapter.createFromResource(
            this,
            R.array.bouldering_grades,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            gradeSpinner.adapter = adapter
        }

        // Set up rope grade spinner
        ArrayAdapter.createFromResource(
            this,
            R.array.rope_grades,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            ropeGradeSpinner.adapter = adapter
        }

        saveButton.setOnClickListener {
            val textToSave = notebookEditText.text.toString()
            if (textToSave.isNotEmpty()) {
                saveTextToFile(textToSave)
                // hide keyboard
                notebookEditText.clearFocus()
                // Add the saved text to the list
                savedTexts.add(textToSave)
                // Save the updated list to SharedPreferences
                saveTextsToSharedPreferences()
                Toast.makeText(this, "Text saved successfully", Toast.LENGTH_SHORT).show()
                // Clear EditText after saving
                notebookEditText.text.clear()
            } else {
                Toast.makeText(this, "Nothing to save", Toast.LENGTH_SHORT).show()
            }
        }

        viewNotebooks.setOnClickListener {
            val intent = Intent(this, SavedTrackingActivity::class.java)
            // Pass the list of saved notebooks to SavedNotebooksActivity
            intent.putStringArrayListExtra("savedNotebooks", ArrayList(savedTexts))
            startActivity(intent)
        }
    }

    private fun saveTextToFile(text: String) {
        val timestamp = System.currentTimeMillis()
        val fileName = "session_$timestamp.txt"
        try {
            val fileOutputStream: FileOutputStream = openFileOutput(fileName, MODE_PRIVATE)
            fileOutputStream.write(text.toByteArray())
            fileOutputStream.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun saveTextsToSharedPreferences() {
        val sharedPreferences = getSharedPreferences("TrackingPref", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putStringSet("savedTexts", savedTexts.toSet())
        editor.apply()
    }

    private fun loadSavedTexts() {
        val sharedPreferences = getSharedPreferences("NotebookPrefs", MODE_PRIVATE)
        val savedTextsSet = sharedPreferences.getStringSet("savedTexts", setOf())
        savedTexts.clear()
        savedTexts.addAll(savedTextsSet ?: emptySet())
    }

    private fun showTimePickerDialog(onTimeSet: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val timePickerDialog = TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                // Format the time in a string
                val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)
                onTimeSet(formattedTime)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
        timePickerDialog.show()
    }
}



