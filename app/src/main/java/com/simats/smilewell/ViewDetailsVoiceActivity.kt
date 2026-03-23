package com.simats.smilewell

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ViewDetailsVoiceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_details_voice)

        setupToolbar()
        setupPlayer()
        setupReportActions()
    }

    private fun setupToolbar() {
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<ImageView>(R.id.btnShare).setOnClickListener {
            Toast.makeText(this, "Sharing report details...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupPlayer() {
        val btnLanguage = findViewById<LinearLayout>(R.id.btnLanguage)
        val tvLanguage = btnLanguage.findViewById<TextView>(android.R.id.text1) ?: btnLanguage.getChildAt(1) as TextView
        val btnClose = findViewById<ImageView>(R.id.btnClosePlayer)
        val btnPlay = findViewById<View>(R.id.btnPlay)
        val btnReset = findViewById<View>(R.id.btnResetPlayer)
        val btnStop = findViewById<View>(R.id.btnStopPlayer)

        btnLanguage.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add("English")
            popup.menu.add("Spanish")
            popup.menu.add("French")
            popup.menu.add("German")
            popup.menu.add("Hindi")
            
            popup.setOnMenuItemClickListener { item ->
                tvLanguage.text = item.title
                Toast.makeText(this, "Language changed to ${item.title}", Toast.LENGTH_SHORT).show()
                true
            }
            popup.show()
        }

        btnClose.setOnClickListener {
            // In this specific screen, close might mean hide the card or exit. 
            // Based on the design, it's a dedicated screen, so finish() is appropriate.
            finish()
        }

        btnPlay.setOnClickListener {
            Toast.makeText(this, "Playing report audio...", Toast.LENGTH_SHORT).show()
        }

        btnReset.setOnClickListener {
            Toast.makeText(this, "Resetting report playback...", Toast.LENGTH_SHORT).show()
        }

        btnStop.setOnClickListener {
            Toast.makeText(this, "Report playback stopped", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupReportActions() {
        findViewById<LinearLayout>(R.id.btnDownloadReport).setOnClickListener {
            Toast.makeText(this, "Downloading PDF report...", Toast.LENGTH_SHORT).show()
        }
    }
}
