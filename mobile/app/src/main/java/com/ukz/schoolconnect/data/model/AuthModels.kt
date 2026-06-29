package com.ukz.schoolconnect.data.model

data class LoginRequest(val email: String, val password: String)

data class LoginResponse(
    val token: String,
    val user: User,
    val children: List<Student>
)

data class MeResponse(val user: User, val children: List<Student>)

data class ChangePasswordRequest(
    val current_password: String,
    val password: String,
    val password_confirmation: String
)

data class MessageResponse(val message: String)

data class ApiErrorResponse(
    val message: String?,
    val errors: Map<String, List<String>>?
)
