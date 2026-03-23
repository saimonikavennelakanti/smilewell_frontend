package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ScanResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan_result)

        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnPlay = findViewById<View>(R.id.btnPlay)
        val tvResultTitle = findViewById<TextView>(R.id.tvResultTitle)
        val tvResultStatus = findViewById<TextView>(R.id.tvResultStatus)
        val tvAnalysisText = findViewById<TextView>(R.id.tvAnalysisText)

        val analysis = intent.getStringExtra("ANALYSIS_RESULT") ?: ""

        // Parse analysis for Title and Status if possible
        updateUI(analysis, tvResultTitle, tvResultStatus, tvAnalysisText)

        btnSave.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        btnPlay.setOnClickListener {
            val intent = Intent(this, ScanResultsVoiceActivity::class.java)
            intent.putExtra("ANALYSIS_RESULT", analysis)
            startActivity(intent)
        }
    }

    private fun updateUI(analysisJson: String, tvTitle: TextView, tvStatus: TextView, tvDetail: TextView) {
        if (analysisJson.isEmpty()) return

        try {
            val gson = com.google.gson.Gson()
            val analysis = gson.fromJson(analysisJson, com.simats.smilewell.api.DentalAnalysis::class.java)

            // Update Title (using risk level or status)
            val title = when (analysis.risk_level.lowercase()) {
                "high" -> "High Risk Warning"
                "moderate" -> "Moderate Risk Detected"
                else -> "Healthy Gums"
            }
            tvTitle.text = title
            
            // Set Color based on risk
            if (analysis.risk_level.equals("high", ignoreCase = true) || analysis.risk_level.equals("moderate", ignoreCase = true)) {
                tvTitle.setTextColor(android.graphics.Color.parseColor("#FF5252")) // Red/warning
            } else {
                tvTitle.setTextColor(android.graphics.Color.parseColor("#0F172A")) // Dark
            }

            // Update Status
            tvStatus.text = "Status: ${analysis.status} (${analysis.confidence_percentage}%)"

            // Construct Detailed Analysis Text
            val detailedText = StringBuilder()
            detailedText.append("Problems Detected: ${analysis.problem_detected}\n\n")
            detailedText.append("Severity: ${analysis.severity}\n")
            detailedText.append("Risk Level: ${analysis.risk_level}\n\n")
            detailedText.append("Recommendation:\n${analysis.recommendation}\n\n")
            detailedText.append("Visit Dentist: ${analysis.visit_dentist}\n\n")
            detailedText.append(analysis.note)

            tvDetail.text = detailedText.toString()

        } catch (e: Exception) {
            tvDetail.text = "Error parsing analysis results. Please try again."
        }
    }
}
