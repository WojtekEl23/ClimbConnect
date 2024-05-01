package com.example.mob_dev_portfolio

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsService { // used for searching articles in activity
    @GET("everything")
    fun getNews(
        @Query("q") query: String,
        @Query("apiKey") apiKey: String
    ): Call<NewsResponse>
}