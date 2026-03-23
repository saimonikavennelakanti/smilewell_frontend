package com.simats.smilewell

import android.content.Intent
import com.simats.smilewell.R
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Use local variables that match the XML IDs to avoid confusion
        val imgSplashLogo: ImageView = findViewById(R.id.imgSplashLogo)
        val txtSplashAppName: TextView = findViewById(R.id.txtSplashAppName)

        // Initial state for animation (hidden and slightly lower)
        imgSplashLogo.alpha = 0f
        imgSplashLogo.translationY = 50f
        txtSplashAppName.alpha = 0f
        txtSplashAppName.translationY = 50f

        // Animate Logo
        imgSplashLogo.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(1500)
            .setInterpolator(DecelerateInterpolator())
            .start()

        // Animate Text with a slight delay
        txtSplashAppName.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(1500)
            .setStartDelay(300)
            .setInterpolator(DecelerateInterpolator())
            .start()

        // Transition to WelcomeActivity after 3 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
        }, 3000)
    }
}
