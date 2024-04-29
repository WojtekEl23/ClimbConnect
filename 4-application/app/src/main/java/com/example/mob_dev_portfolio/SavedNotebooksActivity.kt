package com.example.mob_dev_portfolio


import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView

class SavedNotebooksActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_notebooks)

        // Get the list of saved notebooks from the intent extras
        val savedNotebooks = intent.getStringArrayListExtra("savedNotebooks") ?: ArrayList()

        // Set up ListView to display the saved notebooks
        val listView: ListView = findViewById(R.id.listView)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, savedNotebooks)
        listView.adapter = adapter
    }
}
