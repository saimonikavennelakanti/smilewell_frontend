package com.simats.smilewell.api

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {
    @Multipart
    @POST("upload-photo")
    fun uploadPhoto(
        @Part file: MultipartBody.Part,
        @Part("user_id") userId: RequestBody
    ): Call<AnalysisResponse>

    @POST("voice-assistant")
    fun voiceAssistant(@Body request: VoiceAssistantRequest): Call<VoiceAssistantResponse>

    @POST("register")
    fun registerUser(@Body request: RegisterRequest): Call<RegisterResponse>

    @POST("verify-otp")
    fun verifyOtp(@Body request: VerifyOTPRequest): Call<RegisterResponse>

    @POST("resend-otp")
    fun resendOtp(@Body request: Map<String, String>): Call<RegisterResponse>

    @POST("login")
    fun login(@Body request: LoginRequest): Call<RegisterResponse>

    @POST("forgot-password")
    fun forgotPassword(@Body request: Map<String, String>): Call<RegisterResponse>

    @POST("verify-email")
    fun verifyEmail(@Body request: Map<String, String>): Call<RegisterResponse>

    @POST("reset-password")
    fun resetPassword(@Body request: Map<String, String>): Call<RegisterResponse>

    @POST("add-medication")
    fun addMedication(@Body request: AddMedicationRequest): Call<RegisterResponse>

    @GET("get-medications/{user_id}")
    fun getMedications(@Path("user_id") userId: Int): Call<List<Medication>>

    @DELETE("delete-medication/{med_id}")
    fun deleteMedication(@Path("med_id") medId: Int): Call<RegisterResponse>

    @POST("add-clinic-visit")
    fun addClinicVisit(@Body request: AddClinicVisitRequest): Call<RegisterResponse>

    @GET("get-clinic-visits/{user_id}")
    fun getClinicVisits(@Path("user_id") userId: Int): Call<List<ClinicVisit>>

    @POST("update-clinic-visit-status")
    fun updateClinicVisitStatus(@Body request: UpdateVisitStatusRequest): Call<RegisterResponse>

    @DELETE("delete-clinic-visit/{visit_id}")
    fun deleteClinicVisit(@Path("visit_id") visitId: Int): Call<RegisterResponse>

    @GET("get-profile/{user_id}")
    fun getProfile(@Path("user_id") userId: Int): Call<ProfileResponse>

    @POST("update-profile")
    fun updateProfile(@Body request: UpdateProfileRequest): Call<RegisterResponse>

    @Multipart
    @POST("upload-profile-image")
    fun uploadProfileImage(
        @Part file: MultipartBody.Part,
        @Part("user_id") userId: RequestBody
    ): Call<ProfileImageResponse>

    @POST("submit-assessment")
    fun submitAssessment(@Body request: AssessmentSubmissionRequest): Call<AssessmentSubmissionResponse>

    @GET("get-latest-assessment/{user_id}")
    fun getLatestAssessment(@Path("user_id") userId: Int): Call<LatestAssessmentResponse>

    @GET("get-assessment-history/{user_id}")
    fun getAssessmentHistory(@Path("user_id") userId: Int): Call<List<AssessmentHistoryItem>>

    @GET("get-scan-history/{user_id}")
    fun getScanHistory(@Path("user_id") userId: Int): Call<List<ScanHistoryItem>>

    @POST("add-emergency-contact")
    fun add_emergency_contact(@Body request: AddContactRequest): Call<RegisterResponse>

    @GET("get-emergency-contacts/{user_id}")
    fun getEmergencyContacts(@Path("user_id") userId: Int): Call<List<EmergencyContact>>

    @DELETE("delete-emergency-contact/{contact_id}")
    fun deleteEmergencyContact(@Path("contact_id") contactId: Int): Call<RegisterResponse>
    
    @POST("update-task-status")
    fun updateTaskStatus(@Body request: UpdateTaskStatusRequest): Call<RegisterResponse>

    @GET("get-task-status/{user_id}/{date}")
    fun getTaskStatus(
        @Path("user_id") userId: Int,
        @Path("date", encoded = true) date: String
    ): Call<Map<String, Boolean>>

    @GET("get-notifications/{user_id}")
    fun getNotifications(@Path("user_id") userId: Int): Call<List<Notification>>

    @POST("check-and-notify")
    fun checkAndNotify(@Body request: Map<String, Int>): Call<RegisterResponse>

    @POST("mark-notifications-read")
    fun markNotificationsRead(@Body request: Map<String, Int>): Call<RegisterResponse>
}

data class UpdateProfileRequest(
    val user_id: Int,
    val full_name: String,
    val phone_number: String
)

data class ScanHistoryItem(
    val id: Int,
    val status: String,
    val problem_detected: String?,
    val severity: String?,
    val confidence_percentage: String?,
    val risk_level: String?,
    val recommendation: String?,
    val visit_dentist: String?,
    val image_url: String?,
    val created_at: String?
)

data class Notification(
    val id: Int,
    val title: String,
    val message: String,
    val type: String,
    val is_read: Boolean,
    val created_at: String
)

data class EmergencyContact(
    val id: Int,
    val full_name: String,
    val phone_number: String,
    val relationship: String?
)

data class AddContactRequest(
    val user_id: Int,
    val full_name: String,
    val phone_number: String,
    val relationship: String?
)

data class ProfileResponse(
    val full_name: String?,
    val email: String?,
    val phone_number: String?,
    val profile_image: String?
)

data class ProfileImageResponse(
    val message: String?,
    val profile_image: String?,
    val error: String?
)

data class AssessmentAnswer(
    val question_id: Int,
    val choice: String
)

data class AssessmentSubmissionRequest(
    val user_id: Int,
    val answers: List<AssessmentAnswer>,
    val date: String,
    val time: String
)

data class AssessmentSubmissionResponse(
    val message: String?,
    val oral_score: Int?,
    val mental_score: Int?,
    val result_id: Int?,
    val error: String?
)

data class LatestAssessmentResponse(
    val oral_score: Int,
    val mental_score: Int
)

data class AssessmentHistoryItem(
    val id: Int,
    val oral_score: Int,
    val mental_score: Int,
    val created_at: String?,
    val date: String?,
    val time: String?
)


data class UpdateTaskStatusRequest(
    val user_id: Int,
    val task_label: String,
    val task_date: String,
    val is_completed: Boolean
)

data class VoiceAssistantRequest(
    val query: String,
    val user_id: Int? = null
)

data class VoiceAssistantResponse(
    val response: String
)

data class DentalAnalysis(
    val status: String,
    val problem_detected: String,
    val severity: String,
    val confidence_percentage: String,
    val risk_level: String,
    val recommendation: String,
    val visit_dentist: String,
    val note: String
)

data class AnalysisResponse(
    val message: String,
    val analysis: DentalAnalysis,
    val image_url: String?
)
