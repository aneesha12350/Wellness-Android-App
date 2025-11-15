package com.example.wellnessapp

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.BounceInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HomePage : AppCompatActivity() {

    private lateinit var appName: TextView
    private lateinit var logoImage: ImageView
    private lateinit var welcomeText: TextView
    private lateinit var tapHintText: TextView
    private lateinit var mainContainer: ConstraintLayout
    private var animationsCompleted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home_page)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initializeViews()
        setupClickListener()
        startEntryAnimations()
    }

    private fun initializeViews() {
        mainContainer = findViewById(R.id.main)
        appName = findViewById(R.id.name)
        logoImage = findViewById(R.id.imageView)
        welcomeText = findViewById(R.id.welcomeText)
        tapHintText = findViewById(R.id.tapHintText)

        // Initial animation states
        appName.alpha = 0f
        appName.translationY = -100f

        logoImage.alpha = 0f
        logoImage.scaleX = 0.5f
        logoImage.scaleY = 0.5f

        welcomeText.alpha = 0f
        welcomeText.translationY = 100f

        tapHintText.alpha = 0f
    }

    private fun setupClickListener() {
        mainContainer.setOnClickListener {
            if (animationsCompleted) {
                navigateWithAnimation()
            }
        }
    }

    private fun startEntryAnimations() {
        val nameAnimator = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(appName, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(appName, "translationY", -100f, 0f)
            )
            duration = 800
            interpolator = OvershootInterpolator()
        }

        val logoAnimator = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logoImage, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(logoImage, "scaleX", 0.5f, 1f),
                ObjectAnimator.ofFloat(logoImage, "scaleY", 0.5f, 1f)
            )
            duration = 1000
            interpolator = BounceInterpolator()
        }

        val welcomeAnimator = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(welcomeText, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(welcomeText, "translationY", 100f, 0f)
            )
            duration = 600
            interpolator = AccelerateDecelerateInterpolator()
        }

        AnimatorSet().apply {
            play(nameAnimator).before(logoAnimator)
            play(logoAnimator).before(welcomeAnimator)
            start()
        }

        Handler(Looper.getMainLooper()).postDelayed({
            startLogoBreathingAnimation()
            animationsCompleted = true
            showTapHint()
        }, 2600)
    }

    private fun startLogoBreathingAnimation() {
        val scaleX = ObjectAnimator.ofFloat(logoImage, "scaleX", 1f, 1.1f, 1f)
        val scaleY = ObjectAnimator.ofFloat(logoImage, "scaleY", 1f, 1.1f, 1f)
        scaleX.duration = 2000
        scaleY.duration = 2000
        scaleX.repeatCount = ObjectAnimator.INFINITE
        scaleY.repeatCount = ObjectAnimator.INFINITE
        scaleX.interpolator = AccelerateDecelerateInterpolator()
        scaleY.interpolator = AccelerateDecelerateInterpolator()
        AnimatorSet().apply {
            playTogether(scaleX, scaleY)
            start()
        }
    }

    private fun showTapHint() {
        tapHintText.alpha = 1f
        val pulse = ObjectAnimator.ofFloat(tapHintText, "alpha", 1f, 0.5f, 1f).apply {
            duration = 1500
            repeatCount = ObjectAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
        }
        pulse.start()
    }

    private fun navigateWithAnimation() {
        val exitAnimator = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(mainContainer, "alpha", 1f, 0f),
                ObjectAnimator.ofFloat(mainContainer, "scaleX", 1f, 0.9f),
                ObjectAnimator.ofFloat(mainContainer, "scaleY", 1f, 0.9f)
            )
            duration = 400
            interpolator = AccelerateDecelerateInterpolator()
        }

        exitAnimator.addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {}
            override fun onAnimationCancel(animation: Animator) {}
            override fun onAnimationRepeat(animation: Animator) {}
            override fun onAnimationEnd(animation: Animator) {
                startActivity(Intent(this@HomePage, On_Board_1::class.java))
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                finish()
            }
        })
        exitAnimator.start()
    }

    override fun onBackPressed() {
        if (animationsCompleted) {
            val fadeOut = ObjectAnimator.ofFloat(mainContainer, "alpha", 1f, 0f).apply {
                duration = 200
            }
            fadeOut.addListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(animation: Animator) {}
                override fun onAnimationCancel(animation: Animator) {}
                override fun onAnimationRepeat(animation: Animator) {}
                override fun onAnimationEnd(animation: Animator) {
                    super@HomePage.onBackPressed()
                }
            })
            fadeOut.start()
        } else {
            super.onBackPressed()
        }
    }
}
