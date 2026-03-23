package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.smilewell.api.AssessmentHistoryItem
import com.simats.smilewell.api.LatestAssessmentResponse
import com.simats.smilewell.api.RetrofitClient
import com.simats.smilewell.api.ScanHistoryItem
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HealthHistoryActivity : AppCompatActivity() {

    private lateinit var sessionManager: UserSessionManager
    private lateinit var rvAssessmentHistory: RecyclerView
    private lateinit var rvOralScanHistory: RecyclerView
    private lateinit var sectionAssessment: View
    private lateinit var sectionOralScan: View
    private lateinit var tabAssessment: TextView
    private lateinit var tabOralScan: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_health_history)

        sessionManager = UserSessionManager(this)
        
        rvAssessmentHistory = findViewById(R.id.rvAssessmentHistory)
        rvOralScanHistory = findViewById(R.id.rvOralScanHistory)
        sectionAssessment = findViewById(R.id.sectionAssessment)
        sectionOralScan = findViewById(R.id.sectionOralScan)
        tabAssessment = findViewById(R.id.tabAssessment)
        tabOralScan = findViewById(R.id.tabOralScan)

        rvAssessmentHistory.layoutManager = LinearLayoutManager(this)
        rvOralScanHistory.layoutManager = LinearLayoutManager(this)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressed()
        }

        // Initialize both columns
        fetchAssessmentHistory()
        fetchScanHistory()
    }

    override fun onResume() {
        super.onResume()
        fetchLatestAssessment()
    }

    private fun fetchLatestAssessment() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        RetrofitClient.instance.getLatestAssessment(userId).enqueue(object : Callback<LatestAssessmentResponse> {
            override fun onResponse(call: Call<LatestAssessmentResponse>, response: Response<LatestAssessmentResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    updateWellnessCard(body.oral_score, body.mental_score)
                }
            }
            override fun onFailure(call: Call<LatestAssessmentResponse>, t: Throwable) {
                Log.e("HealthHistory", "Failed to fetch latest assessment", t)
            }
        })
    }

    private fun updateWellnessCard(oral: Int, mental: Int) {
        val overallScore = (oral + mental) / 2
        findViewById<TextView>(R.id.tvOverallScoreCard)?.text = overallScore.toString()
        findViewById<TextView>(R.id.tvOralScoreCard)?.text = "$oral%"
        findViewById<TextView>(R.id.tvMentalScoreCard)?.text = "$mental%"
        
        val tvCardDesc = findViewById<TextView>(R.id.tvCardDesc)
        if (overallScore >= 80) {
            tvCardDesc?.text = "Excellent! You're maintaining a great health score."
        } else if (overallScore >= 60) {
            tvCardDesc?.text = "Good job! You're performing well in your wellness journey."
        } else {
            tvCardDesc?.text = "Keep tracking your daily habits to see your progress trends."
        }
    }

    private fun fetchAssessmentHistory() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        RetrofitClient.instance.getAssessmentHistory(userId).enqueue(object : Callback<List<AssessmentHistoryItem>> {
            override fun onResponse(call: Call<List<AssessmentHistoryItem>>, response: Response<List<AssessmentHistoryItem>>) {
                if (response.isSuccessful && response.body() != null) {
                    val historyList = response.body()!!
                    rvAssessmentHistory.adapter = AssessmentHistoryAdapter(historyList)
                }
            }

            override fun onFailure(call: Call<List<AssessmentHistoryItem>>, t: Throwable) {
                Log.e("HealthHistory", "Failed to fetch assessment history", t)
            }
        })
    }

    private fun fetchScanHistory() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        RetrofitClient.instance.getScanHistory(userId).enqueue(object : Callback<List<ScanHistoryItem>> {
            override fun onResponse(call: Call<List<ScanHistoryItem>>, response: Response<List<ScanHistoryItem>>) {
                if (response.isSuccessful && response.body() != null) {
                    val historyList = response.body()!!
                    rvOralScanHistory.adapter = ScanHistoryAdapter(historyList)
                }
            }

            override fun onFailure(call: Call<List<ScanHistoryItem>>, t: Throwable) {
                Log.e("HealthHistory", "Failed to fetch scan history", t)
            }
        })
    }
}
