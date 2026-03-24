package com.simats.pathpiolet.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.chip.Chip
import com.simats.pathpiolet.R
import com.simats.pathpiolet.databinding.ActivityGraduationBinding

class GraduationActivity : BaseActivity() {

    private lateinit var binding: ActivityGraduationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGraduationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        // Default to B.Tech
        showBTechContent()
    }

    private fun setupListeners() {
        binding.btnBack.root.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnNext.setOnClickListener {
            try {
                val intent = Intent(this, MastersActivity::class.java)
                startActivity(intent)
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            } catch (e: Exception) {
                // Activity might not exist yet
            }
        }

        binding.toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnBTech -> showBTechContent()
                    R.id.btnBSc -> showBScContent()
                }
            }
        }
    }

    private fun showBTechContent() {
        // Duration Card
        binding.cardDuration.background = ContextCompat.getDrawable(this, R.drawable.bg_btech_duration)
        binding.tvDurationValue.text = "4 Years"

        // Focus Items
        binding.layoutFocusItems.removeAllViews()
        addFocusItem("Theory + Projects", R.color.focus_bg_blue)
        addFocusItem("University exams", R.color.focus_bg_blue)

        // Specializations
        binding.chipGroupSpecializations.removeAllViews()
        addChip("AI & ML", "#28666E")
        addChip("Data Science", "#8A70FF")
        addChip("Cyber Security", "#28666E")
        addChip("Cloud Computing", "#00BFA5")

        // Career Outcomes
        binding.layoutCareerOutcomes.removeAllViews()
        addCareerOutcome("Software Developer", R.drawable.ic_laptop, SoftwareDeveloperActivity::class.java)
        addCareerOutcome("Data Scientist", R.drawable.ic_chart, DataScientistActivity::class.java)
        addCareerOutcome("Web Developer", R.drawable.ic_globe, WebDeveloperActivity::class.java)
        addCareerOutcome("App Developer", R.drawable.ic_mobile, AppDeveloperActivity::class.java)
    }

    private fun showBScContent() {
        // Duration Card
        binding.cardDuration.background = ContextCompat.getDrawable(this, R.drawable.bg_bsc_duration)
        binding.tvDurationValue.text = "3 Years"

        // Focus Items
        binding.layoutFocusItems.removeAllViews()
        addFocusItem("Theory focused", R.color.focus_bg_yellow)
        addFocusItem("Solid fundamentals", R.color.focus_bg_yellow)
        addFocusItem("Research preparation", R.color.focus_bg_yellow)

        // Specializations
        binding.chipGroupSpecializations.removeAllViews()
        addChip("Data Science", "#28666E")
        addChip("AI", "#8A70FF")
        addChip("Advanced Computing", "#28666E")

        // Career Outcomes
        binding.layoutCareerOutcomes.removeAllViews()
        addCareerOutcome("Software Developer", R.drawable.ic_laptop, SoftwareDeveloperBscActivity::class.java)
        addCareerOutcome("Web Developer", R.drawable.ic_globe, WebDeveloperBscActivity::class.java)
        addCareerOutcome("Data Analyst", R.drawable.ic_chart, DataAnalystActivity::class.java)
        addCareerOutcome("Research Assistant", R.drawable.ic_research, ResearchAssistantActivity::class.java)
    }

    private fun addFocusItem(text: String, bgColorRes: Int) {
        val view = TextView(this)
        view.text = "•  $text"
        view.setTextColor(ContextCompat.getColor(this, R.color.roadmap_primary))
        view.textSize = 14f
        view.setPadding(32, 24, 32, 24)
        
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, 16)
        view.layoutParams = params
        
        // Use a drawable for background with rounded corners
        val drawable = if (bgColorRes == R.color.focus_bg_blue) 
            R.drawable.bg_focus_item_btech 
        else 
            R.drawable.bg_focus_item_bsc
            
        view.background = ContextCompat.getDrawable(this, drawable)
        
        binding.layoutFocusItems.addView(view)
    }

    private fun addChip(text: String, colorHex: String) {
        val chip = Chip(this)
        chip.text = text
        chip.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor(colorHex)))
        chip.setTextColor(Color.parseColor("#FFFFFF"))
        chip.textSize = 12f
        binding.chipGroupSpecializations.addView(chip)
    }

    private fun addCareerOutcome(title: String, iconRes: Int, targetActivity: Class<*>?) {
        val view = LayoutInflater.from(this).inflate(R.layout.item_career_outcome_card, binding.layoutCareerOutcomes, false)
        val tvRole = view.findViewById<TextView>(R.id.tvRole)
        val imgIcon = view.findViewById<ImageView>(R.id.imgIcon)

        tvRole.text = title
        imgIcon.setImageResource(iconRes)
        
        view.setOnClickListener {
            targetActivity?.let {
                val intent = Intent(this, it)
                startActivity(intent)
            }
        }

        binding.layoutCareerOutcomes.addView(view)
    }
}
