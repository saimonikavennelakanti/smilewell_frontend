package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.widget.CheckBox
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.simats.smilewell.R
import com.google.android.material.button.MaterialButton

class TermsAndConditionsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_termsandcond)

        val btnNext: MaterialButton = findViewById(R.id.btnNext)
        val btnPrevious: TextView = findViewById(R.id.btnPrevious)
        val cbAgree: CheckBox = findViewById(R.id.cbAgree)

        // Initial state
        btnNext.isEnabled = false
        btnNext.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#82C2BA"))

        // Checkbox listener
        cbAgree.setOnCheckedChangeListener { _, isChecked ->
            btnNext.isEnabled = isChecked
            if (isChecked) {
                btnNext.backgroundTintList = android.content.res.ColorStateList.valueOf(getColor(R.color.smilewell_teal))
            } else {
                btnNext.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#82C2BA"))
            }
        }

        // Navigation logic
        btnNext.setOnClickListener {
            if (cbAgree.isChecked) {
                startActivity(Intent(this, FeaturesActivity::class.java))
            }
        }

        btnPrevious.setOnClickListener {
            finish()
        }
    }
}
