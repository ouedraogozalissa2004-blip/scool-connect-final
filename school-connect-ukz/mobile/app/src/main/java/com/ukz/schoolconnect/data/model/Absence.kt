package com.ukz.schoolconnect.data.model

data class Absence(
    val id: Int,
    val date: String,
    val reason: String?,
    val justified: Boolean
)

data class AbsencesResponse(
    val count: Int,
    val absences: List<Absence>
)
