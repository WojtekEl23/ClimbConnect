package com.example.mob_dev_portfolio

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SessionAdapter(private val context: Context, private val sessions: MutableList<Session>) :
    RecyclerView.Adapter<SessionAdapter.SessionViewHolder>() {

    class SessionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val sessionText: TextView = view.findViewById(R.id.session_text)  // Ensure this ID matches your layout
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_session, parent, false)
        return SessionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        val session = sessions[position]
        holder.sessionText.text = session.data

        holder.itemView.setOnClickListener {
            showDeleteDialog(session, position)
        }
    }

    override fun getItemCount(): Int = sessions.size

    private fun showDeleteDialog(session: Session, position: Int) {
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Delete Session")
        builder.setMessage("Are you sure you want to delete this session?")

        builder.setPositiveButton("Delete") { _, _ ->
            deleteSession(session, position)
        }

        builder.setNegativeButton("Cancel", null)
        builder.create().show()
    }

    private fun deleteSession(session: Session, position: Int) {
        sessions.removeAt(position)
        notifyItemRemoved(position)
        deleteSessionData(session.id)
    }

    private fun deleteSessionData(id: String) {
        val sharedPreferences = context.getSharedPreferences("SessionData", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            remove(id)
            apply()
        }
    }
}

