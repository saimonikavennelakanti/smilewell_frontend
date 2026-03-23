package com.simats.smilewell

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.material.button.MaterialButton
import com.simats.smilewell.api.RetrofitClient
import com.simats.smilewell.api.AnalysisResponse
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class UploadPhotoActivity : AppCompatActivity() {

    private var selectedPhotoUri: Uri? = null
    private var photoSource: String = "gallery" // Default to gallery
    private lateinit var ivPreview: ImageView
    private lateinit var llUploadPlaceholder: LinearLayout
    private lateinit var sessionManager: UserSessionManager

    private val selectPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedPhotoUri = it
            photoSource = "gallery"
            showPreview(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_photo)

        sessionManager = UserSessionManager(this)
        ivPreview = findViewById(R.id.ivPreview)
        llUploadPlaceholder = findViewById(R.id.llUploadPlaceholder)

        val photoUriString = intent.getStringExtra("PHOTO_URI")
        if (photoUriString != null) {
            selectedPhotoUri = Uri.parse(photoUriString)
            photoSource = "camera"
            showPreview(selectedPhotoUri!!)
        }

        setupListeners()
    }

    private fun showPreview(uri: Uri) {
        ivPreview.visibility = View.VISIBLE
        llUploadPlaceholder.visibility = View.GONE
        ivPreview.setImageURI(uri)
    }

    private fun setupListeners() {
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<ConstraintLayout>(R.id.clUploadArea).setOnClickListener {
            selectPhotoLauncher.launch("image/*")
        }

        findViewById<MaterialButton>(R.id.btnAnalyze).setOnClickListener {
            if (selectedPhotoUri == null) {
                Toast.makeText(this, "Please select or take a photo first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            // Navigate to AnalysisWaitActivity directly as requested
            val intent = Intent(this, AnalysisWaitActivity::class.java)
            intent.putExtra("PHOTO_SOURCE", photoSource)
            startActivity(intent)
            finish()
            
            // Note: We are skipping the actual uploadPhoto call for now 
            // to fulfill the user's specific request for navigation flow and mocked scores.
        }

        val grid = findViewById<GridLayout>(R.id.glRecentPhotos)
        for (i in 0 until grid.childCount) {
            val child = grid.getChildAt(i)
            child.setOnClickListener {
                Toast.makeText(this, "Selected recent photo ${i + 1}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Keeping helper methods but they are currently unused in the new navigation flow
    private fun getFileFromUri(uri: Uri): File? {
        return try {
            val contentResolver = contentResolver
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(cacheDir, "upload_image.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file
        } catch (e: Exception) {
            null
        }
    }
}
