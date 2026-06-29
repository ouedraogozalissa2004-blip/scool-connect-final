package com.ukz.schoolconnect.ui.main.grades

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ukz.schoolconnect.data.model.GradesResponse
import com.ukz.schoolconnect.data.repository.SchoolRepository
import com.ukz.schoolconnect.util.ApiResult
import kotlinx.coroutines.launch

class GradesViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _grades = MutableLiveData<ApiResult<GradesResponse>>()
    val grades: LiveData<ApiResult<GradesResponse>> = _grades

    /**
     * Charge les notes de l'élève. Sans paramètre "quarter", l'API renvoie
     * les 3 trimestres en une seule fois (ce qu'on utilise ici pour
     * alimenter les 3 onglets sans refaire un appel réseau à chaque clic).
     */
    fun load(studentId: Int) {
        viewModelScope.launch {
            _grades.value = repository.getGrades(studentId)
        }
    }
}
