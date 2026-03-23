package com.simats.smilewell

import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OralHealthAssessmentActivity : AppCompatActivity() {

    private lateinit var tvProgressPercent: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvQuestionNumber: TextView
    private lateinit var tvQuestionText: TextView
    
    private val questions = listOf(
        Question(1, "Do you have any tooth pain today?"),
        Question(2, "Is your mouth feeling dry?"),
        Question(3, "Do you have any difficulty in chewing foods?"),
        Question(4, "Do your gums bleed when you brush or floss?"),
        Question(5, "Do you have any mouth sores or ulcers?")
    )
    
    private var currentQuestionIndex = 0
    private val selectedAnswers = mutableMapOf<Int, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_oral_scan_intro)

        val btnBack: ImageView = findViewById(R.id.btnBack)
        tvProgressPercent = findViewById(R.id.tvProgressPercent)
        progressBar = findViewById(R.id.progressBar)
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber)
        tvQuestionText = findViewById(R.id.tvQuestionText)
        
        val optionYes: TextView = findViewById(R.id.optionYes)
        val optionNo: TextView = findViewById(R.id.optionNo)
        val optionSometimes: TextView = findViewById(R.id.optionSometimes)

        updateQuestion()

        btnBack.setOnClickListener {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--
                updateQuestion()
            } else {
                onBackPressed()
            }
        }

        optionYes.setOnClickListener { handleOptionClick("Yes") }
        optionNo.setOnClickListener { handleOptionClick("No") }
        optionSometimes.setOnClickListener { handleOptionClick("Sometimes") }
    }

    private fun updateQuestion() {
        val question = questions[currentQuestionIndex]
        val progressPercent = ((currentQuestionIndex + 1) * 20)
        
        tvProgressPercent.text = "$progressPercent%"
        progressBar.progress = progressPercent
        tvQuestionNumber.text = "${currentQuestionIndex + 1} of 5"
        tvQuestionText.text = question.text
    }

    private fun handleOptionClick(option: String) {
        val question = questions[currentQuestionIndex]
        selectedAnswers[question.id] = option
        
        if (currentQuestionIndex < questions.size - 1) {
            currentQuestionIndex++
            updateQuestion()
        } else {
            // Assessment Finished
            submitAssessment()
        }
    }

    private fun submitAssessment() {
        android.widget.Toast.makeText(this, "Submitting assessment...", android.widget.Toast.LENGTH_SHORT).show()
        
        val sessionManager = UserSessionManager(this)
        val userId = sessionManager.getUserId()

        val answersList = selectedAnswers.map { 
            com.simats.smilewell.api.AssessmentAnswer(it.key, it.value) 
        }

        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sdfTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val currentDate = sdfDate.format(Date())
        val currentTime = sdfTime.format(Date())

        val request = com.simats.smilewell.api.AssessmentSubmissionRequest(userId, answersList, currentDate, currentTime)
        
        // Save answers to SharedPreferences for AssessmentResultsActivity
        val sharedPrefs = getSharedPreferences("AssessmentPrefs", android.content.Context.MODE_PRIVATE)
        with(sharedPrefs.edit()) {
            putString("q1", selectedAnswers[1] ?: "No")
            putString("q2", selectedAnswers[2] ?: "No")
            putString("q3", selectedAnswers[3] ?: "No")
            putString("q4", selectedAnswers[4] ?: "No")
            putString("q5", selectedAnswers[5] ?: "No")
            apply()
        }

        val apiService = com.simats.smilewell.api.RetrofitClient.instance

        apiService.submitAssessment(request).enqueue(object : retrofit2.Callback<com.simats.smilewell.api.AssessmentSubmissionResponse> {
            override fun onResponse(
                call: retrofit2.Call<com.simats.smilewell.api.AssessmentSubmissionResponse>,
                response: retrofit2.Response<com.simats.smilewell.api.AssessmentSubmissionResponse>
            ) {
                val intent = android.content.Intent(this@OralHealthAssessmentActivity, AssessmentResultsActivity::class.java)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    intent.putExtra("oral_score", body.oral_score ?: 0)
                    intent.putExtra("mental_score", body.mental_score ?: 0)
                }
                startActivity(intent)
                finish()
            }

            override fun onFailure(call: retrofit2.Call<com.simats.smilewell.api.AssessmentSubmissionResponse>, t: Throwable) {
                android.widget.Toast.makeText(this@OralHealthAssessmentActivity, "Failed to submit assessment", android.widget.Toast.LENGTH_SHORT).show()
                val intent = android.content.Intent(this@OralHealthAssessmentActivity, AssessmentResultsActivity::class.java)
                startActivity(intent)
                finish()
            }
        })
    }
}
