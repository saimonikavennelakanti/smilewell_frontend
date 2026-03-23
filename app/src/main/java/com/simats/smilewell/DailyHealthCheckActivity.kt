package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Introduction screen for the Daily Health Check assessment.
 * This screen provides context before the user starts the 10-question assessment flow.
 */
class DailyHealthCheckActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Enable Edge-to-Edge display for a modern, immersive UI
        enableEdgeToEdge()
        
        // 2. Set the content view
        setContentView(R.layout.activity_daily_health_check)

        // 3. Adjust padding to handle system bars (status bar, navigation bar) correctly
        val mainView = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 4. Set up interactive elements
        setupClickListeners()

        // 5. Automated transition after a 2-second delay
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (!isFinishing) {
                startActivity(Intent(this, Question1Activity::class.java))
            }
        }, 2000)
    }

    private fun setupClickListeners() {
        // Back Button: Closes the activity and returns to the previous screen (MainActivity)
        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        // Feature Cards Click Listener: Navigates to the first question of the assessment
        val navigateToQuestions = View.OnClickListener {
            startActivity(Intent(this, Question1Activity::class.java))
        }

        // All three cards (Quick & Easy, Oral Health, Mental Wellness) lead to the same flow start
        findViewById<View>(R.id.cardQuickEasy)?.setOnClickListener(navigateToQuestions)
        findViewById<View>(R.id.cardOralHealth)?.setOnClickListener(navigateToQuestions)
        findViewById<View>(R.id.cardMentalWellness)?.setOnClickListener(navigateToQuestions)
    }
}
