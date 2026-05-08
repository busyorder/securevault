package com.busyorder.securevault

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.busyorder.securevault.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startAnimation()
    }

    private fun startAnimation() {

        // Scale X (Zoom In)
        val scaleX = ObjectAnimator.ofFloat(binding.imgLogo, "scaleX", 0.7f, 1.2f)
        scaleX.duration = 1000

        // Scale Y (Zoom In)
        val scaleY = ObjectAnimator.ofFloat(binding.imgLogo, "scaleY", 0.7f, 1.2f)
        scaleY.duration = 1000



        val animatorSet = AnimatorSet()
        animatorSet.playTogether(scaleX, scaleY)

        animatorSet.start()

        animatorSet.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                finish()
            }
        })
    }
}