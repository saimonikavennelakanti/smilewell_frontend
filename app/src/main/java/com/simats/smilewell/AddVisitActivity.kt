package com.simats.smilewell

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.gson.Gson
import com.simats.smilewell.api.AddClinicVisitRequest
import com.simats.smilewell.api.RegisterResponse
import com.simats.smilewell.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar
import java.util.Locale

class AddVisitActivity : AppCompatActivity() {

    private lateinit var etDoctorName: EditText
    private lateinit var etClinicHospital: EditText
    private lateinit var etDate: EditText
    private lateinit var etTime: EditText
    private lateinit var etNotes: EditText
    private lateinit var sessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_visit)

        sessionManager = UserSessionManager(this)
        
        etDoctorName = findViewById(R.id.etDoctorName)
        etClinicHospital = findViewById(R.id.etClinicHospital)
        etDate = findViewById(R.id.etDate)
        etTime = findViewById(R.id.etTime)
        etNotes = findViewById(R.id.etNotes)

        setupInteractions()
    }

    private fun setupInteractions() {
        // Back Navigation
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Date Picker
        etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(this, { _, year, month, dayOfMonth ->
                etDate.setText(String.format(Locale.getDefault(), "%02d/%02d/%d", month + 1, dayOfMonth, year))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            datePickerDialog.show()
        }

        // Time Picker
        etTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val timePickerDialog = TimePickerDialog(this, { _, hourOfDay, minute ->
                val format = if (hourOfDay >= 12) "PM" else "AM"
                val hour = if (hourOfDay > 12) hourOfDay - 12 else if (hourOfDay == 0) 12 else hourOfDay
                etTime.setText(String.format(Locale.getDefault(), "%02d:%02d %s", hour, minute, format))
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false)
            timePickerDialog.show()
        }

        // Save Visit action
        findViewById<AppCompatButton>(R.id.btnSaveVisit).setOnClickListener {
            saveVisit()
        }
    }

    private fun saveVisit() {
        val doctorName = etDoctorName.text.toString().trim()
        val clinic = etClinicHospital.text.toString().trim()
        val date = etDate.text.toString().trim()
        val time = etTime.text.toString().trim()
        val notes = etNotes.text.toString().trim()
        val userId = sessionManager.getUserId()

        if (doctorName.isEmpty()) {
            Toast.makeText(this, "Please enter doctor name", Toast.LENGTH_SHORT).show()
            return
        }

        if (userId == -1) {
            Toast.makeText(this, "User session expired. Please login again.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = AddClinicVisitRequest(userId, doctorName, clinic, date, time, notes)
        
        RetrofitClient.instance.addClinicVisit(request).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@AddVisitActivity, "Visit added successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorResponse = try { Gson().fromJson(errorBody, RegisterResponse::class.java) } catch (e: Exception) { null }
                    val message = errorResponse?.message ?: errorResponse?.error ?: "Failed to add visit"
                    Toast.makeText(this@AddVisitActivity, "Error: $message", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                Toast.makeText(this@AddVisitActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
