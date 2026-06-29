package com.ukz.schoolconnect.data.model

data class Announcement(
    val id: Int,
    val title: String,
    val content: String,
    val type: String,
    val classroom: String?,
    val published_at: String?
)
