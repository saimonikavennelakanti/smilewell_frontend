package com.simats.smilewell

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.smilewell.api.ClinicVisit

class ClinicVisitAdapter(
    private var visits: List<ClinicVisit>,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<ClinicVisitAdapter.ClinicVisitViewHolder>() {

    class ClinicVisitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDoctorName: TextView = view.findViewById(R.id.tvDoctorName)
        val tvClinicHospital: TextView = view.findViewById(R.id.tvClinicHospital)
        val tvVisitDate: TextView = view.findViewById(R.id.tvVisitDate)
        val tvVisitTime: TextView = view.findViewById(R.id.tvVisitTime)
        val tvNotes: TextView = view.findViewById(R.id.tvNotes)
        val ivDelete: ImageView = view.findViewById(R.id.ivDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClinicVisitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_clinic_visit, parent, false)
        return ClinicVisitViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClinicVisitViewHolder, position: Int) {
        val visit = visits[position]
        holder.tvDoctorName.text = visit.doctor_name
        holder.tvClinicHospital.text = visit.clinic_hospital ?: ""
        holder.tvVisitDate.text = visit.date ?: ""
        holder.tvVisitTime.text = visit.time ?: ""
        
        if (!visit.notes.isNullOrEmpty()) {
            holder.tvNotes.text = visit.notes
            holder.tvNotes.visibility = View.VISIBLE
        } else {
            holder.tvNotes.visibility = View.GONE
        }

        holder.ivDelete.setOnClickListener {
            visit.id?.let { id -> onDeleteClick(id) }
        }
    }

    override fun getItemCount() = visits.size

    fun updateData(newVisits: List<ClinicVisit>) {
        visits = newVisits
        notifyDataSetChanged()
    }
}
