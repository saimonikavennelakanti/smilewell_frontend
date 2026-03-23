package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ResultProgressActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resultprogress)

        submitAssessment()
    }

    private fun submitAssessment() {
        val sharedPrefs = getSharedPreferences("AssessmentPrefs", android.content.Context.MODE_PRIVATE)
        val sessionManager = UserSessionManager(this)
        val userId = sessionManager.getUserId()

        val answers = mutableListOf<com.simats.smilewell.api.AssessmentAnswer>()
        for (i in 1..10) {
            val choice = sharedPrefs.getString("q$i", "Sometimes") ?: "Sometimes"
            answers.add(com.simats.smilewell.api.AssessmentAnswer(i, choice))
        }

        val sdfDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val sdfTime = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        val currentDate = java.util.Date()
        val formattedDate = sdfDate.format(currentDate)
        val formattedTime = sdfTime.format(currentDate)

        val request = com.simats.smilewell.api.AssessmentSubmissionRequest(userId, answers, formattedDate, formattedTime)
        val apiService = com.simats.smilewell.api.RetrofitClient.instance

        apiService.submitAssessment(request).enqueue(object : retrofit2.Callback<com.simats.smilewell.api.AssessmentSubmissionResponse> {
            override fun onResponse(
                call: retrofit2.Call<com.simats.smilewell.api.AssessmentSubmissionResponse>,
                response: retrofit2.Response<com.simats.smilewell.api.AssessmentSubmissionResponse>
            ) {
                val intent = Intent(this@ResultProgressActivity, AssessmentResultsActivity::class.java)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    intent.putExtra("oral_score", body.oral_score ?: 0)
                    intent.putExtra("mental_score", body.mental_score ?: 0)
                }
                startActivity(intent)
                finish()
            }

            override fun onFailure(
                call: retrofit2.Call<com.simats.smilewell.api.AssessmentSubmissionResponse>,
                t: Throwable
            ) {
                // Show a descriptive error instead of silently showing 0% results
                Toast.makeText(
                    this@ResultProgressActivity,
                    "Network Error: Cannot reach server. Make sure your phone and PC are on the same Wi-Fi network and try again.",
                    Toast.LENGTH_LONG
                ).show()
                // Go back so the user can retry
                finish()
            }
        })
    }
}
