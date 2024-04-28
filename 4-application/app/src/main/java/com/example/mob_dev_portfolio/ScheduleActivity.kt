package com.example.mob_dev_portfolio

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageButton

class ScheduleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule)

        // Find the back button view by ID
        val backButton: ImageButton = findViewById(R.id.backButton2)

        // Set click listener for the back button
        backButton.setOnClickListener {
            // Navigate back to the home page (assuming MainActivity is your home page)
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}