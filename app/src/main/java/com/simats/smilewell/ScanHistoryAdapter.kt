package com.simats.smilewell

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.simats.smilewell.api.RetrofitClient
import com.simats.smilewell.api.ScanHistoryItem
import java.text.SimpleDateFormat
import java.util.Locale

class ScanHistoryAdapter(private val scanList: List<ScanHistoryItem>) :
    RecyclerView.Adapter<ScanHistoryAdapter.ScanViewHolder>() {

    class ScanViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvScanDate: TextView = view.findViewById(R.id.tvScanDate)
        val tvScanTime: TextView = view.findViewById(R.id.tvScanTime)
        val tvScanStatus: TextView = view.findViewById(R.id.tvScanStatus)
        val tvProblem: TextView = view.findViewById(R.id.tvProblem)
        val tvConfidence: TextView = view.findViewById(R.id.tvConfidence)
        val tvRecommendation: TextView = view.findViewById(R.id.tvRecommendation)
        val ivScanImage: ImageView = view.findViewById(R.id.ivScanImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScanViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_scan_log, parent, false)
        return ScanViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScanViewHolder, position: Int) {
        val scan = scanList[position]
        
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = inputFormat.parse(scan.created_at ?: "")
            if (date != null) {
                holder.tvScanDate.text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date)
                holder.tvScanTime.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(date)
            } else {
                holder.tvScanDate.text = scan.created_at
                holder.tvScanTime.text = ""
            }
        } catch (e: Exception) {
            holder.tvScanDate.text = scan.created_at
            holder.tvScanTime.text = ""
        }

        val riskLevel = scan.risk_level?.uppercase() ?: "UNKNOWN"
        holder.tvScanStatus.text = "RISK: $riskLevel"
        holder.tvProblem.text = scan.problem_detected ?: "No problems detected"
        holder.tvConfidence.text = "Confidence: ${scan.confidence_percentage ?: "0"}%"
        holder.tvRecommendation.text = scan.recommendation ?: "Keep tracking your daily habits."

        when (riskLevel) {
            "HIGH", "SEVERE" -> holder.tvScanStatus.setTextColor(Color.parseColor("#EF4444")) // Red
            "MODERATE" -> holder.tvScanStatus.setTextColor(Color.parseColor("#F59E0B")) // Orange
            "LOW" -> holder.tvScanStatus.setTextColor(Color.parseColor("#138A7F")) // Green
            else -> holder.tvScanStatus.setTextColor(Color.parseColor("#64748B")) // Slate
        }

        val imageUrl = scan.image_url
        if (imageUrl != null && imageUrl.isNotEmpty()) {
            val fullUrl = if (imageUrl.startsWith("http")) imageUrl else RetrofitClient.BASE_URL + imageUrl
            Glide.with(holder.itemView.context)
                .load(fullUrl)
                .placeholder(R.drawable.ic_image_placeholder)
                .centerCrop()
                .into(holder.ivScanImage)
        } else {
            holder.ivScanImage.setImageResource(R.drawable.ic_image_placeholder)
        }
    }

    override fun getItemCount() = scanList.size
}
