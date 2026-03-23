package com.simats.smilewell.api

data class ClinicVisit(
    val id: Int? = null,
    val doctor_name: String,
    val clinic_hospital: String?,
    val date: String?,
    val time: String?,
    val notes: String?,
    val status: String?
)

data class AddClinicVisitRequest(
    val user_id: Int,
    val doctor_name: String,
    val clinic_hospital: String?,
    val date: String?,
    val time: String?,
    val notes: String?
)

data class UpdateVisitStatusRequest(
    val visit_id: Int,
    val status: String
)
