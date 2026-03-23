package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton

import android.speech.tts.TextToSpeech
import java.util.Locale

class ScanResultsVoiceActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isPlaying = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan_results_voice)

        val analysis = intent.getStringExtra("ANALYSIS_RESULT")

        tts = TextToSpeech(this, this)

        val fabPlay: FloatingActionButton = findViewById(R.id.fabPlay)
        val btnSaveHistory: Button = findViewById(R.id.btnSaveHistory)

        fabPlay.setOnClickListener {
            if (isPlaying) {
                stopSpeaking()
            } else {
                startSpeaking()
            }
        }

        btnSaveHistory.setOnClickListener {
            // Logic to save results to history
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
        }
    }

    private fun startSpeaking() {
        val analysisJson = intent.getStringExtra("ANALYSIS_RESULT")
        var textToSpeak = "Your scan analysis is complete."
        
        if (!analysisJson.isNullOrEmpty()) {
            try {
                val gson = com.google.gson.Gson()
                val analysis = gson.fromJson(analysisJson, com.simats.smilewell.api.DentalAnalysis::class.java)
                
                textToSpeak = "Your scan analysis is complete. " +
                        "The analysis shows ${analysis.status} with a ${analysis.confidence_percentage} percent confidence level. " +
                        "The risk level is evaluated as ${analysis.risk_level}. " +
                        "Our recommendation is: ${analysis.recommendation}. " +
                        "We suggest to ${analysis.visit_dentist}."
            } catch (e: Exception) {
                textToSpeak = "Your scan analysis is complete. However, there was an error reading the detailed results."
            }
        }
        
        tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "ScanResultID")
        isPlaying = true
        findViewById<FloatingActionButton>(R.id.fabPlay).setImageResource(R.drawable.ic_close)
    }

    private fun stopSpeaking() {
        tts?.stop()
        isPlaying = false
        findViewById<FloatingActionButton>(R.id.fabPlay).setImageResource(R.drawable.ic_play_arrow)
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
