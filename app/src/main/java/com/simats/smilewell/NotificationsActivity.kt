package com.simats.smilewell

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.smilewell.api.Notification
import com.simats.smilewell.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NotificationsActivity : AppCompatActivity() {
    private lateinit var rvNotifications: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: NotificationAdapter
    private lateinit var sessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notifications)

        sessionManager = UserSessionManager(this)
        rvNotifications = findViewById(R.id.rvNotifications)
        tvEmpty = findViewById(R.id.tvEmpty)

        rvNotifications.layoutManager = LinearLayoutManager(this)
        adapter = NotificationAdapter(emptyList())
        rvNotifications.adapter = adapter

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            finish()
        }

        fetchNotifications()
    }

    private fun fetchNotifications() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        RetrofitClient.instance.getNotifications(userId).enqueue(object : Callback<List<Notification>> {
            override fun onResponse(call: Call<List<Notification>>, response: Response<List<Notification>>) {
                if (response.isSuccessful) {
                    val notifications = response.body() ?: emptyList()
                    if (notifications.isEmpty()) {
                        tvEmpty.visibility = View.VISIBLE
                        rvNotifications.visibility = View.GONE
                    } else {
                        tvEmpty.visibility = View.GONE
                        rvNotifications.visibility = View.VISIBLE
                        adapter.updateData(notifications)
                        markAsRead(userId)
                    }
                } else {
                    Toast.makeText(this@NotificationsActivity, "Failed to load notifications", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Notification>>, t: Throwable) {
                Toast.makeText(this@NotificationsActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun markAsRead(userId: Int) {
        RetrofitClient.instance.markNotificationsRead(mapOf("user_id" to userId)).enqueue(object : Callback<com.simats.smilewell.api.RegisterResponse> {
            override fun onResponse(call: Call<com.simats.smilewell.api.RegisterResponse>, response: Response<com.simats.smilewell.api.RegisterResponse>) {
                // Ignore result, just trying to clear indicators for next time
            }
            override fun onFailure(call: Call<com.simats.smilewell.api.RegisterResponse>, t: Throwable) {}
        })
    }
}
