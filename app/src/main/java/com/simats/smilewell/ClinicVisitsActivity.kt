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
import com.simats.smilewell.api.ClinicVisit
import com.simats.smilewell.api.RegisterResponse
import com.simats.smilewell.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ClinicVisitsActivity : AppCompatActivity() {

    private lateinit var rvClinicVisits: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: ClinicVisitAdapter
    private lateinit var sessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clinic_visits)

        sessionManager = UserSessionManager(this)
        rvClinicVisits = findViewById(R.id.rvClinicVisits)
        progressBar = findViewById(R.id.progressBar)

        rvClinicVisits.layoutManager = LinearLayoutManager(this)
        adapter = ClinicVisitAdapter(emptyList()) { visitId ->
            showDeleteConfirmation(visitId)
        }
        rvClinicVisits.adapter = adapter

        setupInteractions()
    }

    override fun onResume() {
        super.onResume()
        fetchVisits()
    }

    private fun setupInteractions() {
        // Back Navigation
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Add actions
        findViewById<View>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddVisitActivity::class.java))
        }

        findViewById<View>(R.id.btnFABAdd).setOnClickListener {
            startActivity(Intent(this, AddVisitActivity::class.java))
        }
    }

    private fun fetchVisits() {
        val userId = sessionManager.getUserId()
        if (userId == -1) {
            Toast.makeText(this, "Please login to view visits", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        RetrofitClient.instance.getClinicVisits(userId).enqueue(object : Callback<List<ClinicVisit>> {
            override fun onResponse(call: Call<List<ClinicVisit>>, response: Response<List<ClinicVisit>>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    val visits = response.body() ?: emptyList()
                    adapter.updateData(visits)
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorResponse = try { Gson().fromJson(errorBody, RegisterResponse::class.java) } catch (e: Exception) { null }
                    val message = errorResponse?.message ?: errorResponse?.error ?: "Failed to load visits"
                    Toast.makeText(this@ClinicVisitsActivity, "Error: $message", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<ClinicVisit>>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@ClinicVisitsActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showDeleteConfirmation(visitId: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Visit")
            .setMessage("Are you sure you want to delete this visit record?")
            .setPositiveButton("Delete") { _, _ ->
                deleteVisit(visitId)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteVisit(visitId: Int) {
        progressBar.visibility = View.VISIBLE
        RetrofitClient.instance.deleteClinicVisit(visitId).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    Toast.makeText(this@ClinicVisitsActivity, "Visit deleted", Toast.LENGTH_SHORT).show()
                    fetchVisits() // Refresh list
                } else {
                    Toast.makeText(this@ClinicVisitsActivity, "Failed to delete", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@ClinicVisitsActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
