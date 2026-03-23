package com.simats.smilewell.api

data class RegisterResponse(
    val message: String?,
    val error: String?,
    val user_id: Int?,
    val full_name: String?
)
