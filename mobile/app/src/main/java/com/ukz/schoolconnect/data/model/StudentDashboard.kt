package com.ukz.schoolconnect.data.model

data class StudentDashboard(
    val id: Int,
    val first_name: String,
    val last_name: String,
    val classroom: String?,
    val photo_url: String?,
    val general_average: String,
    val rank: Int?,
    val classmates_count: Int?,
    val remaining_balance: Double,
    val last_grades: List<Grade>
) {
    val fullName: String get() = "$first_name $last_name"
}
