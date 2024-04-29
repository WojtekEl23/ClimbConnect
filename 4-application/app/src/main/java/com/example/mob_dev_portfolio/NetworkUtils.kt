package com.example.mob_dev_portfolio

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Response
import java.io.IOException
import android.util.Log

class NetworkUtils {

    private val client = OkHttpClient()

    fun makeHttpRequest(url: String, callback: (String?) -> Unit) {
        Log.d("NetworkUtils", "Request URL: $url")  // Log the request

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("NetworkUtils", "HTTP Request Failed", e)  // Log failures if any
                callback(null) // Pass null or error message to the callback to handle error
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    Log.d("NetworkUtils", "Response: $responseBody")  // Log successful response
                    callback(responseBody)
                } else {
                    Log.e("NetworkUtils", "HTTP Error: ${response.code}")  // Log HTTP errors
                    callback(null) // Handle the case where the server responds with an error
                }
            }
        })
    }
}

