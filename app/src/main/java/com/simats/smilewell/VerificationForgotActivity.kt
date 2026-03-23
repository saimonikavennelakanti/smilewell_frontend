package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.simats.smilewell.api.RegisterResponse
import com.simats.smilewell.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VerificationForgotActivity : AppCompatActivity() {
    private var email: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_verificationforgot)
        
        email = intent.getStringExtra("email")?.trim()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val backButton = findViewById<ImageView>(R.id.backButton)
        val verifyButton = findViewById<Button>(R.id.verifyButton)
        val resendText = findViewById<TextView>(R.id.resendText)
        
        val otp1 = findViewById<EditText>(R.id.otp1)
        val otp2 = findViewById<EditText>(R.id.otp2)
        val otp3 = findViewById<EditText>(R.id.otp3)
        val otp4 = findViewById<EditText>(R.id.otp4)
        val otp5 = findViewById<EditText>(R.id.otp5)
        val otp6 = findViewById<EditText>(R.id.otp6)

        setupOtpInput(otp1, otp2)
        setupOtpInput(otp2, otp3)
        setupOtpInput(otp3, otp4)
        setupOtpInput(otp4, otp5)
        setupOtpInput(otp5, otp6)
        setupOtpInput(otp6, null)

        backButton.setOnClickListener {
            finish()
        }

        verifyButton.setOnClickListener {
             val code = (otp1.text.toString().trim() +
                         otp2.text.toString().trim() +
                         otp3.text.toString().trim() +
                         otp4.text.toString().trim() +
                         otp5.text.toString().trim() +
                         otp6.text.toString().trim())
             
             if (code.length == 6) {
                 verifyOtp(code)
             } else {
                 Toast.makeText(this, "Please enter complete 6-digit code", Toast.LENGTH_SHORT).show()
             }
        }

        resendText.setOnClickListener {
            resendOtp()
        }
    }

    private fun verifyOtp(otp: String) {
        if (email.isNullOrEmpty()) {
            Toast.makeText(this, "Email not found. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = mapOf("email" to email!!, "otp" to otp)
        RetrofitClient.instance.verifyEmail(request).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@VerificationForgotActivity, "OTP verified. Please reset your password", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@VerificationForgotActivity, NewPasswordActivity::class.java)
                    intent.putExtra("email", email)
                    intent.putExtra("otp", otp)
                    startActivity(intent)
                    finish()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorResponse = try { Gson().fromJson(errorBody, RegisterResponse::class.java) } catch (e: Exception) { null }
                    val message = errorResponse?.message ?: errorResponse?.error ?: "Invalid OTP"
                    
                    if (message.contains("Invalid OTP", ignoreCase = true)) {
                        Toast.makeText(this@VerificationForgotActivity, "Invalid OTP", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@VerificationForgotActivity, message, Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                Toast.makeText(this@VerificationForgotActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun resendOtp() {
        if (email.isNullOrEmpty()) return
        
        val request = mapOf("email" to email!!)
        RetrofitClient.instance.forgotPassword(request).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@VerificationForgotActivity, "OTP Resent!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@VerificationForgotActivity, "Failed to resend OTP", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                Toast.makeText(this@VerificationForgotActivity, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupOtpInput(current: EditText, next: EditText?) {
        current.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s?.length == 1 && next != null) {
                    next.requestFocus()
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}
