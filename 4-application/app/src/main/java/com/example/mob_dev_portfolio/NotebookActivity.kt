package com.example.mob_dev_portfolio

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.widget.ImageButton
import android.widget.EditText
import android.widget.Button
import android.widget.Toast
import java.io.FileOutputStream
import java.io.IOException
import java.util.*

class NotebookActivity : AppCompatActivity() {

    private val savedTexts = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notebook)

        val backButton: ImageButton = findViewById(R.id.backButton)
        val notebookEditText: EditText = findViewById(R.id.notebookEditText)
        val saveButton: Button = findViewById(R.id.saveButton)
        val viewNotebooks: Button = findViewById(R.id.viewNotebooks)

        // Load saved texts from SharedPreferences
        loadSavedTexts()

        backButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        saveButton.setOnClickListener {
            val textToSave = notebookEditText.text.toString()
            if (textToSave.isNotEmpty()) {
                saveTextToFile(textToSave)
                // Clear focus from EditText to hide keyboard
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
            val intent = Intent(this, SavedNotebooksActivity::class.java)
            // Pass the list of saved notebooks to SavedNotebooksActivity
            intent.putStringArrayListExtra("savedNotebooks", ArrayList(savedTexts))
            startActivity(intent)
        }
    }

    private fun saveTextToFile(text: String) {
        val timestamp = System.currentTimeMillis()
        val fileName = "notebook_$timestamp.txt"
        try {
            val fileOutputStream: FileOutputStream = openFileOutput(fileName, MODE_PRIVATE)
            fileOutputStream.write(text.toByteArray())
            fileOutputStream.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun saveTextsToSharedPreferences() {
        val sharedPreferences = getSharedPreferences("NotebookPrefs", MODE_PRIVATE)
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
}


