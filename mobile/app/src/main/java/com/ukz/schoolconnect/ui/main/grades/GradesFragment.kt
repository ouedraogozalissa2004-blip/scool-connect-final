package com.ukz.schoolconnect.ui.main.grades

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.ukz.schoolconnect.data.model.GradesResponse
import com.ukz.schoolconnect.databinding.FragmentGradesBinding
import com.ukz.schoolconnect.ui.common.GradeAdapter
import com.ukz.schoolconnect.util.ApiResult
import com.ukz.schoolconnect.util.appSession
import com.ukz.schoolconnect.util.viewModelFactory

class GradesFragment : Fragment() {

    private var _binding: FragmentGradesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: GradesViewModel by viewModels { viewModelFactory() }
    private val gradeAdapter = GradeAdapter()

    private var currentData: GradesResponse? = null
    private var selectedQuarter = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGradesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerGrades.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerGrades.adapter = gradeAdapter

        binding.tabQuarters.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                selectedQuarter = tab.position + 1
                renderQuarter()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        binding.swipeRefresh.setOnRefreshListener { loadData() }

        viewModel.grades.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is ApiResult.Success -> {
                    currentData = result.data
                    renderQuarter()
                }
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

    private fun renderQuarter() {
        val quarterData = currentData?.quarters?.get(selectedQuarter.toString()) ?: return

        binding.textQuarterAverageValue.text = quarterData.average?.let { "%.2f / 10".format(it) } ?: "—"

        gradeAdapter.submitList(quarterData.grades)
        val isEmpty = quarterData.grades.isEmpty()
        binding.textEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerGrades.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
