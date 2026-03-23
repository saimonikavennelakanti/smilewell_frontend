package com.simats.smilewell

data class Question(
    val id: Int,
    val text: String,
    val options: List<String> = listOf("Yes", "No", "Sometimes")
)
