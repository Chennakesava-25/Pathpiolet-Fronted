package com.simats.pathpiolet.ui

import android.os.Bundle
import android.view.Gravity
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SubjectDetailActivity : BaseActivity() {
    private lateinit var binding: com.simats.pathpiolet.databinding.ActivitySubjectDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = com.simats.pathpiolet.databinding.ActivitySubjectDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        binding.btnBack.root.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
}
