package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.simats.smilewell.api.RetrofitClient

class ProfileActivity : AppCompatActivity() {
    private lateinit var sessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable Edge-to-Edge display
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        sessionManager = UserSessionManager(this)

        // Adjust padding for top transparent header
        val mainView = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        updateProfileUI()
        setupInteractions()
    }

    override fun onResume() {
        super.onResume()
        updateProfileUI()
    }

    private fun updateProfileUI() {
        val pUserName = findViewById<TextView>(R.id.pUserName)
        val pPhone = findViewById<TextView>(R.id.pPhone)
        val profileAvatar = findViewById<ImageView>(R.id.profileAvatar)

        val fullName = sessionManager.getFullName()
        if (!fullName.isNullOrEmpty()) {
            pUserName.text = fullName
        }

        val profileImage = sessionManager.getProfileImage()
        if (!profileImage.isNullOrEmpty()) {
            val imageUrl = if (profileImage.startsWith("http")) profileImage else RetrofitClient.BASE_URL + profileImage
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .circleCrop()
                .into(profileAvatar)
        } else {
            profileAvatar.setImageResource(R.drawable.ic_profile)
        }
    }

    private fun setupInteractions() {
        // Edit Profile Navigation
        findViewById<View>(R.id.editProfileBtn)?.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        findViewById<View>(R.id.itemEditProfile)?.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        findViewById<View>(R.id.itemNotifications)?.setOnClickListener {
            startActivity(Intent(this, NotificationSettingsActivity::class.java))
        }

        findViewById<View>(R.id.itemLanguage)?.setOnClickListener {
            startActivity(Intent(this, SelectLanguageActivity::class.java))
        }

        findViewById<View>(R.id.itemHelp)?.setOnClickListener {
            startActivity(Intent(this, EmergencyContactsActivity::class.java))
        }

        findViewById<View>(R.id.itemTerms)?.setOnClickListener {
            startActivity(Intent(this, TermsActivity::class.java))
        }

        findViewById<View>(R.id.itemPrivacy)?.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }

        findViewById<View>(R.id.navScan)?.setOnClickListener {
            startActivity(Intent(this, OralScanIntroActivity::class.java))
        }

        findViewById<View>(R.id.navHome)?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        findViewById<View>(R.id.navResults)?.setOnClickListener {
            startActivity(Intent(this, HealthHistoryActivity::class.java))
        }

        // Help icon in bottom nav -> Emergency Contacts
        val bottomNav = findViewById<LinearLayout>(R.id.bottomNav)
        bottomNav?.getChildAt(3)?.setOnClickListener {
            startActivity(Intent(this@ProfileActivity, EmergencyContactsActivity::class.java))
        }

        // Logout Click
        findViewById<View>(R.id.itemLogout)?.setOnClickListener {
            sessionManager.logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
