package com.example.mob_dev_portfolio

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton

class VideoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video)

        val backButton: ImageButton = findViewById(R.id.backButton2)

        backButton.setOnClickListener {
            val intent = Intent(this, SocialActivity::class.java)
            startActivity(intent)
            finish()
        }

        val webView: WebView = findViewById(R.id.videoWebView)
        configureWebView(webView)
        webView.loadUrl("https://www.redbull.com/gb-en/best-climbing-videos")
    }

    private fun configureWebView(webView: WebView) {
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = WebViewClient() // Use WebViewClient to handle navigation
    }
}