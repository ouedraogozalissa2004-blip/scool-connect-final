package com.ukz.schoolconnect.ui.main.announcements

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ukz.schoolconnect.data.model.Announcement
import com.ukz.schoolconnect.data.repository.SchoolRepository
import com.ukz.schoolconnect.util.ApiResult
import kotlinx.coroutines.launch

class AnnouncementsViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _announcements = MutableLiveData<ApiResult<List<Announcement>>>()
    val announcements: LiveData<ApiResult<List<Announcement>>> = _announcements

    fun load(studentId: Int) {
        viewModelScope.launch {
            _announcements.value = repository.getAnnouncements(studentId)
        }
    }
}
