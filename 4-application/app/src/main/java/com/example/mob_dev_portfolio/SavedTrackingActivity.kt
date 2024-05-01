package com.example.mob_dev_portfolio

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject

class SavedTrackingActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_tracking)

        val backButton: ImageButton = findViewById(R.id.backButton3)
        recyclerView = findViewById(R.id.recyclerView)

        backButton.setOnClickListener {
            val intent = Intent(this, TrackingActivity::class.java)
            startActivity(intent)
            finish()
        }

        val sessions = loadSessions()
        val adapter = SessionAdapter(this, sessions)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun loadSessions(): MutableList<Session> {  // loads sessions from shared preferences
        val sharedPreferences = getSharedPreferences("SessionData", Context.MODE_PRIVATE)
        return sharedPreferences.all.mapNotNull { entry ->
            try {
                val sessionJson = JSONObject(entry.value as String)
                val displayText = buildSessionDisplayText(entry.key, sessionJson)
                Session(entry.key, displayText)
            } catch (e: Exception) {
                null
            }
        }.toMutableList()
    }

    private fun buildSessionDisplayText(sessionId: String, json: JSONObject): String {
        val startTime = json.getString("startTime")
        val endTime = json.getString("endTime")
        val grade = json.getString("grade")
        val ropeGrade = json.getString("ropeGrade")
        val notes = json.getString("notes")
        // returns the individual fields into one display
        return "ID: $sessionId\nStart: $startTime\nEnd: $endTime\nGrade: $grade\nRope Grade: $ropeGrade\nNotes: $notes"
    }
}


