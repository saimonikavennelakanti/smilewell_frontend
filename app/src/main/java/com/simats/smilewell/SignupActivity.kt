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
import com.simats.smilewell.api.RegisterRequest
import com.simats.smilewell.api.RegisterResponse
import com.simats.smilewell.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SignupActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val backButton = findViewById<ImageView>(R.id.backButton)
        val verifyButton = findViewById<Button>(R.id.verifyButton)
        val fullNameInput = findViewById<EditText>(R.id.fullNameInput)
        val mailIdInput = findViewById<EditText>(R.id.mailIdInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val confirmPasswordInput = findViewById<EditText>(R.id.confirmPasswordInput)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        backButton.setOnClickListener {
            finish() // Go back to Login
        }

        verifyButton.setOnClickListener {
            val fullName = fullNameInput.text.toString().trim()
            val mailId = mailIdInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val confirmPassword = confirmPasswordInput.text.toString().trim()

            if (fullName.isEmpty() || mailId.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Show progress bar and disable button
            progressBar.visibility = View.VISIBLE
            verifyButton.isEnabled = false

            val request = RegisterRequest(
                full_name = fullName,
                email = mailId,
                password = password
            )

            RetrofitClient.instance.registerUser(request).enqueue(object : Callback<RegisterResponse> {
                override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                    progressBar.visibility = View.GONE
                    verifyButton.isEnabled = true

                    if (response.isSuccessful) {
                        Toast.makeText(this@SignupActivity, response.body()?.message ?: "OTP has been sent.", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@SignupActivity, VerificationActivity::class.java)
                        intent.putExtra("email", mailId)
                        startActivity(intent)
                    } else {
                        val errorBody = response.errorBody()?.string()
                        val errorResponse = try {
                            Gson().fromJson(errorBody, RegisterResponse::class.java)
                        } catch (e: Exception) {
                            null
                        }
                        val errorMessage = errorResponse?.message ?: errorResponse?.error ?: "Registration failed"

                        if (errorMessage.contains("already exist", ignoreCase = true) || errorMessage.contains("already in database", ignoreCase = true)) {
                            Toast.makeText(this@SignupActivity, "User already exists. Go to login", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@SignupActivity, errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    verifyButton.isEnabled = true
                    Toast.makeText(this@SignupActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}
