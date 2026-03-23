package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Question5Activity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_question5)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressed()
        }

        val sharedPrefs = getSharedPreferences("AssessmentPrefs", android.content.Context.MODE_PRIVATE)

        findViewById<TextView>(R.id.optionYes).setOnClickListener {
            sharedPrefs.edit().putString("q5", "Yes").apply()
            startActivity(Intent(this, Question6Activity::class.java))
        }
        findViewById<TextView>(R.id.optionNo).setOnClickListener {
            sharedPrefs.edit().putString("q5", "No").apply()
            startActivity(Intent(this, Question6Activity::class.java))
        }
        findViewById<TextView>(R.id.optionSometimes).setOnClickListener {
            sharedPrefs.edit().putString("q5", "Sometimes").apply()
            startActivity(Intent(this, Question6Activity::class.java))
        }
    }
}
