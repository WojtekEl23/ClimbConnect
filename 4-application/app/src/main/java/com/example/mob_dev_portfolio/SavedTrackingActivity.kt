package com.example.mob_dev_portfolio

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONException
import org.json.JSONObject


class SavedTrackingActivity : AppCompatActivity() {

    data class Session(val id: String, val data: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_tracking)

        val backButton: ImageButton = findViewById(R.id.backButton3)
        val listView: ListView = findViewById(R.id.listView)

        backButton.setOnClickListener {
            finish()
        }

        // Load the saved sessions
        val sessions = loadSessions()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, sessions.map { it.data })
        listView.adapter = adapter
    }

    private fun loadSessions(): List<Session> {
        val sharedPreferences = getSharedPreferences("SessionData", Context.MODE_PRIVATE)
        val sessions = mutableListOf<Session>()

        sharedPreferences.all.forEach { (key, value) ->
            try {
                val sessionData = JSONObject(value.toString())
                val startTime = sessionData.getString("startTime")
                val endTime = sessionData.getString("endTime")
                val grade = sessionData.getString("grade")
                val ropeGrade = sessionData.getString("ropeGrade")
                val notes = sessionData.getString("notes")

                val displayText = "Session: $key\nStart: $startTime\nEnd: $endTime\nGrade: $grade\nRope Grade: $ropeGrade\nNotes: $notes"
                sessions.add(Session(key, displayText))
            } catch (e: JSONException) {
                e.printStackTrace() // Print stack trace or handle error appropriately
            }
        }

        return sessions
    }
}

