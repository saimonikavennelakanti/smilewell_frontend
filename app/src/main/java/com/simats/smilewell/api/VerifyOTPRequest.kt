package com.simats.smilewell.api

data class VerifyOTPRequest(
    val email: String,
    val otp: String
)
