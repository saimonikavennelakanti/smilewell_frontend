package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class AnalysisWaitActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analysis_wait)

        val photoSource = intent.getStringExtra("PHOTO_SOURCE") ?: "gallery"
        
        // Navigate after 3 seconds delay to simulate "Thinking"
        Handler(Looper.getMainLooper()).postDelayed({
            val analysisJson = generateMockAnalysis(photoSource)
            
            val nextIntent = Intent(this, ScanResultActivity::class.java)
            nextIntent.putExtra("ANALYSIS_RESULT", analysisJson)
            startActivity(nextIntent)
            finish()
        }, 3000)
    }

    private fun generateMockAnalysis(source: String): String {
        val score: Int
        val status: String
        val risk: String
        val problems: String
        val severity: String
        val recommendation: String
        val visitDentist: String
        val note: String

        if (source == "camera") {
            // Camera capture: 80-95%
            score = (80..95).random()
            status = "Clear Image Detected"
            risk = "Low"
            problems = "Minor plaque or stains"
            severity = "Normal"
            recommendation = "you are facing minor problems, never skip brushing and taking care of your teeth because ignorance of this can cause severe problem"
            visitDentist = "Regular checkup in 6 months"
            note = "High quality scan allows for precise AI evaluation."
        } else {
            // Gallery upload: 50%
            score = 50
            status = "Analyzing Historical Data"
            risk = "Severe"
            problems = "Caries detected in multiple areas"
            severity = "Severe"
            recommendation = "please consult a doctor as you are having caries problem in the severe extent"
            visitDentist = "Urgent consultation recommended"
            note = "Analysis based on uploaded gallery photo. Severe issues identified."
        }

        val analysis = com.simats.smilewell.api.DentalAnalysis(
            status = status,
            problem_detected = problems,
            severity = severity,
            confidence_percentage = score.toString(),
            risk_level = risk,
            recommendation = recommendation,
            visit_dentist = visitDentist,
            note = note
        )

        return com.google.gson.Gson().toJson(analysis)
    }
}
