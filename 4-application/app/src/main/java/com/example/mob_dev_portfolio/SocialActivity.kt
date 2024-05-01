package com.example.mob_dev_portfolio

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton

class SocialActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_social)


        val backButton: ImageButton = findViewById(R.id.backButton2)

        backButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        val newsButton = findViewById<Button>(R.id.newsButton)
        newsButton.setOnClickListener {
            startActivity(Intent(this, NewsActivity::class.java))
        }

        val tutorialsButton = findViewById<Button>(R.id.tutorialsButton)
        tutorialsButton.setOnClickListener {
            startActivity(Intent(this, TutorialActivity::class.java))
        }

        val videosButton = findViewById<Button>(R.id.videosButton)
        videosButton.setOnClickListener {
            startActivity(Intent(this, VideoActivity::class.java))
        }
    }
}