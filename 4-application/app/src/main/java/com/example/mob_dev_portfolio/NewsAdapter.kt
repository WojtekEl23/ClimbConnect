package com.example.mob_dev_portfolio

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class NewsAdapter(private val articles: List<NewsArticle>) : RecyclerView.Adapter<NewsAdapter.NewsViewHolder>() {

    class NewsViewHolder(view: View) : RecyclerView.ViewHolder(view) { // nested class that represents the individual item views in the list
        val title: TextView = view.findViewById(R.id.titleText)
        val description: TextView = view.findViewById(R.id.descriptionText)
        val imageView: ImageView = view.findViewById(R.id.imageView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.article_item, parent, false)
        return NewsViewHolder(view)  // inflates each article item
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        val article = articles[position] // binds information to existing viewHolders
        holder.title.text = article.title
        holder.description.text = article.description
        Picasso.get().load(article.urlToImage).into(holder.imageView)  // Using Picasso to load images
    }

    override fun getItemCount() = articles.size // returns number of articles fetched
}