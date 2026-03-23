package com.simats.smilewell

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.simats.smilewell.api.RetrofitClient
import com.simats.smilewell.api.VoiceAssistantRequest
import com.simats.smilewell.api.VoiceAssistantResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class VoiceAssisstance1Activity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var tvAssistantResponse: TextView
    private lateinit var tvTapToSpeak: TextView
    private val RECORD_AUDIO_REQUEST_CODE = 101
    private lateinit var sessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.acitivity_voice_assisstance1)

        tvAssistantResponse = findViewById(R.id.tvAssistantResponse)
        tvTapToSpeak = findViewById(R.id.tvTapToSpeak)
        sessionManager = UserSessionManager(this)
        
        tts = TextToSpeech(this, this)
        initializeSpeechRecognizer()

        setupListeners()
    }

    private fun initializeSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    tvTapToSpeak.text = "Listening..."
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    tvTapToSpeak.text = "Tap to speak"
                }
                override fun onError(error: Int) {
                    tvTapToSpeak.text = "Tap to speak"
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                        SpeechRecognizer.ERROR_CLIENT -> "Client side error"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                        SpeechRecognizer.ERROR_NETWORK -> "Network error"
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                        SpeechRecognizer.ERROR_NO_MATCH -> "No match found"
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognition service busy"
                        SpeechRecognizer.ERROR_SERVER -> "Server error"
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
                        else -> "Speech recognition error"
                    }
                    Toast.makeText(this@VoiceAssisstance1Activity, message, Toast.LENGTH_SHORT).show()
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        processVoiceCommand(matches[0])
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
    }

    private fun processVoiceCommand(command: String) {
        tvAssistantResponse.text = "Thinking..."
        tvAssistantResponse.visibility = View.VISIBLE
        
        val request = VoiceAssistantRequest(query = command, user_id = sessionManager.getUserId())
        
        RetrofitClient.instance.voiceAssistant(request).enqueue(object : Callback<VoiceAssistantResponse> {
            override fun onResponse(call: Call<VoiceAssistantResponse>, response: Response<VoiceAssistantResponse>) {
                if (response.isSuccessful) {
                    val answer = response.body()?.response ?: "I'm sorry, I couldn't process that."
                    tvAssistantResponse.text = answer
                    tts?.speak(answer, TextToSpeech.QUEUE_FLUSH, null, null)
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = try {
                        val jsonObject = org.json.JSONObject(errorBody)
                        jsonObject.optString("error", "Could not connect to assistant.")
                    } catch (e: Exception) {
                        "Error: Could not connect to assistant."
                    }
                    tvAssistantResponse.text = errorMessage
                }
            }

            override fun onFailure(call: Call<VoiceAssistantResponse>, t: Throwable) {
                tvAssistantResponse.text = "Network Error: ${t.message}"
            }
        })
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
        }
    }

    private fun setupListeners() {
        // Back Button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Mic Interaction
        findViewById<View>(R.id.flMicContainer).setOnClickListener {
            checkPermissionAndStartListening()
        }

        // Suggested Questions
        val questionsContainer = findViewById<LinearLayout>(R.id.llQuestions)
        for (i in 0 until questionsContainer.childCount) {
            val questionCard = questionsContainer.getChildAt(i)
            questionCard.setOnClickListener {
                val fullText = (questionCard as? LinearLayout)?.let {
                    (it.getChildAt(1) as? TextView)?.text?.toString()
                } ?: ""
                
                // Remove quotes for cleaner mapping and speaking
                val question = fullText.replace("\"", "")
                processVoiceCommand(question)
                Toast.makeText(this, "Assistant is answering...", Toast.LENGTH_SHORT).show()
            }
        }

        // Dashboard Button
        findViewById<LinearLayout>(R.id.btnBackToDashboard).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun checkPermissionAndStartListening() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), RECORD_AUDIO_REQUEST_CODE)
        } else {
            startVoiceRecognition()
        }
    }

    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "How can I help you?")
        speechRecognizer?.startListening(intent)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == RECORD_AUDIO_REQUEST_CODE && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startVoiceRecognition()
        } else {
            Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        if (tts != null) {
            tts?.stop()
            tts?.shutdown()
        }
        speechRecognizer?.destroy()
        super.onDestroy()
    }
}
