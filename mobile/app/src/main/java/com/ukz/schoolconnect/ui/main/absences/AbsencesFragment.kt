package com.ukz.schoolconnect.ui.main.absences

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.ukz.schoolconnect.data.model.AbsencesResponse
import com.ukz.schoolconnect.databinding.FragmentAbsencesBinding
import com.ukz.schoolconnect.util.ApiResult
import com.ukz.schoolconnect.util.appSession
import com.ukz.schoolconnect.util.viewModelFactory

class AbsencesFragment : Fragment() {

    private var _binding: FragmentAbsencesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AbsencesViewModel by viewModels { viewModelFactory() }
    private val absencesAdapter = AbsencesAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAbsencesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerAbsences.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerAbsences.adapter = absencesAdapter

        binding.swipeRefresh.setOnRefreshListener { loadData() }

        viewModel.absences.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is ApiResult.Success -> renderAbsences(result.data)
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

    private fun renderAbsences(data: AbsencesResponse) {
        binding.textCountValue.text = data.count.toString()
        absencesAdapter.submitList(data.absences)

        val isEmpty = data.absences.isEmpty()
        binding.textEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerAbsences.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
