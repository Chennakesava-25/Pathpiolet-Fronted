package com.simats.pathpiolet.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.simats.pathpiolet.databinding.ActivitySoftwareDeveloperBscBinding

class SoftwareDeveloperBscActivity : BaseActivity() {
    private lateinit var binding: ActivitySoftwareDeveloperBscBinding
    private var careerDetails: com.simats.pathpiolet.api.CareerDetails? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySoftwareDeveloperBscBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.root.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        applyHomeTheme(binding.root, binding.toolbarLayout, binding.tvToolbarTitle, binding.btnBack.tvBack)
        
        val sessionManager = com.simats.pathpiolet.utils.SessionManager(this)
        if (sessionManager.getEmail() == "pathpiolet@gmail.com") {
            binding.btnEdit.visibility = android.view.View.VISIBLE
            binding.btnEdit.setOnClickListener {
                careerDetails?.let { details ->
                    val intent = android.content.Intent(this, EditCareerActivity::class.java)
                    intent.putExtra("career_details", com.google.gson.Gson().toJson(details))
                    intent.putExtra("page_name", "software_developer_bsc")
                    startActivity(intent)
                }
            }
        }

        fetchCareerDetails()
    }

    private fun fetchCareerDetails() {
        com.simats.pathpiolet.api.RetrofitClient.instance.getCareerDetails("software_developer_bsc")
            .enqueue(object : retrofit2.Callback<com.simats.pathpiolet.api.CareerDetails> {
                override fun onResponse(
                    call: retrofit2.Call<com.simats.pathpiolet.api.CareerDetails>,
                    response: retrofit2.Response<com.simats.pathpiolet.api.CareerDetails>
                ) {
                    if (response.isSuccessful) {
                        response.body()?.let { 
                            careerDetails = it
                            updateUI(it) 
                        }
                    }
                }

                override fun onFailure(call: retrofit2.Call<com.simats.pathpiolet.api.CareerDetails>, t: Throwable) {
                    // Handle error
                }
            })
    }

    private fun updateUI(details: com.simats.pathpiolet.api.CareerDetails) {
        binding.apply {
            tvToolbarTitle.text = details.title

            updateSection(headerOverview, cardOverview, tvOverview, details.overview)
            updateSection(headerTechnicalSkills, cardTechnicalSkills, tvTechnicalSkills, details.technicalSkills)
            updateSection(headerSoftSkills, cardSoftSkills, tvSoftSkills, details.softSkills)
            updateSection(headerRoadmap, cardRoadmap, tvRoadmap, details.roadmap)
            updateSection(headerProjects, cardProjects, tvProjects, details.projects)
            updateSection(headerSalary, cardSalary, tvSalary, details.salary)
            updateSection(headerGrowth, cardGrowth, tvGrowth, details.growth)
            updateSection(headerRecruiters, cardRecruiters, tvRecruiters, details.recruiters)
        }
    }

    private fun updateSection(header: android.view.View, card: android.view.View, textView: android.widget.TextView, content: String?) {
        if (content.isNullOrEmpty()) {
            header.visibility = android.view.View.GONE
            card.visibility = android.view.View.GONE
        } else {
            header.visibility = android.view.View.VISIBLE
            card.visibility = android.view.View.VISIBLE
            textView.text = content
        }
    }
}
