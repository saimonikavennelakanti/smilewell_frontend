package com.simats.smilewell

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class HelpSupportActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help_support)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressed()
        }

        setupFaqs()
    }

    private fun setupFaqs() {
        val faqs = listOf(
            Triple(R.id.layoutFaq1, R.id.tvAnswer1, R.id.arrow1),
            Triple(R.id.layoutFaq2, R.id.tvAnswer2, R.id.arrow2),
            Triple(R.id.layoutFaq3, R.id.tvAnswer3, R.id.arrow3),
            Triple(R.id.layoutFaq4, R.id.tvAnswer4, R.id.arrow4),
            Triple(R.id.layoutFaq5, R.id.tvAnswer5, R.id.arrow5),
            Triple(R.id.layoutFaq6, R.id.tvAnswer6, R.id.arrow6),
            Triple(R.id.layoutFaq7, R.id.tvAnswer7, R.id.arrow7),
            Triple(R.id.layoutFaq8, R.id.tvAnswer8, R.id.arrow8)
        )

        faqs.forEach { (layoutId, answerId, arrowId) ->
            val layout = findViewById<android.view.View>(layoutId)
            val answer = findViewById<android.view.View>(answerId)
            val arrow = findViewById<ImageView>(arrowId)

            layout.setOnClickListener {
                if (answer.visibility == android.view.View.VISIBLE) {
                    answer.visibility = android.view.View.GONE
                    arrow.animate().rotation(0f).setDuration(200).start()
                } else {
                    answer.visibility = android.view.View.VISIBLE
                    arrow.animate().rotation(180f).setDuration(200).start()
                }
            }
        }
    }
}
