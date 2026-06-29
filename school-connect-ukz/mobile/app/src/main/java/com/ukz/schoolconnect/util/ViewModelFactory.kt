package com.ukz.schoolconnect.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ukz.schoolconnect.data.repository.SchoolRepository
import com.ukz.schoolconnect.ui.login.LoginViewModel
import com.ukz.schoolconnect.ui.main.absences.AbsencesViewModel
import com.ukz.schoolconnect.ui.main.announcements.AnnouncementsViewModel
import com.ukz.schoolconnect.ui.main.dashboard.DashboardViewModel
import com.ukz.schoolconnect.ui.main.grades.GradesViewModel
import com.ukz.schoolconnect.ui.main.payments.PaymentsViewModel
import com.ukz.schoolconnect.ui.settings.SettingsViewModel

/**
 * Une seule fabrique pour tous les ViewModels de l'application : chacun ne
 * dépend que du [SchoolRepository], donc pas besoin d'une fabrique dédiée
 * par écran.
 */
class ViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when (modelClass) {
            LoginViewModel::class.java -> LoginViewModel(repository) as T
            DashboardViewModel::class.java -> DashboardViewModel(repository) as T
            GradesViewModel::class.java -> GradesViewModel(repository) as T
            PaymentsViewModel::class.java -> PaymentsViewModel(repository) as T
            AbsencesViewModel::class.java -> AbsencesViewModel(repository) as T
            AnnouncementsViewModel::class.java -> AnnouncementsViewModel(repository) as T
            SettingsViewModel::class.java -> SettingsViewModel(repository) as T
            else -> throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
        }
    }
}
