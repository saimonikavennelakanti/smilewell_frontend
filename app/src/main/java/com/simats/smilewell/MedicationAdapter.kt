package com.simats.smilewell

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.smilewell.api.Medication

class MedicationAdapter(
    private var medications: List<Medication>,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<MedicationAdapter.MedicationViewHolder>() {

    class MedicationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMedName: TextView = view.findViewById(R.id.tvMedName)
        val tvDosage: TextView = view.findViewById(R.id.tvDosage)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvFrequency: TextView = view.findViewById(R.id.tvFrequency)
        val ivCheckStatus: ImageView = view.findViewById(R.id.ivCheckStatus)
        val ivDelete: ImageView = view.findViewById(R.id.ivDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medication, parent, false)
        return MedicationViewHolder(view)
    }

    override fun onBindViewHolder(holder: MedicationViewHolder, position: Int) {
        val medication = medications[position]
        // Use medication_name as defined in the Medication data class
        holder.tvMedName.text = medication.medication_name
        holder.tvDosage.text = medication.dosage ?: ""
        holder.tvTime.text = medication.time ?: ""
        holder.tvFrequency.text = medication.frequency ?: ""

        var isChecked = false
        holder.ivCheckStatus.setOnClickListener {
            if (isChecked) {
                holder.ivCheckStatus.setImageResource(R.drawable.ic_circle_outline_grey)
                isChecked = false
            } else {
                holder.ivCheckStatus.setImageResource(R.drawable.ic_check_circle_green)
                isChecked = true
            }
        }

        holder.ivDelete.setOnClickListener {
            medication.id?.let { id -> onDeleteClick(id) }
        }
    }

    override fun getItemCount() = medications.size

    fun updateData(newMedications: List<Medication>) {
        medications = newMedications
        notifyDataSetChanged()
    }
}
