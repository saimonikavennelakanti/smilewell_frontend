package com.simats.smilewell

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.simats.smilewell.api.*
import com.simats.smilewell.api.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class EditProfileActivity : AppCompatActivity() {

    private lateinit var ivAvatar: ImageView
    private lateinit var etFullName: EditText
    private lateinit var etPhoneNumber: EditText
    private lateinit var etEmail: EditText
    private lateinit var sessionManager: UserSessionManager
    private var selectedImageUri: Uri? = null

    private lateinit var pickImageLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile)

        sessionManager = UserSessionManager(this)
        ivAvatar = findViewById(R.id.ivAvatar)
        etFullName = findViewById(R.id.etFullName)
        etPhoneNumber = findViewById(R.id.etPhoneNumber)
        etEmail = findViewById(R.id.etEmail)

        pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                selectedImageUri = result.data?.data
                selectedImageUri?.let {
                    Glide.with(this).load(it).circleCrop().into(ivAvatar)
                }
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        loadProfileData()
        setupInteractions()
    }

    private fun loadProfileData() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        RetrofitClient.instance.getProfile(userId).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                if (response.isSuccessful) {
                    val profile = response.body()
                    etFullName.setText(profile?.full_name)
                    etPhoneNumber.setText(profile?.phone_number)
                    etEmail.setText(profile?.email)
                    
                    profile?.profile_image?.let {
                        sessionManager.saveProfileData(profile.full_name ?: "", it)
                        val imageUrl = RetrofitClient.BASE_URL + it
                        Glide.with(this@EditProfileActivity)
                            .load(imageUrl)
                            .placeholder(R.drawable.ic_profile)
                            .error(R.drawable.ic_profile)
                            .circleCrop()
                            .into(ivAvatar)
                    }
                }
            }
            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                Toast.makeText(this@EditProfileActivity, "Error loading profile", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupInteractions() {
        findViewById<View>(R.id.btnBack)?.setOnClickListener { finish() }

        findViewById<View>(R.id.avatarContainer)?.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImageLauncher.launch(intent)
        }

        findViewById<AppCompatButton>(R.id.btnSaveChanges)?.setOnClickListener {
            saveChanges()
        }
    }

    private fun saveChanges() {
        val userId = sessionManager.getUserId()
        val fullName = etFullName.text.toString().trim()
        val phoneNumber = etPhoneNumber.text.toString().trim()

        if (userId == -1) return

        val request = UpdateProfileRequest(userId, fullName, phoneNumber)

        RetrofitClient.instance.updateProfile(request).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                if (response.isSuccessful) {
                    sessionManager.saveProfileData(fullName, sessionManager.getProfileImage())
                    if (selectedImageUri != null) {
                        uploadImage(userId)
                    } else {
                        Toast.makeText(this@EditProfileActivity, "Profile updated", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            }
            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                Toast.makeText(this@EditProfileActivity, "Error saving profile", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun uploadImage(userId: Int) {
        val file = getFileFromUri(selectedImageUri!!) ?: return
        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
        val userIdBody = userId.toString().toRequestBody("text/plain".toMediaTypeOrNull())

        RetrofitClient.instance.uploadProfileImage(body, userIdBody).enqueue(object : Callback<ProfileImageResponse> {
            override fun onResponse(call: Call<ProfileImageResponse>, response: Response<ProfileImageResponse>) {
                if (response.isSuccessful) {
                    val newImage = response.body()?.profile_image
                    sessionManager.saveProfileData(etFullName.text.toString(), newImage)
                    Toast.makeText(this@EditProfileActivity, "Profile and image updated", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            override fun onFailure(call: Call<ProfileImageResponse>, t: Throwable) {
                Toast.makeText(this@EditProfileActivity, "Error uploading image", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun getFileFromUri(uri: Uri): File? {
        val inputStream = contentResolver.openInputStream(uri) ?: return null
        val file = File(cacheDir, "temp_image.jpg")
        val outputStream = FileOutputStream(file)
        inputStream.copyTo(outputStream)
        outputStream.close()
        inputStream.close()
        return file
    }
}
