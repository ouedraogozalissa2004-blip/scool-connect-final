package com.ukz.schoolconnect.ui.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ukz.schoolconnect.data.model.MessageResponse
import com.ukz.schoolconnect.data.repository.SchoolRepository
import com.ukz.schoolconnect.util.ApiResult
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _passwordResult = MutableLiveData<ApiResult<MessageResponse>>()
    val passwordResult: LiveData<ApiResult<MessageResponse>> = _passwordResult

    private val _logoutResult = MutableLiveData<ApiResult<MessageResponse>>()
    val logoutResult: LiveData<ApiResult<MessageResponse>> = _logoutResult

    fun changePassword(current: String, new: String, confirmation: String) {
        if (new != confirmation) {
            _passwordResult.value = ApiResult.Error("La confirmation ne correspond pas au nouveau mot de passe.")
            return
        }
        if (new.length < 6) {
            _passwordResult.value = ApiResult.Error("Le nouveau mot de passe doit contenir au moins 6 caractères.")
            return
        }

        viewModelScope.launch {
            _passwordResult.value = repository.changePassword(current, new, confirmation)
        }
    }

    fun logout() {
        viewModelScope.launch {
            _logoutResult.value = repository.logout()
        }
    }
}
