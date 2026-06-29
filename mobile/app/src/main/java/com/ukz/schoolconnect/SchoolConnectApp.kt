package com.ukz.schoolconnect

import android.app.Application
import com.ukz.schoolconnect.data.local.SessionManager
import com.ukz.schoolconnect.data.remote.RetrofitClient
import com.ukz.schoolconnect.data.repository.SchoolRepository

/**
 * Classe Application : crée une fois pour toute la durée de vie de l'app
 * le gestionnaire de session, le client Retrofit et le repository, afin que
 * chaque écran réutilise les mêmes instances au lieu d'en recréer.
 */
class SchoolConnectApp : Application() {

    lateinit var sessionManager: SessionManager
    lateinit var repository: SchoolRepository

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
        val apiService = RetrofitClient.create(sessionManager)
        repository = SchoolRepository(apiService, sessionManager)
    }
}
