package com.ukz.schoolconnect.data.model

data class Grade(
    val id: Int,
    val subject: String?,
    val score: Double,
    val quarter: Int,
    val date: String?
)
