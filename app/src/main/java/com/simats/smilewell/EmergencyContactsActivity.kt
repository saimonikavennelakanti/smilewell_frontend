package com.simats.smilewell

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.smilewell.api.EmergencyContact
import com.simats.smilewell.api.RegisterResponse
import com.simats.smilewell.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EmergencyContactsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EmergencyContactAdapter
    private var contactList: List<EmergencyContact> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_emergency_contacts)

        setupRecyclerView()
        setupInteractions()
    }

    override fun onResume() {
        super.onResume()
        fetchEmergencyContacts()
    }

    private fun setupRecyclerView() {
        recyclerView = findViewById(R.id.rvEmergencyContacts)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = EmergencyContactAdapter(contactList, 
            onCallClick = { contact ->
                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL)
                intent.data = android.net.Uri.parse("tel:${contact.phone_number}")
                startActivity(intent)
            },
            onDeleteClick = { contact ->
                deleteContact(contact)
            }
        )
        recyclerView.adapter = adapter
    }

    private fun fetchEmergencyContacts() {
        val sessionManager = UserSessionManager(this)
        val userId = sessionManager.getUserId()

        if (userId != -1) {
            RetrofitClient.instance.getEmergencyContacts(userId).enqueue(object : Callback<List<EmergencyContact>> {
                override fun onResponse(call: Call<List<EmergencyContact>>, response: Response<List<EmergencyContact>>) {
                    if (response.isSuccessful) {
                        contactList = response.body() ?: emptyList()
                        adapter.updateData(contactList)
                    }
                }

                override fun onFailure(call: Call<List<EmergencyContact>>, t: Throwable) {
                    Toast.makeText(this@EmergencyContactsActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    private fun deleteContact(contact: EmergencyContact) {
        RetrofitClient.instance.deleteEmergencyContact(contact.id).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@EmergencyContactsActivity, "Contact deleted", Toast.LENGTH_SHORT).show()
                    fetchEmergencyContacts()
                } else {
                    Toast.makeText(this@EmergencyContactsActivity, "Failed to delete contact", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                Toast.makeText(this@EmergencyContactsActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupInteractions() {
        // Back Navigation
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Add actions
        findViewById<android.view.View>(R.id.btnAdd).setOnClickListener {
            startActivity(android.content.Intent(this, AddContactActivity::class.java))
        }

        findViewById<android.view.View>(R.id.btnFABAdd).setOnClickListener {
            startActivity(android.content.Intent(this, AddContactActivity::class.java))
        }
    }
}
