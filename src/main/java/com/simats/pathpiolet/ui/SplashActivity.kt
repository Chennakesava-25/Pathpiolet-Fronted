package com.simats.pathpiolet.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.simats.pathpiolet.MainActivity
import com.simats.pathpiolet.R

import androidx.lifecycle.lifecycleScope
import com.simats.pathpiolet.data.CollegeRepository
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Pre-load data in background during the splash delay
        lifecycleScope.launch {
            CollegeRepository.preLoad(applicationContext)
        }

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 1500)
    }
}
