package com.simats.smilewell

import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OralScanStep3Activity : AppCompatActivity() {

    // Instruction state constants
    private val totalSteps = 4
    private val currentStep = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_oral_scan_step3)

        val btnBackToolbar: ImageView = findViewById(R.id.btnBackToolbar)
        val btnBackNav: ImageView = findViewById(R.id.btnBackNav)
        val btnNextStep: FrameLayout = findViewById(R.id.btnNextStep)
        val tvSkip: TextView = findViewById(R.id.tvSkip)
        val tvStepNumber: TextView = findViewById(R.id.tvStepNumber)

        // Set current instruction number
        tvStepNumber.text = currentStep.toString()

        btnBackToolbar.setOnClickListener {
            onBackPressed()
        }

        btnBackNav.setOnClickListener {
            onBackPressed()
        }

        btnNextStep.setOnClickListener {
            startActivity(android.content.Intent(this, OralScanStep4Activity::class.java))
        }

        tvSkip.setOnClickListener {
            startActivity(android.content.Intent(this, OralScanReadyActivity::class.java))
        }
    }
}
