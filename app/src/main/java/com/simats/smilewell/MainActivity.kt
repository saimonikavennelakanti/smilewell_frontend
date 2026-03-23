package com.simats.smilewell

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.appcompat.app.AlertDialog
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.bumptech.glide.Glide
import com.simats.smilewell.api.ClinicVisit
import com.simats.smilewell.api.Medication
import com.simats.smilewell.api.RetrofitClient
import com.simats.smilewell.api.LatestAssessmentResponse
import com.simats.smilewell.api.UpdateTaskStatusRequest
import com.simats.smilewell.api.RegisterResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    private lateinit var sessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        sessionManager = UserSessionManager(this)

        val mainView = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        updateProfileUI()
        setupClickListeners()
        scheduleNotifications()
    }

    private fun scheduleNotifications() {
        val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(
            15, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "NotificationCheck",
            ExistingPeriodicWorkPolicy.REPLACE, // Change to REPLACE to apply new interval immediately
            workRequest
        )
    }

    override fun onResume() {
        super.onResume()
        updateProfileUI()
        fetchTodayTasks()
        fetchLatestAssessment()
    }

    private fun updateProfileUI() {
        val userNameTextView = findViewById<TextView>(R.id.userName)
        val ivUserAvatar = findViewById<ImageView>(R.id.ivUserAvatar)
        
        val fullName = sessionManager.getFullName()
        if (!fullName.isNullOrEmpty()) {
            userNameTextView.text = fullName
        }

        val profileImage = sessionManager.getProfileImage()
        if (!profileImage.isNullOrEmpty()) {
            val imageUrl = if (profileImage.startsWith("http")) profileImage else RetrofitClient.BASE_URL + profileImage
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .circleCrop()
                .into(ivUserAvatar)
        } else {
            ivUserAvatar.setImageResource(R.drawable.ic_profile)
        }
    }
    
    private fun fetchLatestAssessment() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        RetrofitClient.instance.getLatestAssessment(userId).enqueue(object : Callback<LatestAssessmentResponse> {
            override fun onResponse(call: Call<LatestAssessmentResponse>, response: Response<LatestAssessmentResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    updateHealthScores(body.oral_score, body.mental_score)
                }
            }
            override fun onFailure(call: Call<LatestAssessmentResponse>, t: Throwable) {}
        })
    }

    private fun updateHealthScores(oral: Int, mental: Int) {
        val oralHealthScore = findViewById<TextView>(R.id.oralHealthScore)
        val oralHealthProgress = findViewById<android.widget.ProgressBar>(R.id.oralHealthProgress)
        val mentalWellnessScore = findViewById<TextView>(R.id.mentalWellnessScore)
        val mentalWellnessProgress = findViewById<android.widget.ProgressBar>(R.id.mentalWellnessProgress)

        oralHealthScore?.text = oral.toString()
        oralHealthProgress?.progress = oral
        
        mentalWellnessScore?.text = mental.toString()
        mentalWellnessProgress?.progress = mental
    }

    private fun setupClickListeners() {
        findViewById<View>(R.id.emergencyBtn)?.setOnClickListener {
            startActivity(Intent(this, EmergencyContactsActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.bottomNav)?.getChildAt(3)?.setOnClickListener {
            startActivity(Intent(this, EmergencyContactsActivity::class.java))
        }

        findViewById<View>(R.id.medicationCard)?.setOnClickListener {
            startActivity(Intent(this, MyMedicationsActivity::class.java))
        }

        findViewById<View>(R.id.btnMeds)?.setOnClickListener {
            startActivity(Intent(this, MyMedicationsActivity::class.java))
        }

        findViewById<View>(R.id.btnVisits)?.setOnClickListener {
            startActivity(Intent(this, ClinicVisitsActivity::class.java))
        }

        findViewById<View>(R.id.btnScan)?.setOnClickListener {
            startActivity(Intent(this, OralScanIntroActivity::class.java))
        }

        findViewById<View>(R.id.btnResults)?.setOnClickListener {
            startActivity(Intent(this, HealthHistoryActivity::class.java))
        }

        findViewById<View>(R.id.viewHistory)?.setOnClickListener {
            startActivity(Intent(this, HealthHistoryActivity::class.java))
        }

        findViewById<View>(R.id.navScan)?.setOnClickListener {
            startActivity(Intent(this, OralScanIntroActivity::class.java))
        }

        findViewById<View>(R.id.navResults)?.setOnClickListener {
            startActivity(Intent(this, HealthHistoryActivity::class.java))
        }

        findViewById<View>(R.id.navProfile)?.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<View>(R.id.assessmentCard)?.setOnClickListener {
            startActivity(Intent(this, DailyHealthCheckActivity::class.java))
        }
        
        findViewById<View>(R.id.startAssessmentBtn)?.setOnClickListener {
            startActivity(Intent(this, DailyHealthCheckActivity::class.java))
        }

        findViewById<View>(R.id.voiceCard)?.setOnClickListener {
            startActivity(Intent(this, VoiceAssisstance1Activity::class.java))
        }

        findViewById<View>(R.id.avatarContainer)?.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        
        findViewById<View>(R.id.bellContainer)?.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
    }

    private data class DashboardTask(
        val name: String,
        val time: String,
        val iconRes: Int,
        var isDone: Boolean,
        val rawTime: Date? = null
    )

    private var currentTaskFetchId = 0
    private fun fetchTodayTasks() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        val fetchId = ++currentTaskFetchId
        val today = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date())

        // Use a counter or simple aggregation logic
        var statusMap: Map<String, Boolean> = emptyMap()
        var medications: List<Medication> = emptyList()
        var clinicVisits: List<ClinicVisit> = emptyList()
        
        var responsesReceived = 0
        val totalExpected = 3

        fun checkAndRender() {
            responsesReceived++
            if (responsesReceived == totalExpected && fetchId == currentTaskFetchId) {
                renderAllTasks(userId, today, statusMap, medications, clinicVisits)
            }
        }

        // 1. Fetch Status Map
        RetrofitClient.instance.getTaskStatus(userId, today).enqueue(object : Callback<Map<String, Boolean>> {
            override fun onResponse(call: Call<Map<String, Boolean>>, response: Response<Map<String, Boolean>>) {
                statusMap = response.body() ?: emptyMap()
                checkAndRender()
            }
            override fun onFailure(call: Call<Map<String, Boolean>>, t: Throwable) {
                checkAndRender()
            }
        })

        // 2. Fetch Medications
        RetrofitClient.instance.getMedications(userId).enqueue(object : Callback<List<Medication>> {
            override fun onResponse(call: Call<List<Medication>>, response: Response<List<Medication>>) {
                medications = response.body() ?: emptyList()
                checkAndRender()
            }
            override fun onFailure(call: Call<List<Medication>>, t: Throwable) {
                checkAndRender()
            }
        })

        // 3. Fetch Clinic Visits
        RetrofitClient.instance.getClinicVisits(userId).enqueue(object : Callback<List<ClinicVisit>> {
            override fun onResponse(call: Call<List<ClinicVisit>>, response: Response<List<ClinicVisit>>) {
                clinicVisits = response.body() ?: emptyList()
                checkAndRender()
            }
            override fun onFailure(call: Call<List<ClinicVisit>>, t: Throwable) {
                checkAndRender()
            }
        })
    }

    private fun renderAllTasks(userId: Int, today: String, statusMap: Map<String, Boolean>, medicines: List<Medication>, visits: List<ClinicVisit>) {
        val tasksList = findViewById<LinearLayout>(R.id.tasksList)
        tasksList?.removeAllViews()

        val allTasks = mutableListOf<DashboardTask>()
        val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
        val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())

        // Morning Brushing
        val morningBrushingName = "Morning Brushing"
        val morningTime = try { timeFormat.parse("8:00 AM") } catch (e: Exception) { null }
        allTasks.add(DashboardTask(morningBrushingName, "8:00 AM", R.drawable.ic_check_circle_outline, statusMap[morningBrushingName] == true, morningTime))

        // Medications
        medicines.forEach { med ->
            val taskLabel = "${med.medication_name} (${med.dosage ?: ""})"
            val medTime = try { 
                // Handle different time formats if necessary, assuming "h:mm a"
                timeFormat.parse(med.time ?: "12:00 PM") 
            } catch (e: Exception) { null }
            allTasks.add(DashboardTask(taskLabel, med.time ?: "Scheduled", R.drawable.ic_pill_capsule, statusMap[taskLabel] == true, medTime))
        }

        // Clinic Visits (only for today)
        visits.forEach { visit ->
            if (visit.date == today) {
                val taskLabel = "Visit: ${visit.doctor_name}"
                val visitTime = try { timeFormat.parse(visit.time ?: "12:00 PM") } catch (e: Exception) { null }
                allTasks.add(DashboardTask(taskLabel, visit.time ?: "Scheduled", R.drawable.ic_calendar, statusMap[taskLabel] == true, visitTime))
            }
        }

        // Evening Brushing
        val eveningBrushingName = "Evening Brushing"
        val eveningTime = try { timeFormat.parse("8:00 PM") } catch (e: Exception) { null }
        allTasks.add(DashboardTask(eveningBrushingName, "8:00 PM", R.drawable.ic_care, statusMap[eveningBrushingName] == true, eveningTime))

        // Sort by time
        allTasks.sortBy { it.rawTime }

        var tasksDone = 0
        var nextDueMed: Medication? = null

        allTasks.forEach { task ->
            addTaskItem(task.name, task.time, task.iconRes, task.isDone)
            if (task.isDone) tasksDone++
            
            // Identify next due medication for the card
            if (task.iconRes == R.drawable.ic_pill_capsule && !task.isDone && nextDueMed == null) {
                // Find matching medication object
                nextDueMed = medicines.find { "${it.medication_name} (${it.dosage ?: ""})" == task.name }
            }
        }

        updateProgressText(tasksDone, allTasks.size)
        updateMedicationDueCard(nextDueMed)
    }

    private fun updateMedicationDueCard(nextDueMed: Medication?) {
        val medInfo = findViewById<TextView>(R.id.medInfo)
        val medTimeChip = findViewById<View>(R.id.medTimeChip)
        val medTimeText = findViewById<TextView>(R.id.medTimeText)

        if (nextDueMed != null) {
            medInfo?.text = "${nextDueMed.medication_name} ${nextDueMed.dosage ?: ""} \u2022 ${nextDueMed.time ?: "Scheduled"}"
            medTimeChip?.visibility = View.VISIBLE
            medTimeText?.text = "Upcoming"
        } else {
            medInfo?.text = "No upcoming medications"
            medTimeChip?.visibility = View.GONE
        }
    }

    private fun addTaskItem(name: String, time: String, iconRes: Int, isDone: Boolean) {
        val tasksList = findViewById<LinearLayout>(R.id.tasksList) ?: return
        val itemView = LayoutInflater.from(this).inflate(R.layout.item_dashboard_task, tasksList, false)

        val taskName = itemView.findViewById<TextView>(R.id.taskName)
        val taskTime = itemView.findViewById<TextView>(R.id.taskTime)
        val taskIcon = itemView.findViewById<ImageView>(R.id.taskIcon)
        val taskRoot = itemView.findViewById<View>(R.id.taskRoot)

        taskName.text = name
        taskTime.text = time
        taskIcon.setImageResource(iconRes)

        if (isDone) {
            taskRoot.setBackgroundResource(R.drawable.bg_task_completed)
            taskIcon.setColorFilter(android.graphics.Color.parseColor("#22C55E"))
            taskTime.setTextColor(android.graphics.Color.parseColor("#22C55E"))
            taskIcon.setImageResource(R.drawable.ic_check_circle_outline)
        } else {
            taskRoot.setBackgroundResource(R.drawable.bg_task_upcoming)
            taskIcon.setColorFilter(android.graphics.Color.parseColor("#F59E0B"))
            taskTime.setTextColor(android.graphics.Color.parseColor("#F59E0B"))
        }

        taskRoot.setOnClickListener {
            if (!isDone) {
                showCompletionDialog(name)
            }
        }

        tasksList.addView(itemView)
    }

    private fun updateProgressText(done: Int, total: Int) {
        val taskProgress = findViewById<TextView>(R.id.taskProgress)
        taskProgress?.text = "$done/$total Done"
    }

    private fun showCompletionDialog(taskName: String) {
        AlertDialog.Builder(this)
            .setTitle("Task Completion")
            .setMessage("Have you completed your $taskName?")
            .setPositiveButton("Yes") { _, _ ->
                saveTaskCompletion(taskName)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun saveTaskCompletion(taskLabel: String) {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        val today = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date())
        val request = UpdateTaskStatusRequest(userId, taskLabel, today, true)

        RetrofitClient.instance.updateTaskStatus(request).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@MainActivity, "Great job! Task marked as completed.", Toast.LENGTH_SHORT).show()
                    fetchTodayTasks()
                }
            }
            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Failed to save status", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
