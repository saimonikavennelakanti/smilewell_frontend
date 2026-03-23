package com.simats.smilewell.api

import com.google.gson.annotations.SerializedName

data class Medication(
    val id: Int? = null,
    @SerializedName("medication_name")
    val medication_name: String,
    val dosage: String?,
    val frequency: String?,
    val time: String?,
    val start_date: String?,
    val end_date: String? = null,
    val instructions: String? = null
)

data class AddMedicationRequest(
    val user_id: Int,
    @SerializedName("medication_name")
    val medication_name: String,
    val dosage: String?,
    val frequency: String?,
    val time: String?,
    val start_date: String?,
    val end_date: String?,
    val instructions: String? = null
)
