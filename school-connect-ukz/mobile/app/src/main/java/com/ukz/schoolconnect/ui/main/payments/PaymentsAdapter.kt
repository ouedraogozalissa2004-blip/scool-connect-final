package com.ukz.schoolconnect.ui.main.payments

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ukz.schoolconnect.data.model.Payment
import com.ukz.schoolconnect.databinding.ItemPaymentBinding

class PaymentsAdapter(
    private var payments: List<Payment> = emptyList(),
    private val onDownloadClick: (Payment) -> Unit
) : RecyclerView.Adapter<PaymentsAdapter.PaymentViewHolder>() {

    inner class PaymentViewHolder(val binding: ItemPaymentBinding) : RecyclerView.ViewHolder(binding.root)

    fun submitList(newPayments: List<Payment>) {
        payments = newPayments
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): PaymentViewHolder {
        val binding = ItemPaymentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PaymentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        val payment = payments[position]
        holder.binding.textAmount.text = "%.0f FCFA".format(payment.amount_paid)
        holder.binding.textDate.text = payment.payment_date ?: ""
        holder.binding.textReference.text = payment.reference ?: "Réf. N° ${payment.id}"
        holder.binding.buttonDownload.setOnClickListener { onDownloadClick(payment) }
    }

    override fun getItemCount(): Int = payments.size
}
