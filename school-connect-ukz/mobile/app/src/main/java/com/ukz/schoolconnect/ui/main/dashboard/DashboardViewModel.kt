package com.ukz.schoolconnect.ui.main.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ukz.schoolconnect.data.model.StudentDashboard
import com.ukz.schoolconnect.data.repository.SchoolRepository
import com.ukz.schoolconnect.util.ApiResult
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _dashboard = MutableLiveData<ApiResult<StudentDashboard>>()
    val dashboard: LiveData<ApiResult<StudentDashboard>> = _dashboard

    fun load(studentId: Int) {
        viewModelScope.launch {
            _dashboard.value = repository.getStudentDashboard(studentId)
        }
    }
}
