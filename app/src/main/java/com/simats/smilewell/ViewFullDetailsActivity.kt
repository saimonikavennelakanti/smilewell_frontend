package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ViewFullDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_full_details)

        val oralScore = intent.getIntExtra("oral_score", 85)
        val mentalScore = intent.getIntExtra("mental_score", 72)

        updateUI(oralScore, mentalScore)
        setupListeners()
    }

    private fun updateUI(oral: Int, mental: Int) {
        findViewById<TextView>(R.id.tvDate).text = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date())

        // Update Oral Health Card
        val cardOral = findViewById<View>(R.id.cardOralHealth)
        val oralContainer = (cardOral as? androidx.cardview.widget.CardView)?.getChildAt(0) as? LinearLayout
        val oralCircle = oralContainer?.getChildAt(0) as? FrameLayout
        val tvOralScore = oralCircle?.getChildAt(0) as? TextView
        tvOralScore?.text = oral.toString()

        // Update Mental State Card
        val cardMental = findViewById<View>(R.id.cardMentalState)
        val mentalContainer = (cardMental as? androidx.cardview.widget.CardView)?.getChildAt(0) as? LinearLayout
        val mentalCircle = mentalContainer?.getChildAt(0) as? FrameLayout
        val tvMentalScore = mentalCircle?.getChildAt(0) as? TextView
        tvMentalScore?.text = mental.toString()
    }

    private fun setupListeners() {
        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Share button
        findViewById<ImageView>(R.id.btnShare).setOnClickListener {
            Toast.makeText(this, "Sharing report...", Toast.LENGTH_SHORT).show()
        }

        // Listen to Report button
        findViewById<LinearLayout>(R.id.btnListenReport).setOnClickListener {
            val intent = Intent(this, ViewDetailsVoiceActivity::class.java)
            startActivity(intent)
        }

        // Download Report button
        findViewById<LinearLayout>(R.id.btnDownloadReport).setOnClickListener {
            Toast.makeText(this, "Downloading PDF report...", Toast.LENGTH_SHORT).show()
        }
    }
}
