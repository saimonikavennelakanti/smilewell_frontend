package com.simats.smilewell

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Question1Activity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_question1)

        val btnBack: ImageView = findViewById(R.id.btnBack)
        val optionYes: TextView = findViewById(R.id.optionYes)
        val optionNo: TextView = findViewById(R.id.optionNo)
        val optionSometimes: TextView = findViewById(R.id.optionSometimes)

        btnBack.setOnClickListener {
            onBackPressed()
        }

        // Shared preferences for storing answers
        val sharedPrefs = getSharedPreferences("AssessmentPrefs", Context.MODE_PRIVATE)

        // Set click listeners for all options
        optionYes.setOnClickListener {
            sharedPrefs.edit().putString("q1", "Yes").apply()
            startActivity(Intent(this, Question2Activity::class.java))
        }
        optionNo.setOnClickListener {
            sharedPrefs.edit().putString("q1", "No").apply()
            startActivity(Intent(this, Question2Activity::class.java))
        }
        optionSometimes.setOnClickListener {
            sharedPrefs.edit().putString("q1", "Sometimes").apply()
            startActivity(Intent(this, Question2Activity::class.java))
        }
    }
}
