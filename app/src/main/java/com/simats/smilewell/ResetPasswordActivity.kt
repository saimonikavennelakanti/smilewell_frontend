package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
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

class ResetPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reset_password)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val backButton = findViewById<ImageView>(R.id.backButton)
        val mailIdInput = findViewById<EditText>(R.id.mailIdInput)
        val continueButton = findViewById<Button>(R.id.continueButton)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        backButton.setOnClickListener {
            finish()
        }

        continueButton.setOnClickListener {
            val email = mailIdInput.text.toString().trim()
            if (email.isNotEmpty()) {
                progressBar.visibility = View.VISIBLE
                continueButton.isEnabled = false

                val request = mapOf("email" to email)
                RetrofitClient.instance.forgotPassword(request).enqueue(object : Callback<RegisterResponse> {
                    override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                        progressBar.visibility = View.GONE
                        continueButton.isEnabled = true

                        if (response.isSuccessful) {
                            Toast.makeText(this@ResetPasswordActivity, "Reset code sent!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this@ResetPasswordActivity, VerificationForgotActivity::class.java)
                            intent.putExtra("email", email)
                            startActivity(intent)
                        } else {
                            val errorBody = response.errorBody()?.string()
                            val errorResponse = try { Gson().fromJson(errorBody, RegisterResponse::class.java) } catch (e: Exception) { null }
                            val message = errorResponse?.message ?: errorResponse?.error ?: "Invalid user"
                            Toast.makeText(this@ResetPasswordActivity, message, Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                        progressBar.visibility = View.GONE
                        continueButton.isEnabled = true
                        Toast.makeText(this@ResetPasswordActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                Toast.makeText(this, "Please enter your Mail ID", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
