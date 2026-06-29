package com.ukz.schoolconnect.ui.main.absences

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ukz.schoolconnect.R
import com.ukz.schoolconnect.data.model.Absence
import com.ukz.schoolconnect.databinding.ItemAbsenceBinding

class AbsencesAdapter(private var absences: List<Absence> = emptyList()) :
    RecyclerView.Adapter<AbsencesAdapter.AbsenceViewHolder>() {

    inner class AbsenceViewHolder(val binding: ItemAbsenceBinding) : RecyclerView.ViewHolder(binding.root)

    fun submitList(newAbsences: List<Absence>) {
        absences = newAbsences
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): AbsenceViewHolder {
        val binding = ItemAbsenceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AbsenceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AbsenceViewHolder, position: Int) {
        val absence = absences[position]
        holder.binding.textDate.text = absence.date
        holder.binding.textReason.text = absence.reason ?: "Motif non précisé"

        if (absence.justified) {
            holder.binding.textBadge.text = holder.binding.root.context.getString(R.string.justified)
            holder.binding.textBadge.setBackgroundResource(R.drawable.bg_badge_justified)
            holder.binding.textBadge.setTextColor(holder.binding.root.context.getColor(R.color.success))
        } else {
            holder.binding.textBadge.text = holder.binding.root.context.getString(R.string.unjustified)
            holder.binding.textBadge.setBackgroundResource(R.drawable.bg_badge_unjustified)
            holder.binding.textBadge.setTextColor(holder.binding.root.context.getColor(R.color.danger))
        }
    }

    override fun getItemCount(): Int = absences.size
}
