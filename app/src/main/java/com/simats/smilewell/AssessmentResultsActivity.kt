package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AssessmentResultsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assessment_results)

        val oralScore = intent.getIntExtra("oral_score", 0)
        val mentalScore = intent.getIntExtra("mental_score", 0)

        val tvOralScore = findViewById<android.widget.TextView>(R.id.tvOralScore)
        val tvMentalScore = findViewById<android.widget.TextView>(R.id.tvMentalScore)

        if (tvOralScore != null) tvOralScore.text = "$oralScore%"
        if (tvMentalScore != null) tvMentalScore.text = "$mentalScore%"

        val llRecommendations = findViewById<LinearLayout>(R.id.llRecommendations)
        val sharedPrefs = getSharedPreferences("AssessmentPrefs", android.content.Context.MODE_PRIVATE)
        val q1 = sharedPrefs.getString("q1", "No") ?: "No"
        val q2 = sharedPrefs.getString("q2", "No") ?: "No"
        val q3 = sharedPrefs.getString("q3", "No") ?: "No"
        val q4 = sharedPrefs.getString("q4", "No") ?: "No"
        val q5 = sharedPrefs.getString("q5", "No") ?: "No"

        var spokenText = "Your Oral Health score is $oralScore percent, and your Mental Wellness score is $mentalScore percent. Here are your recommendations. "
        var hasOralIssues = false

        if (q1 == "Yes" || q1 == "Sometimes") {
            addRecommendation(llRecommendations, "Tooth Pain", "Schedule a dentist appointment to check your tooth pain.", true)
            spokenText += "You reported tooth pain. Schedule a dentist appointment to check it. "
            hasOralIssues = true
        }
        if (q2 == "Yes" || q2 == "Sometimes") {
            addRecommendation(llRecommendations, "Keep Hydrated", "Drinking water helps with dry mouth and overall mood.", false)
            spokenText += "You reported dry mouth. Drinking water helps with dry mouth and overall mood. "
            hasOralIssues = true
        }
        if (q3 == "Yes" || q3 == "Sometimes") {
            addRecommendation(llRecommendations, "Chewing Difficulty", "Eat softer foods and consult a dentist about your chewing difficulties.", true)
            spokenText += "You had trouble chewing. Eat softer foods and consult a dentist about your chewing difficulties. "
            hasOralIssues = true
        }
        if (q4 == "Yes" || q4 == "Sometimes") {
            addRecommendation(llRecommendations, "Bleeding Gums", "Be gentle when brushing and consider using a soft-bristled toothbrush to help with bleeding gums.", true)
            spokenText += "You have bleeding gums. Be gentle when brushing and consider using a soft-bristled toothbrush. "
            hasOralIssues = true
        }
        if (q5 == "Yes" || q5 == "Sometimes") {
            addRecommendation(llRecommendations, "Mouth Sores", "Avoid spicy or acidic foods to let your mouth sores heal, and swish with warm salt water.", false)
            spokenText += "You have mouth sores. Avoid spicy or acidic foods to let them heal, and swish with warm salt water. "
            hasOralIssues = true
        }

        if (!hasOralIssues) {
            addRecommendation(llRecommendations, "Great Job!", "Keep up the great work with your oral hygiene!", false)
            spokenText += "Keep up the great work with your oral hygiene! "
        }

        // Add Mental Tip always
        val mentalTip = "Be confident about your beautiful smile! Don't be shy during social gatherings."
        addRecommendation(llRecommendations, "Be Confident", mentalTip, false)
        spokenText += mentalTip

        // Listen to Recommendations button logic
        findViewById<View>(R.id.btnListen).setOnClickListener {
            val intent = Intent(this, AssessmentResultVoiceActivity::class.java)
            intent.putExtra("SPOKEN_TEXT", spokenText)
            startActivity(intent)
        }

        // Back to Dashboard button logic
        findViewById<Button>(R.id.btnBackToDashboard).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun addRecommendation(container: LinearLayout, title: String, desc: String, isWarning: Boolean) {
        val view = LayoutInflater.from(this).inflate(R.layout.item_recommendation_card, container, false)
        val tvTitle = view.findViewById<TextView>(R.id.tvTipTitle)
        val tvDesc = view.findViewById<TextView>(R.id.tvTipDesc)
        val ivIcon = view.findViewById<ImageView>(R.id.ivIcon)

        tvTitle.text = title
        tvDesc.text = desc

        if (isWarning) {
            ivIcon.setImageResource(R.drawable.ic_warning_triangle_orange)
        } else {
            ivIcon.setImageResource(R.drawable.ic_check_circle_green)
        }

        container.addView(view)
    }
}
