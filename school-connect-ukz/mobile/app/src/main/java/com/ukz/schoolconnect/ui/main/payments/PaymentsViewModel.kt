package com.ukz.schoolconnect.ui.main.payments

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ukz.schoolconnect.data.model.PaymentsResponse
import com.ukz.schoolconnect.data.repository.SchoolRepository
import com.ukz.schoolconnect.util.ApiResult
import kotlinx.coroutines.launch
import okhttp3.ResponseBody

class PaymentsViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _payments = MutableLiveData<ApiResult<PaymentsResponse>>()
    val payments: LiveData<ApiResult<PaymentsResponse>> = _payments

    private val _receipt = MutableLiveData<ApiResult<ResponseBody>>()
    val receipt: LiveData<ApiResult<ResponseBody>> = _receipt

    fun load(studentId: Int) {
        viewModelScope.launch {
            _payments.value = repository.getPayments(studentId)
        }
    }

    fun downloadReceipt(paymentId: Int) {
        viewModelScope.launch {
            _receipt.value = repository.downloadReceipt(paymentId)
        }
    }
}
