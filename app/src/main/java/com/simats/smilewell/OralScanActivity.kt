package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class OralScanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_oral_scan)

        setupListeners()
    }

    private fun setupListeners() {
        // Back Button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Take Photo Button
        findViewById<MaterialButton>(R.id.btnTakePhoto).setOnClickListener {
            val intent = Intent(this, CameraPermissionActivity::class.java)
            startActivity(intent)
        }

        // Upload from Gallery
        findViewById<LinearLayout>(R.id.btnUpload).setOnClickListener {
            // Placeholder for gallery logic
            val intent = Intent(this, UploadPhotoActivity::class.java)
            startActivity(intent)
        }

        // View Instructions Link
        findViewById<TextView>(R.id.tvViewInstruct).setOnClickListener {
            Toast.makeText(this, "Opening step-by-step instructions...", Toast.LENGTH_SHORT).show()
        }
    }
}
