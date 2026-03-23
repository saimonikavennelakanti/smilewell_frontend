package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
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

class NewPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_new_password)

        val email = intent.getStringExtra("email")
        val otp = intent.getStringExtra("otp")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val backButton = findViewById<ImageView>(R.id.backButton)
        val newPasswordInput = findViewById<EditText>(R.id.newPasswordInput)
        val confirmPasswordInput = findViewById<EditText>(R.id.confirmPasswordInput)
        val resetButton = findViewById<Button>(R.id.resetButton)

        backButton.setOnClickListener {
            finish()
        }

        resetButton.setOnClickListener {
            val newPass = newPasswordInput.text.toString().trim()
            val confirmPass = confirmPasswordInput.text.toString().trim()

            if (newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPass != confirmPass) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (email == null || otp == null) {
                Toast.makeText(this, "Session error. Please try again.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = mapOf(
                "email" to email,
                "otp" to otp,
                "password" to newPass
            )

            RetrofitClient.instance.resetPassword(request).enqueue(object : Callback<RegisterResponse> {
                override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@NewPasswordActivity, "Password reset successful!", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@NewPasswordActivity, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        val errorBody = response.errorBody()?.string()
                        val errorResponse = try { Gson().fromJson(errorBody, RegisterResponse::class.java) } catch (e: Exception) { null }
                        val message = errorResponse?.message ?: errorResponse?.error ?: "Reset failed"
                        Toast.makeText(this@NewPasswordActivity, message, Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                    Toast.makeText(this@NewPasswordActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}
