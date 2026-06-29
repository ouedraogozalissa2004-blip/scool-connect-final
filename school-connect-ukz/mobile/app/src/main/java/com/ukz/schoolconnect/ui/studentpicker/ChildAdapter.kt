package com.ukz.schoolconnect.ui.studentpicker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ukz.schoolconnect.data.model.Student
import com.ukz.schoolconnect.databinding.ItemChildBinding

class ChildAdapter(
    private val children: List<Student>,
    private val onClick: (Student) -> Unit
) : RecyclerView.Adapter<ChildAdapter.ChildViewHolder>() {

    inner class ChildViewHolder(val binding: ItemChildBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): ChildViewHolder {
        val binding = ItemChildBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChildViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChildViewHolder, position: Int) {
        val student = children[position]
        holder.binding.textName.text = student.fullName
        holder.binding.textClassroom.text = student.classroom ?: "Classe non définie"

        Glide.with(holder.binding.imagePhoto.context)
            .load(student.photo_url)
            .placeholder(com.ukz.schoolconnect.R.drawable.ic_child_placeholder)
            .error(com.ukz.schoolconnect.R.drawable.ic_child_placeholder)
            .circleCrop()
            .into(holder.binding.imagePhoto)

        holder.binding.root.setOnClickListener { onClick(student) }
    }

    override fun getItemCount(): Int = children.size
}
