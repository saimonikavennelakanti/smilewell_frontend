package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OralScanIntroActivity : AppCompatActivity() {

    // Instruction state constants
    private val totalSteps = 4
    private val currentStep = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_oral_scan_intro)

        val btnBack: ImageView = findViewById(R.id.btnBack)
        val btnNextStep: FrameLayout = findViewById(R.id.btnNextStep)
        val tvSkip: TextView = findViewById(R.id.tvSkip)
        val tvStepNumber: TextView = findViewById(R.id.tvStepNumber)

        // Set current instruction number
        tvStepNumber.text = currentStep.toString()

        btnBack.setOnClickListener {
            onBackPressed()
        }

        btnNextStep.setOnClickListener {
            startActivity(Intent(this, OralScanStep2Activity::class.java))
        }

        tvSkip.setOnClickListener {
            startActivity(Intent(this, OralScanReadyActivity::class.java))
        }
    }
}
