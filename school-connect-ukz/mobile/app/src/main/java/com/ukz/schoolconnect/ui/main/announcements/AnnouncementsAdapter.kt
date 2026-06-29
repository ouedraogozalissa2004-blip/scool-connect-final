package com.ukz.schoolconnect.ui.main.announcements

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ukz.schoolconnect.data.model.Announcement
import com.ukz.schoolconnect.databinding.ItemAnnouncementBinding

class AnnouncementsAdapter(private var announcements: List<Announcement> = emptyList()) :
    RecyclerView.Adapter<AnnouncementsAdapter.AnnouncementViewHolder>() {

    inner class AnnouncementViewHolder(val binding: ItemAnnouncementBinding) : RecyclerView.ViewHolder(binding.root)

    fun submitList(newAnnouncements: List<Announcement>) {
        announcements = newAnnouncements
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): AnnouncementViewHolder {
        val binding = ItemAnnouncementBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AnnouncementViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AnnouncementViewHolder, position: Int) {
        val announcement = announcements[position]
        holder.binding.textTitle.text = announcement.title
        holder.binding.textContent.text = announcement.content
        holder.binding.textDate.text = announcement.published_at ?: ""
        holder.binding.textType.text = typeLabel(announcement.type)
    }

    private fun typeLabel(type: String): String = when (type) {
        "examen" -> "Examen"
        "reunion" -> "Réunion"
        "paiement" -> "Paiement"
        else -> "Annonce"
    }

    override fun getItemCount(): Int = announcements.size
}
