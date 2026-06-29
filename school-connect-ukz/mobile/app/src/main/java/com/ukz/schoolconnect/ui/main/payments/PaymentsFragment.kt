package com.ukz.schoolconnect.ui.main.payments

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.ukz.schoolconnect.data.model.Payment
import com.ukz.schoolconnect.data.model.PaymentsResponse
import com.ukz.schoolconnect.databinding.FragmentPaymentsBinding
import com.ukz.schoolconnect.util.ApiResult
import com.ukz.schoolconnect.util.appSession
import com.ukz.schoolconnect.util.viewModelFactory
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream

class PaymentsFragment : Fragment() {

    private var _binding: FragmentPaymentsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PaymentsViewModel by viewModels { viewModelFactory() }
    private lateinit var paymentsAdapter: PaymentsAdapter

    private var pendingPayment: Payment? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaymentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        paymentsAdapter = PaymentsAdapter { payment ->
            pendingPayment = payment
            viewModel.downloadReceipt(payment.id)
        }
        binding.recyclerPayments.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerPayments.adapter = paymentsAdapter

        binding.swipeRefresh.setOnRefreshListener { loadData() }

        viewModel.payments.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is ApiResult.Success -> renderPayments(result.data)
                is ApiResult.Error -> Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show()
                null -> Unit
            }
        }

        viewModel.receipt.observe(viewLifecycleOwner) { result ->
            when (result) {
                is ApiResult.Success -> saveAndOpenReceipt(result.data)
                is ApiResult.Error -> Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show()
                null -> Unit
            }
        }

        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        val student = appSession().selectedStudent() ?: return
        viewModel.load(student.id)
    }

    private fun renderPayments(data: PaymentsResponse) {
        binding.textTuitionFee.text = "%.0f FCFA".format(data.tuition_fee)
        binding.textTotalPaid.text = "%.0f FCFA".format(data.total_paid)
        binding.textRemaining.text = "%.0f FCFA".format(data.remaining_balance)

        paymentsAdapter.submitList(data.payments)
        val isEmpty = data.payments.isEmpty()
        binding.textEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerPayments.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    /**
     * Enregistre le PDF reçu dans le stockage privé de l'app (dossier
     * "receipts/") puis l'ouvre avec une application de lecture de PDF via
     * un FileProvider (nécessaire depuis Android 7+ pour partager un fichier
     * privé avec une autre application).
     */
    private fun saveAndOpenReceipt(body: ResponseBody) {
        val payment = pendingPayment
        try {
            val receiptsDir = File(requireContext().getExternalFilesDir(null), "receipts").apply { mkdirs() }
            val filename = "recu-${payment?.reference ?: payment?.id ?: System.currentTimeMillis()}.pdf"
            val file = File(receiptsDir, filename)

            FileOutputStream(file).use { output ->
                body.byteStream().use { input -> input.copyTo(output) }
            }

            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            Toast.makeText(requireContext(), "Reçu téléchargé.", Toast.LENGTH_SHORT).show()

            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(
                    requireContext(),
                    "Reçu enregistré, mais aucune application n'est installée pour l'ouvrir.",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Impossible d'enregistrer le reçu.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
