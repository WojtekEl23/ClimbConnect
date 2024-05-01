package com.example.mob_dev_portfolio

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton


class TutorialActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutorial)

        val backButton: ImageButton = findViewById(R.id.backButton2)

        backButton.setOnClickListener {
            val intent = Intent(this, SocialActivity::class.java)
            startActivity(intent)
            finish()
        }

        val webView: WebView = findViewById(R.id.tutorialWebView)
        configureWebView(webView)
        webView.loadUrl("https://www.psychi.co.uk/blogs/climbing/7-bouldering-climbing-moves-for-beginners")
    }

    private fun configureWebView(webView: WebView) {
        webView.settings.javaScriptEnabled = true  // Enable JavaScript if needed
        webView.webViewClient = WebViewClient()   // Use WebViewClient to handle navigation
    }
}