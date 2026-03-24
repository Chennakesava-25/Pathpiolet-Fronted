package com.simats.pathpiolet.ui

import android.os.Bundle
import android.widget.Toast
import com.simats.pathpiolet.api.CareerDetails
import com.simats.pathpiolet.api.RetrofitClient
import com.simats.pathpiolet.api.AuthResponse
import com.simats.pathpiolet.databinding.ActivityEditCareerBinding
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditCareerActivity : BaseActivity() {

    private lateinit var binding: ActivityEditCareerBinding
    private lateinit var pageName: String
    private var careerId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditCareerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val detailsJson = intent.getStringExtra("career_details")
        pageName = intent.getStringExtra("page_name") ?: ""

        if (detailsJson != null) {
            val details = Gson().fromJson(detailsJson, CareerDetails::class.java)
            careerId = details.id
            populateFields(details)
        }

        binding.btnSave.setOnClickListener {
            saveDetails()
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun populateFields(details: CareerDetails) {
        binding.apply {
            etTitle.setText(details.title)
            etOverview.setText(details.overview)
            etTechnicalSkills.setText(details.technicalSkills)
            etSoftSkills.setText(details.softSkills)
            etRoadmap.setText(details.roadmap)
            etProjects.setText(details.projects)
            etSalary.setText(details.salary)
            etGrowth.setText(details.growth)
            etRecruiters.setText(details.recruiters)
        }
    }

    private fun saveDetails() {
        val updatedDetails = CareerDetails(
            id = careerId,
            pageName = pageName,
            title = binding.etTitle.text.toString(),
            overview = binding.etOverview.text.toString(),
            technicalSkills = binding.etTechnicalSkills.text.toString(),
            softSkills = binding.etSoftSkills.text.toString(),
            roadmap = binding.etRoadmap.text.toString(),
            projects = binding.etProjects.text.toString(),
            salary = binding.etSalary.text.toString(),
            growth = binding.etGrowth.text.toString(),
            recruiters = binding.etRecruiters.text.toString()
        )

        RetrofitClient.instance.updateCareerDetails(pageName, updatedDetails)
            .enqueue(object : Callback<AuthResponse> {
                override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@EditCareerActivity, "Updated successfully", Toast.LENGTH_SHORT).show()
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        Toast.makeText(this@EditCareerActivity, "Update failed", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                    Toast.makeText(this@EditCareerActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
