package com.simats.smilewell

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class SelectLanguageActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_language)

        setupInteractions()
    }

    private fun setupInteractions() {
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<AppCompatButton>(R.id.btnCancel).setOnClickListener {
            finish()
        }

        findViewById<AppCompatButton>(R.id.btnSaveLanguage).setOnClickListener {
            // In a real app, save selection logic here
            finish()
        }
        
        // Setup individual language clicks if needed for selection logic
        setupLanguageClickListeners()
    }

    private fun setupLanguageClickListeners() {
        // Placeholder for future multi-selection logic
    }
}
