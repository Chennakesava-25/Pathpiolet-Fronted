package com.simats.pathpiolet.ui

import android.content.Context
import android.content.Intent
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.pathpiolet.data.College
import com.simats.pathpiolet.databinding.ActivityCollegesBinding
import com.simats.pathpiolet.ui.adapter.CollegeAdapter
import com.simats.pathpiolet.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import androidx.compose.runtime.*
import kotlinx.coroutines.launch

@Composable
fun CollegesScreen(
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    
    AndroidView(
        modifier = modifier.statusBarsPadding(),
        factory = { context ->
            val binding = ActivityCollegesBinding.inflate(LayoutInflater.from(context))
            binding.btnBack.root.setOnClickListener {
                onBack()
            }
            
            val collegeList = mutableListOf<College>()
            val adapter = CollegeAdapter(collegeList) { college ->
                val intent = Intent(context, CollegeDetailsActivity::class.java)
                intent.putExtra("college_data", college)
                context.startActivity(intent)
            }
            
            binding.rvColleges.layoutManager = LinearLayoutManager(context)
            binding.rvColleges.adapter = adapter
            
            binding.etSearch.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    adapter.filter(s.toString())
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
            
            // Fetch instantly from repository
            coroutineScope.launch {
                binding.rvColleges.alpha = 0.5f
                val colleges = com.simats.pathpiolet.data.CollegeRepository.getColleges(context)
                binding.rvColleges.alpha = 1.0f
                
                collegeList.clear()
                collegeList.addAll(colleges)
                adapter.notifyDataSetChanged()
            }
            
            binding.root
        }
    )
}
