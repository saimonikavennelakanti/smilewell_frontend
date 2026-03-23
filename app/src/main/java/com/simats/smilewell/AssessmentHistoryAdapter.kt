package com.simats.smilewell

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.smilewell.api.AssessmentHistoryItem
import java.text.SimpleDateFormat
import java.util.Locale

class AssessmentHistoryAdapter(
    private val historyList: List<AssessmentHistoryItem>
) : RecyclerView.Adapter<AssessmentHistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvLogDate: TextView = itemView.findViewById(R.id.tvLogDate)
        val tvLogTime: TextView = itemView.findViewById(R.id.tvLogTime)
        val tvOralScore: TextView = itemView.findViewById(R.id.tvOralScore)
        val tvMentalScore: TextView = itemView.findViewById(R.id.tvMentalScore)
        val tvViewReport: TextView = itemView.findViewById(R.id.tvViewReport)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_health_log, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = historyList[position]

        // Prefer explicit date and time if available
        if (!item.date.isNullOrEmpty() && !item.time.isNullOrEmpty()) {
            holder.tvLogDate.text = item.date
            holder.tvLogTime.text = item.time
        } else {
            // Fallback: Parse standard ISO date string from 'created_at'
            try {
                if (!item.created_at.isNullOrEmpty()) {
                    val parser = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    val dateObj = parser.parse(item.created_at)
                    
                    if (dateObj != null) {
                        val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                        val timeFormatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
                        
                        holder.tvLogDate.text = dateFormatter.format(dateObj)
                        holder.tvLogTime.text = timeFormatter.format(dateObj)
                    } else {
                        holder.tvLogDate.text = "Unknown Date"
                        holder.tvLogTime.text = ""
                    }
                } else {
                    holder.tvLogDate.text = "Unknown Date"
                    holder.tvLogTime.text = ""
                }
            } catch (e: Exception) {
                holder.tvLogDate.text = item.created_at ?: "Unknown Date"
                holder.tvLogTime.text = ""
            }
        }

        holder.tvOralScore.text = "${item.oral_score}%"
        holder.tvMentalScore.text = "${item.mental_score}%"

        holder.tvViewReport.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ViewFullDetailsActivity::class.java)
            // Pass scores for report display
            intent.putExtra("oral_score", item.oral_score)
            intent.putExtra("mental_score", item.mental_score)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = historyList.size
}
