package com.ukz.schoolconnect.data.model

data class Student(
    val id: Int,
    val first_name: String,
    val last_name: String,
    val classroom: String?,
    val photo_url: String?
) {
    val fullName: String get() = "$first_name $last_name"
}
