package com.example.mob_dev_portfolio

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class SavedTrackingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_tracking)

        val backButton: ImageButton = findViewById(R.id.backButton3)
        val listView: ListView = findViewById(R.id.listView)

        backButton.setOnClickListener {
            finish()
        }

        // Load saved sessions
        val sessions = loadSessions()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, sessions)
        listView.adapter = adapter
    }

    private fun loadSessions(): List<String> {
        val sharedPreferences = getSharedPreferences("SessionData", MODE_PRIVATE)
        val startTime = sharedPreferences.getString("startTime", "No session saved")
        val endTime = sharedPreferences.getString("endTime", "")
        val grade = sharedPreferences.getString("grade", "")
        val ropeGrade = sharedPreferences.getString("ropeGrade", "")
        val notes = sharedPreferences.getString("notes", "")

        // If no session data was found, return placeholder text
        if (startTime == "No session saved") return listOf(startTime)

        // all session information into a string
        val sessionInfo = "Start: $startTime\nEnd: $endTime\nGrade: $grade\nRope Grade: $ropeGrade\nNotes: $notes"
        return listOf(sessionInfo)
    }
}

