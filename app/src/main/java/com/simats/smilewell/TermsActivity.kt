package com.simats.smilewell

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class TermsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terms)
        
        setupInteractions()
    }

    private fun setupInteractions() {
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}
