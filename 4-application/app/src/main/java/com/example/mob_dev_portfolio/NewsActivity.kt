package com.example.mob_dev_portfolio

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NewsActivity : AppCompatActivity() {

    private lateinit var retrofit: Retrofit
    private lateinit var newsService: NewsService
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news)

        val backButton: ImageButton = findViewById(R.id.backButton2)

        recyclerView = findViewById(R.id.newsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        retrofit = Retrofit.Builder()
            .baseUrl("https://newsapi.org/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        newsService = retrofit.create(NewsService::class.java)

        fetchNews()

        backButton.setOnClickListener {
            val intent = Intent(this, SocialActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun fetchNews() {
        val call = newsService.getNews("bouldering", "bb6c18b431ad4d369515183250dd4fc0")
        call.enqueue(object : Callback<NewsResponse> { // get bouldering related news articles
            override fun onResponse(call: Call<NewsResponse>, response: Response<NewsResponse>) {
                if (response.isSuccessful) {
                    // Create adapter with fetched articles
                    val articles = response.body()?.articles ?: emptyList()
                    // Set adapter to RecyclerView
                    recyclerView.adapter = NewsAdapter(articles)
                } else {
                    // log error
                    Toast.makeText(this@NewsActivity, "Failed to retrieve news: ${response.errorBody()?.string()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<NewsResponse>, t: Throwable) {
                Toast.makeText(this@NewsActivity, "An error occurred: ${t.message}", Toast.LENGTH_LONG).show() // log error
            }
        })
    }
}

