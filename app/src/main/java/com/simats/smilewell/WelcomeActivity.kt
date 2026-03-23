package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_welcome)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.iconBackground)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnGetStarted = findViewById<Button>(R.id.getStartedButton)
        btnGetStarted.setOnClickListener {
            // Navigate to TermsActivity
            val intent = Intent(this, TermsAndConditionsActivity::class.java)
            startActivity(intent)
            // finish() // Keep WelcomeActivity in stack or finish depending on requirements. 
            // Usually Welcome -> Terms flow allows going back. 
            // If we finish here, back button on Terms would close app. 
            // Let's NOT finish WelcomeActivity so user can go back.
        }
    }
}
