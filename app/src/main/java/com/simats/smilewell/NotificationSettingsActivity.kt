package com.simats.smilewell

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class NotificationSettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notification_settings)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        setupInteractions()
    }

    private fun setupInteractions() {
        // Back Navigation
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        // Save Settings
        findViewById<AppCompatButton>(R.id.btnSaveSettings)?.setOnClickListener {
            Toast.makeText(this, "Notification settings saved!", Toast.LENGTH_SHORT).show()
            finish()
        }

        // Toggles
        setupToggle(R.id.btnMedsOn, R.id.btnMedsOff, true)
        setupToggle(R.id.btnClinicOn, R.id.btnClinicOff, true)
        setupToggle(R.id.btnHealthOn, R.id.btnHealthOff, false)
        setupToggle(R.id.btnTipsOn, R.id.btnTipsOff, false)
        setupToggle(R.id.btnUpdatesOn, R.id.btnUpdatesOff, true)
    }

    private fun setupToggle(onButtonId: Int, offButtonId: Int, initialState: Boolean) {
        val btnOn = findViewById<AppCompatButton>(onButtonId) ?: return
        val btnOff = findViewById<AppCompatButton>(offButtonId) ?: return

        updateToggleUI(btnOn, btnOff, initialState)

        btnOn.setOnClickListener {
            updateToggleUI(btnOn, btnOff, true)
        }

        btnOff.setOnClickListener {
            updateToggleUI(btnOn, btnOff, false)
        }
    }

    private fun updateToggleUI(btnOn: AppCompatButton, btnOff: AppCompatButton, isOn: Boolean) {
        if (isOn) {
            // ON State Active
            btnOn.setBackgroundResource(R.drawable.bg_toggle_on)
            btnOn.setTextColor(android.graphics.Color.WHITE)
            btnOn.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_check_small, 0, 0, 0)
            
            // OFF State Inactive
            btnOff.setBackgroundResource(R.drawable.bg_toggle_off)
            btnOff.setTextColor(android.graphics.Color.parseColor("#64748B"))
        } else {
            // ON State Inactive
            btnOn.setBackgroundResource(R.drawable.bg_toggle_off)
            btnOn.setTextColor(android.graphics.Color.parseColor("#64748B"))
            btnOn.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
            
            // OFF State Active
            btnOff.setBackgroundResource(R.drawable.bg_toggle_off_dark)
            btnOff.setTextColor(android.graphics.Color.WHITE)
        }
    }
}
