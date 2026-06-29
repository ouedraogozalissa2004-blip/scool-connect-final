package com.ukz.schoolconnect.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ukz.schoolconnect.data.model.LoginResponse
import com.ukz.schoolconnect.data.repository.SchoolRepository
import com.ukz.schoolconnect.util.ApiResult
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _loginResult = MutableLiveData<ApiResult<LoginResponse>>()
    val loginResult: LiveData<ApiResult<LoginResponse>> = _loginResult

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginResult.value = ApiResult.Error("Veuillez renseigner votre e-mail et votre mot de passe.")
            return
        }

        viewModelScope.launch {
            _loading.value = true
            _loginResult.value = repository.login(email.trim(), password)
            _loading.value = false
        }
    }
}
