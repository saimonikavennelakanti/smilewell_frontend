package com.simats.smilewell

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.simats.smilewell.api.AddContactRequest
import com.simats.smilewell.api.RegisterResponse
import com.simats.smilewell.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddContactActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_contact)

        setupInteractions()
    }

    private fun setupInteractions() {
        // Back Navigation
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Setup Relationship Spinner
        val spinnerRelationship = findViewById<Spinner>(R.id.spinnerRelationship)
        val categories = resources.getStringArray(R.array.contact_categories)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRelationship.adapter = adapter

        // Save Contact action
        findViewById<AppCompatButton>(R.id.btnSaveContact).setOnClickListener {
            val fullName = findViewById<android.widget.EditText>(R.id.etFullName).text.toString().trim()
            val phoneNumber = findViewById<android.widget.EditText>(R.id.etPhoneNumber).text.toString().trim()
            val relationship = spinnerRelationship.selectedItem.toString()

            if (fullName.isEmpty() || phoneNumber.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val sessionManager = UserSessionManager(this)
            val userId = sessionManager.getUserId()

            if (!sessionManager.isLoggedIn() || userId == -1) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = AddContactRequest(userId, fullName, phoneNumber, relationship)
            RetrofitClient.instance.add_emergency_contact(request)
                .enqueue(object : Callback<RegisterResponse> {
                    override fun onResponse(
                        call: Call<RegisterResponse>,
                        response: Response<RegisterResponse>
                    ) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@AddContactActivity, "Contact saved", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@AddContactActivity, "Failed to save contact", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                        Toast.makeText(this@AddContactActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }
}
