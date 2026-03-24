package com.simats.pathpiolet.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.simats.pathpiolet.R

open class BaseActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        window.statusBarColor = androidx.core.content.ContextCompat.getColor(this, R.color.status_bar_gray)
        androidx.core.view.WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
        super.onCreate(savedInstanceState)
    }

    override fun setContentView(view: android.view.View?) {
        super.setContentView(view)
        view?.let { applyEdgeToEdge(it) }
    }

    override fun setContentView(layoutResID: Int) {
        super.setContentView(layoutResID)
        val rootView = findViewById<android.view.View>(android.R.id.content)
        rootView?.let { applyEdgeToEdge(it) }
    }

    fun applyHomeTheme(rootView: android.view.View, toolbar: android.view.View, titleView: android.widget.TextView, backButtonText: android.widget.TextView) {
        val roadmapPrimary = androidx.core.content.ContextCompat.getColor(this, R.color.roadmap_primary)
        val roadmapBackground = androidx.core.content.ContextCompat.getColor(this, R.color.roadmap_background)
        val white = androidx.core.content.ContextCompat.getColor(this, R.color.white)

        rootView.setBackgroundColor(roadmapBackground)
        toolbar.setBackgroundColor(roadmapPrimary)
        titleView.setTextColor(white)
        backButtonText.setTextColor(white)
    }

    private fun applyEdgeToEdge(view: android.view.View) {
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(
                top = systemBars.top,
                bottom = systemBars.bottom
            )
            insets
        }
        
        // Enforce light status bar icons (black icons for white backgrounds)
        val window = window
        val decorView = window.decorView
        androidx.core.view.WindowInsetsControllerCompat(window, decorView).isAppearanceLightStatusBars = true
    }
}
