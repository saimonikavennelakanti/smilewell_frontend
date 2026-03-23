package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OralScanReadyActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_oral_scan_ready)

        val btnBackToolbar: ImageView = findViewById(R.id.btnBackToolbar)
        val btnTakePhoto: FrameLayout = findViewById(R.id.btnTakePhoto)
        val btnGallery: FrameLayout = findViewById(R.id.btnGallery)
        val tvViewAgain: TextView = findViewById(R.id.tvViewAgain)

        btnBackToolbar.setOnClickListener {
            onBackPressed()
        }

        btnTakePhoto.setOnClickListener {
            // Navigate to the live scan screen
            startActivity(Intent(this, OralScanActivity::class.java))
        }

        btnGallery.setOnClickListener {
            // Open gallery/upload activity
            startActivity(Intent(this, UploadPhotoActivity::class.java))
        }

        tvViewAgain.setOnClickListener {
            // Navigate back to the first instruction step
            val intent = Intent(this, OralScanIntroActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }
}
