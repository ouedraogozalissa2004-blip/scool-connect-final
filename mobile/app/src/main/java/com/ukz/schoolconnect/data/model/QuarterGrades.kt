package com.ukz.schoolconnect.data.model

data class QuarterGrades(
    val quarter: Int,
    val average: Double?,
    val grades: List<Grade>
)

data class GradesResponse(
    val general_average: String,
    val quarters: Map<String, QuarterGrades>
)
