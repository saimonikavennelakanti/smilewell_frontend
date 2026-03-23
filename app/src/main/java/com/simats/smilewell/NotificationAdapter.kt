package com.simats.smilewell

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.smilewell.api.Notification
import java.text.SimpleDateFormat
import java.util.Locale

class NotificationAdapter(private var notifications: List<Notification>) :
    RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    class NotificationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val iconBg: View = view.findViewById(R.id.iconBg)
        val ivIcon: ImageView = view.findViewById(R.id.ivIcon)
        val tvTitle: TextView = view.findViewById(R.id.tvNotifTitle)
        val tvMessage: TextView = view.findViewById(R.id.tvNotifMessage)
        val tvTime: TextView = view.findViewById(R.id.tvNotifTime)
        val ivIndicator: View = view.findViewById(R.id.ivIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val notif = notifications[position]
        holder.tvTitle.text = notif.title
        holder.tvMessage.text = notif.message
        holder.ivIndicator.visibility = if (notif.is_read) View.GONE else View.VISIBLE

        // Parse and format time
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            val date = inputFormat.parse(notif.created_at)
            if (date != null) {
                holder.tvTime.text = outputFormat.format(date)
            } else {
                holder.tvTime.text = notif.created_at
            }
        } catch (e: Exception) {
            holder.tvTime.text = notif.created_at
        }

        // Set icon and background based on type
        when (notif.type) {
            "medicine" -> {
                holder.iconBg.setBackgroundResource(R.drawable.bg_notification_orange)
                holder.ivIcon.setImageResource(R.drawable.ic_pill_notification)
            }
            "missed" -> {
                holder.iconBg.setBackgroundResource(R.drawable.bg_notification_orange)
                holder.ivIcon.setImageResource(R.drawable.ic_warning_circle)
            }
            "visit" -> {
                holder.iconBg.setBackgroundResource(R.drawable.bg_notification_teal)
                holder.ivIcon.setImageResource(R.drawable.ic_calendar_notification)
            }
            else -> {
                holder.iconBg.setBackgroundResource(R.drawable.bg_notification_blue)
                holder.ivIcon.setImageResource(R.drawable.ic_info_notification)
            }
        }
    }

    override fun getItemCount() = notifications.size

    fun updateData(newNotifications: List<Notification>) {
        notifications = newNotifications
        notifyDataSetChanged()
    }
}
