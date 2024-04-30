package com.example.mob_dev_portfolio
import android.app.AlertDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SessionAdapter(private val context: Context, private val sessions: MutableList<Session>) :
    RecyclerView.Adapter<SessionAdapter.SessionViewHolder>() {

    class SessionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val sessionText: TextView = view.findViewById(R.id.session_text)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_session, parent, false)
        return SessionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        val session = sessions[position]
        holder.sessionText.text = session.data

        holder.itemView.setOnClickListener {
            showEditDialog(session, position)
        }
    }

    override fun getItemCount(): Int = sessions.size



    private fun showEditDialog(session: Session, position: Int) {
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Edit Session")

        val input = EditText(context)
        input.setText(session.data)
        builder.setView(input)

        builder.setPositiveButton("Save") { _, _ ->
            val editedText = input.text.toString()
            updateSession(session.id, editedText, position)
        }

        builder.setNegativeButton("Cancel", null)

        builder.create().show()
    }

    private fun updateSession(sessionId: String, newData: String, position: Int) {
        // Update the data in the list
        sessions[position].data = newData

        // Log for debugging
        Log.d("SessionAdapter", "Updated session at position $position with new data: $newData")

        // Notify the RecyclerView about the data change
        notifyItemChanged(position)

        // Save the updated data to SharedPreferences
        saveSessionData(sessionId, newData)
    }

    private fun saveSessionData(id: String, data: String) {
        val sharedPreferences = context.getSharedPreferences("SessionData", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putString(id, data)
            apply()
        }
        // Log to confirm data saved
        Log.d("SessionAdapter", "Session data saved for $id: $data")
    }
}

