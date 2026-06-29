package com.ukz.schoolconnect.data.model

data class Payment(
    val id: Int,
    val reference: String?,
    val amount_paid: Double,
    val payment_date: String?,
    val receipt_url: String
)

data class PaymentsResponse(
    val tuition_fee: Double,
    val total_paid: Double,
    val remaining_balance: Double,
    val payments: List<Payment>
)
