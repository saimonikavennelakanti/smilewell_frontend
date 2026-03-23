package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class AssessmentResultVoiceActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isPlaying = false
    private lateinit var tvPlayerStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assessment_result_voice)

        tvPlayerStatus = findViewById(R.id.tvPlayerStatus)
        tts = TextToSpeech(this, this)

        setupPlayer()

        findViewById<Button>(R.id.btnBackToDashboard).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tvPlayerStatus.text = "Ready to read results..."
        } else {
            tvPlayerStatus.text = "Initialization Failed!"
        }
    }

    private fun setupPlayer() {
        val btnLanguage = findViewById<LinearLayout>(R.id.btnLanguage)
        val tvLanguage = btnLanguage.findViewById<TextView>(android.R.id.text1) ?: btnLanguage.getChildAt(1) as TextView
        val btnClose = findViewById<ImageView>(R.id.btnClosePlayer)
        val btnPlay = findViewById<View>(R.id.btnPlay)
        val btnReset = findViewById<View>(R.id.btnResetPlayer)
        val btnStop = findViewById<View>(R.id.btnStopPlayer)
        val ivPlayIcon = btnPlay.findViewById<ImageView>(R.id.ivSpeaker) // Assuming there is an icon, but we checked the XML and it's just an ImageView inside it. Let's find it by doing getChildAt. Actually wait, let's just toggle isPlaying state.

        btnLanguage.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add("English")
            
            popup.setOnMenuItemClickListener { item ->
                tvLanguage.text = item.title
                Toast.makeText(this, "Language changed to ${item.title}", Toast.LENGTH_SHORT).show()
                true
            }
            popup.show()
        }

        btnClose.setOnClickListener {
            finish()
        }

        btnPlay.setOnClickListener {
            if (isPlaying) {
                stopSpeaking()
            } else {
                startSpeaking()
            }
        }

        btnReset.setOnClickListener {
            stopSpeaking()
            startSpeaking()
        }

        btnStop.setOnClickListener {
            stopSpeaking()
        }
    }

    private fun startSpeaking() {
        val spokenText = intent.getStringExtra("SPOKEN_TEXT") ?: "No results found."
        
        tts?.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "AssessmentResultID")
        isPlaying = true
        tvPlayerStatus.text = "Reading results..."
        // Change play button icon conceptually here, assuming R.id.btnPlay layout has an ImageView
        Toast.makeText(this, "Playing assessment results...", Toast.LENGTH_SHORT).show()
    }

    private fun stopSpeaking() {
        tts?.stop()
        isPlaying = false
        tvPlayerStatus.text = "Playback stopped."
        Toast.makeText(this, "Playback stopped", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
