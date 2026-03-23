package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Question4Activity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_question4)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressed()
        }

        val sharedPrefs = getSharedPreferences("AssessmentPrefs", android.content.Context.MODE_PRIVATE)

        findViewById<TextView>(R.id.optionYes).setOnClickListener {
            sharedPrefs.edit().putString("q4", "Yes").apply()
            startActivity(Intent(this, Question5Activity::class.java))
        }
        findViewById<TextView>(R.id.optionNo).setOnClickListener {
            sharedPrefs.edit().putString("q4", "No").apply()
            startActivity(Intent(this, Question5Activity::class.java))
        }
        findViewById<TextView>(R.id.optionSometimes).setOnClickListener {
            sharedPrefs.edit().putString("q4", "Sometimes").apply()
            startActivity(Intent(this, Question5Activity::class.java))
        }
    }
}
