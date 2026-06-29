package com.ukz.schoolconnect.ui.main.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.ukz.schoolconnect.R
import com.ukz.schoolconnect.data.model.StudentDashboard
import com.ukz.schoolconnect.databinding.FragmentDashboardBinding
import com.ukz.schoolconnect.ui.common.GradeAdapter
import com.ukz.schoolconnect.util.ApiResult
import com.ukz.schoolconnect.util.appSession
import com.ukz.schoolconnect.util.viewModelFactory

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels { viewModelFactory() }
    private val gradeAdapter = GradeAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerLastGrades.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerLastGrades.adapter = gradeAdapter

        binding.swipeRefresh.setOnRefreshListener { loadData() }

        viewModel.dashboard.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is ApiResult.Success -> renderDashboard(result.data)
                is ApiResult.Error -> {
                    android.widget.Toast.makeText(requireContext(), result.message, android.widget.Toast.LENGTH_LONG).show()
                }
                null -> Unit
            }
        }

        loadData()
    }

    override fun onResume() {
        super.onResume()
        // Recharge si l'élève sélectionné a changé entre-temps (changement d'enfant)
        loadData()
    }

    private fun loadData() {
        val student = appSession().selectedStudent() ?: return
        viewModel.load(student.id)
    }

    private fun renderDashboard(data: StudentDashboard) {
        binding.textName.text = data.fullName
        binding.textClassroom.text = data.classroom ?: "Classe non définie"
        binding.textAverageValue.text = data.general_average

        binding.textRankValue.text = if (data.rank != null && data.classmates_count != null) {
            "${data.rank}${if (data.rank == 1) "er" else "e"} / ${data.classmates_count}"
        } else {
            "—"
        }

        binding.textBalanceValue.text = "%.0f FCFA".format(data.remaining_balance)

        Glide.with(this)
            .load(data.photo_url)
            .placeholder(R.drawable.ic_child_placeholder)
            .error(R.drawable.ic_child_placeholder)
            .circleCrop()
            .into(binding.imagePhoto)

        gradeAdapter.submitList(data.last_grades)
        binding.textEmptyGrades.visibility = if (data.last_grades.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerLastGrades.visibility = if (data.last_grades.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
