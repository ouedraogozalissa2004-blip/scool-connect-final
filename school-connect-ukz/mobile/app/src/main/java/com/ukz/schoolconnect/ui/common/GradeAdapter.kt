package com.ukz.schoolconnect.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ukz.schoolconnect.data.model.Grade
import com.ukz.schoolconnect.databinding.ItemGradeBinding

class GradeAdapter(private var grades: List<Grade> = emptyList()) :
    RecyclerView.Adapter<GradeAdapter.GradeViewHolder>() {

    inner class GradeViewHolder(val binding: ItemGradeBinding) : RecyclerView.ViewHolder(binding.root)

    fun submitList(newGrades: List<Grade>) {
        grades = newGrades
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): GradeViewHolder {
        val binding = ItemGradeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GradeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GradeViewHolder, position: Int) {
        val grade = grades[position]
        holder.binding.textSubject.text = grade.subject ?: "Matière"
        holder.binding.textScore.text = "%.2f / 10".format(grade.score)
        holder.binding.textDate.text = grade.date ?: ""
    }

    override fun getItemCount(): Int = grades.size
}
