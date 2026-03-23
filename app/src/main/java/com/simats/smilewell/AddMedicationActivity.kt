package com.simats.smilewell

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.gson.Gson
import com.simats.smilewell.api.AddMedicationRequest
import com.simats.smilewell.api.RegisterResponse
import com.simats.smilewell.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar
import java.util.Locale

class AddMedicationActivity : AppCompatActivity() {

    private lateinit var etMedName: EditText
    private lateinit var etDosage: EditText
    private lateinit var spinnerFrequency: AutoCompleteTextView
    private lateinit var etTime: EditText
    private lateinit var etStartDate: EditText
    private lateinit var etEndDate: EditText
    private lateinit var sessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_medication)

        sessionManager = UserSessionManager(this)
        
        etMedName = findViewById(R.id.etMedName)
        etDosage = findViewById(R.id.etDosage)
        spinnerFrequency = findViewById(R.id.spinnerFrequency)
        etTime = findViewById(R.id.etTime)
        etStartDate = findViewById(R.id.etStartDate)
        etEndDate = findViewById(R.id.etEndDate)

        setupFrequencySpinner()
        setupInteractions()
    }

    private fun setupFrequencySpinner() {
        val options = arrayOf(
            "Daily", 
            "Twice a day", 
            "Three times a day",
            "Four times a day",
            "Every 4 hours",
            "Every 6 hours",
            "Two days once", 
            "Weekly",
            "Bi-weekly",
            "Monthly"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, options)
        spinnerFrequency.setAdapter(adapter)
    }

    private fun setupInteractions() {
        // Back Navigation
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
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

        // Start Date Picker
        etStartDate.setOnClickListener {
            showDatePicker(etStartDate)
        }

        // End Date Picker
        etEndDate.setOnClickListener {
            showDatePicker(etEndDate)
        }

        // Save Medication action
        findViewById<AppCompatButton>(R.id.btnSaveMedication).setOnClickListener {
            saveMedication()
        }
    }

    private fun showDatePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(this, { _, year, month, dayOfMonth ->
            editText.setText(String.format(Locale.getDefault(), "%02d/%02d/%d", month + 1, dayOfMonth, year))
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
        datePickerDialog.show()
    }

    private fun saveMedication() {
        val name = etMedName.text.toString().trim()
        val dosage = etDosage.text.toString().trim()
        val frequency = spinnerFrequency.text.toString().trim()
        val time = etTime.text.toString().trim()
        val startDate = etStartDate.text.toString().trim()
        val endDate = etEndDate.text.toString().trim()
        val userId = sessionManager.getUserId()

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter medication name", Toast.LENGTH_SHORT).show()
            return
        }

        if (userId == -1) {
            Toast.makeText(this, "User session expired. Please login again.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = AddMedicationRequest(userId, name, dosage, frequency, time, startDate, endDate)
        
        RetrofitClient.instance.addMedication(request).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@AddMedicationActivity, "Medication added successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorResponse = try { Gson().fromJson(errorBody, RegisterResponse::class.java) } catch (e: Exception) { null }
                    val message = errorResponse?.message ?: errorResponse?.error ?: "Failed to add medication"
                    Toast.makeText(this@AddMedicationActivity, "Error: $message", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                Toast.makeText(this@AddMedicationActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
