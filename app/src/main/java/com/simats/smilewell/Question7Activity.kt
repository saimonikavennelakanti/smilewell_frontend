package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Question7Activity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_question7)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressed()
        }

        val sharedPrefs = getSharedPreferences("AssessmentPrefs", android.content.Context.MODE_PRIVATE)

        // Set click listeners for all options
        findViewById<TextView>(R.id.optionYes).setOnClickListener {
            sharedPrefs.edit().putString("q7", "Yes").apply()
            startActivity(Intent(this, Question8Activity::class.java))
        }
        findViewById<TextView>(R.id.optionNo).setOnClickListener {
            sharedPrefs.edit().putString("q7", "No").apply()
            startActivity(Intent(this, Question8Activity::class.java))
        }
        findViewById<TextView>(R.id.optionSometimes).setOnClickListener {
            sharedPrefs.edit().putString("q7", "Sometimes").apply()
            startActivity(Intent(this, Question8Activity::class.java))
        }
    }
}
