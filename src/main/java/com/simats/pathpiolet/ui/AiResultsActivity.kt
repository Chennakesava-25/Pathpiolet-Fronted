package com.simats.pathpiolet.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.pathpiolet.data.College
import com.simats.pathpiolet.databinding.ActivityAiResultsBinding
import com.simats.pathpiolet.ui.adapter.AiCollegeAdapter

import android.util.Log
import android.widget.Toast
import android.view.View
import com.simats.pathpiolet.api.FastApiClient
import com.simats.pathpiolet.api.KnnRequest
import com.simats.pathpiolet.data.AiCollegeRecommendation
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AiResultsActivity : BaseActivity() {

    private lateinit var binding: ActivityAiResultsBinding
    private lateinit var adapter: AiCollegeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.root.setOnClickListener { finish() }

        fetchRecommendations()
    }

    private fun fetchRecommendations() {
        val state = intent.getStringExtra("State") ?: "Any"
        val approxFees = intent.getStringExtra("Approx_Fees") ?: "Any"
        val collegeType = intent.getStringExtra("College_Type") ?: "Any"
        val hostelAuth = intent.getStringExtra("Hostel_Availability") ?: "Any"
        val placementPri = intent.getStringExtra("Placement_Priority") ?: "Medium"
        val campusSize = intent.getStringExtra("Campus_Size") ?: "Any"
        val specializations = intent.getStringExtra("Specializations") ?: "Any"

        val request = KnnRequest(
            State = state,
            Approx_Fees = approxFees,
            College_Type = collegeType,
            Hostel_Availability = hostelAuth,
            Placement_Priority = placementPri,
            Campus_Size = campusSize,
            Specializations = specializations
        )

        FastApiClient.instance.recommend(request).enqueue(object : Callback<List<AiCollegeRecommendation>> {
            override fun onResponse(call: Call<List<AiCollegeRecommendation>>, response: Response<List<AiCollegeRecommendation>>) {
                if (response.isSuccessful) {
                    val colleges = response.body() ?: emptyList()
                    if (colleges.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.rvAiResults.visibility = View.GONE
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        binding.rvAiResults.visibility = View.VISIBLE
                        setupRecyclerView(colleges)
                    }
                } else {
                    Toast.makeText(this@AiResultsActivity, "Failed to get recommendations", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<AiCollegeRecommendation>>, t: Throwable) {
                Log.e("AiResultsActivity", "Error: ${t.message}")
                Toast.makeText(this@AiResultsActivity, "Error connecting to server", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupRecyclerView(colleges: List<AiCollegeRecommendation>) {
        adapter = AiCollegeAdapter(colleges, onCollegeClick = { collegeRec ->
            // Map the AiCollegeRecommendation to the expected College object 
            val mappedCollege = College(
                name = collegeRec.name,
                state = collegeRec.state,
                fees = collegeRec.approxFees,
                avgPackage = collegeRec.averageSalary,
                website = collegeRec.website,
                matchScore = collegeRec.matchPercentage.toInt()
            )
            val intent = Intent(this, CollegeDetailsActivity::class.java)
            intent.putExtra("college_data", mappedCollege)
            startActivity(intent)
        })
        binding.rvAiResults.layoutManager = LinearLayoutManager(this)
        binding.rvAiResults.adapter = adapter
    }
}
