package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.simats.smilewell.api.Medication
import com.simats.smilewell.api.RegisterResponse
import com.simats.smilewell.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MyMedicationsActivity : AppCompatActivity() {

    private lateinit var rvMedications: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: MedicationAdapter
    private lateinit var sessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_medications)

        sessionManager = UserSessionManager(this)
        rvMedications = findViewById(R.id.rvMedications)
        progressBar = findViewById(R.id.progressBar)

        rvMedications.layoutManager = LinearLayoutManager(this)
        adapter = MedicationAdapter(emptyList()) { medId ->
            showDeleteConfirmation(medId)
        }
        rvMedications.adapter = adapter

        setupInteractions()
    }

    override fun onResume() {
        super.onResume()
        fetchMedications()
    }

    private fun setupInteractions() {
        // Back Navigation
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Add Button and FAB
        findViewById<View>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddMedicationActivity::class.java))
        }

        findViewById<View>(R.id.btnFABAdd).setOnClickListener {
            startActivity(Intent(this, AddMedicationActivity::class.java))
        }
    }

    private fun fetchMedications() {
        val userId = sessionManager.getUserId()
        if (userId == -1) {
            Toast.makeText(this, "Please login to view medications", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        RetrofitClient.instance.getMedications(userId).enqueue(object : Callback<List<Medication>> {
            override fun onResponse(call: Call<List<Medication>>, response: Response<List<Medication>>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    val medications = response.body() ?: emptyList()
                    adapter.updateData(medications)
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorResponse = try { Gson().fromJson(errorBody, RegisterResponse::class.java) } catch (e: Exception) { null }
                    val message = errorResponse?.message ?: errorResponse?.error ?: "Failed to load medications"
                    Toast.makeText(this@MyMedicationsActivity, "Error: $message", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<Medication>>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@MyMedicationsActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showDeleteConfirmation(medId: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Medication")
            .setMessage("Are you sure you want to delete this medication?")
            .setPositiveButton("Delete") { _, _ ->
                deleteMedication(medId)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteMedication(medId: Int) {
        progressBar.visibility = View.VISIBLE
        RetrofitClient.instance.deleteMedication(medId).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    Toast.makeText(this@MyMedicationsActivity, "Medication deleted", Toast.LENGTH_SHORT).show()
                    fetchMedications() // Refresh list
                } else {
                    Toast.makeText(this@MyMedicationsActivity, "Failed to delete", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@MyMedicationsActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
