package com.ukz.schoolconnect.data.remote

import com.ukz.schoolconnect.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Ajoute automatiquement l'en-tête "Authorization: Bearer {token}" à chaque
 * requête sortante dès qu'un token Sanctum est enregistré en session.
 */
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sessionManager.token

        val request = if (!token.isNullOrEmpty()) {
            original.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Accept", "application/json")
                .build()
        } else {
            original.newBuilder()
                .addHeader("Accept", "application/json")
                .build()
        }

        return chain.proceed(request)
    }
}
