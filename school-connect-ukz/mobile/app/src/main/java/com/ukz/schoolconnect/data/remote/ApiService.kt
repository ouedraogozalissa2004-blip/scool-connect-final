package com.ukz.schoolconnect.data.remote

import com.ukz.schoolconnect.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("logout")
    suspend fun logout(): Response<MessageResponse>

    @GET("me")
    suspend fun me(): Response<MeResponse>

    @PUT("password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<MessageResponse>

    @GET("students")
    suspend fun getChildren(): Response<List<Student>>

    @GET("students/{id}")
    suspend fun getStudentDashboard(@Path("id") studentId: Int): Response<StudentDashboard>

    @GET("students/{id}/subjects")
    suspend fun getSubjects(@Path("id") studentId: Int): Response<List<Subject>>

    @GET("students/{id}/grades")
    suspend fun getGrades(
        @Path("id") studentId: Int,
        @Query("quarter") quarter: Int? = null
    ): Response<GradesResponse>

    @GET("students/{id}/payments")
    suspend fun getPayments(@Path("id") studentId: Int): Response<PaymentsResponse>

    @GET("students/{id}/absences")
    suspend fun getAbsences(@Path("id") studentId: Int): Response<AbsencesResponse>

    @GET("students/{id}/announcements")
    suspend fun getAnnouncements(@Path("id") studentId: Int): Response<List<Announcement>>

    @Streaming
    @GET("payments/{id}/receipt")
    suspend fun downloadReceipt(@Path("id") paymentId: Int): Response<okhttp3.ResponseBody>
}
