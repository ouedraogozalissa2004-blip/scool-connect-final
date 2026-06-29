package com.ukz.schoolconnect.ui.main.announcements

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.ukz.schoolconnect.data.model.Announcement
import com.ukz.schoolconnect.databinding.FragmentAnnouncementsBinding
import com.ukz.schoolconnect.util.ApiResult
import com.ukz.schoolconnect.util.appSession
import com.ukz.schoolconnect.util.viewModelFactory

class AnnouncementsFragment : Fragment() {

    private var _binding: FragmentAnnouncementsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AnnouncementsViewModel by viewModels { viewModelFactory() }
    private val announcementsAdapter = AnnouncementsAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnnouncementsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerAnnouncements.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerAnnouncements.adapter = announcementsAdapter

        binding.swipeRefresh.setOnRefreshListener { loadData() }

        viewModel.announcements.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is ApiResult.Success -> renderAnnouncements(result.data)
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

    private fun renderAnnouncements(data: List<Announcement>) {
        announcementsAdapter.submitList(data)
        binding.textEmptyState.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerAnnouncements.visibility = if (data.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
