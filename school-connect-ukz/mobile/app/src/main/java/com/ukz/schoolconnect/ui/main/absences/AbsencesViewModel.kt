package com.ukz.schoolconnect.ui.main.absences

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ukz.schoolconnect.data.model.AbsencesResponse
import com.ukz.schoolconnect.data.repository.SchoolRepository
import com.ukz.schoolconnect.util.ApiResult
import kotlinx.coroutines.launch

class AbsencesViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _absences = MutableLiveData<ApiResult<AbsencesResponse>>()
    val absences: LiveData<ApiResult<AbsencesResponse>> = _absences

    fun load(studentId: Int) {
        viewModelScope.launch {
            _absences.value = repository.getAbsences(studentId)
        }
    }
}
