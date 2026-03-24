package com.simats.pathpiolet.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.simats.pathpiolet.data.AiCollegeRecommendation
import com.simats.pathpiolet.data.College
import com.simats.pathpiolet.data.SavedItemManager
import com.simats.pathpiolet.databinding.ItemAiCollegeBinding
import android.graphics.Color
import com.simats.pathpiolet.R

class AiCollegeAdapter(
    private val colleges: List<AiCollegeRecommendation>,
    private val onCollegeClick: (AiCollegeRecommendation) -> Unit
) : RecyclerView.Adapter<AiCollegeAdapter.AiCollegeViewHolder>() {

    inner class AiCollegeViewHolder(val binding: ItemAiCollegeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AiCollegeViewHolder {
        val binding = ItemAiCollegeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AiCollegeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AiCollegeViewHolder, position: Int) {
        val collegeRec = colleges.getOrNull(holder.bindingAdapterPosition) ?: return
        with(holder.binding) {
            tvCollegeName.text = collegeRec.name ?: "N/A"
            tvLocation.text = collegeRec.state ?: "N/A"
            tvFees.text = collegeRec.approxFees ?: "N/A"
            tvPackage.text = collegeRec.averageSalary ?: "N/A"
            
            val matchPercent = collegeRec.matchPercentage.toInt()
            badgeMatch.text = "${matchPercent}% Match"
            
            // AI model doesn't return NIRF rank right now
            tvRankBadge.visibility = android.view.View.GONE
            
            // Clear static tags since model doesn't return list of tags
            chipGroupTags.removeAllViews()

            // Set Match Badge Color based on score
            val matchColor = if (matchPercent >= 90) "#3D5AFE" else if (matchPercent >= 80) "#536DFE" else "#8C9EFF"
            badgeMatch.background.setTint(Color.parseColor(matchColor))

            // Update Save Icon (Mocked for now since save needs full College object)
            updateSaveIcon(this, isSaved = false)

            btnViewDetails.setOnClickListener { onCollegeClick(collegeRec) }
            
            btnSave.setOnClickListener {
                Toast.makeText(root.context, "Save feature requires full college details", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    // Helper to update save icon visual state
    private fun updateSaveIcon(binding: ItemAiCollegeBinding, isSaved: Boolean) {
        if (isSaved) {
             binding.btnSave.setIconResource(android.R.drawable.btn_star_big_on)
             binding.btnSave.setIconTintResource(R.color.splash_primary)
        } else {
             binding.btnSave.setIconResource(android.R.drawable.btn_star_big_off)
             binding.btnSave.setIconTintResource(android.R.color.darker_gray)
        }
    }

    override fun getItemCount() = colleges.size
}
