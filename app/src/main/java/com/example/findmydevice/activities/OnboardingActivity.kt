package com.example.findmydevice.activities

import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.findmydevice.R
import com.example.findmydevice.adapters.OnboardingAdapter
import com.example.findmydevice.databinding.ActivityOnboardingBinding
import com.example.findmydevice.model.OnboardingItem
import com.example.findmydevice.utils.Utils.isRTL
import com.google.android.material.tabs.TabLayoutMediator


class OnboardingActivity : AppCompatActivity() {

    val binding by lazy {
        ActivityOnboardingBinding.inflate(layoutInflater)
    }

    private lateinit var layouts: Array<Int>
    private var position = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        layouts = listOf(
            R.drawable.onboarding_01,
            R.drawable.onboarding_02,
            R.drawable.onboarding_03
        ).toTypedArray()

        val onboardingItems = listOf(
            OnboardingItem(
                R.drawable.onboarding_01,
                resources.getString(R.string.title_onboarding_1)
            ),
            OnboardingItem(
                R.drawable.onboarding_02,
                resources.getString(R.string.title_onboarding_2)
            ),
            OnboardingItem(
                R.drawable.onboarding_03,
                resources.getString(R.string.title_onboarding_3)
            )
        )

        val adapter = OnboardingAdapter(onboardingItems)


        binding.apply {

            viewPager.adapter = adapter
            TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()

            mcvNext.setOnClickListener {
                if (position < 2) {
                    position = position++
                    setDotIndicator(position)
                }
                if (viewPager.currentItem == 1) {
                    tvNext.text = resources.getString(R.string.get_started)
                }
                if (viewPager.currentItem < onboardingItems.size - 1) {
                    viewPager.currentItem += 1
                } else {
                    finishOnboarding()
                }
            }

            mcvSkip.setOnClickListener {
                finishOnboarding()
            }

        }

        setDotIndicator(0)
    }

    private fun finishOnboarding() {
        val intent = Intent(this, LanguageActivity::class.java)
        intent.putExtra("onboarding", true)
        startActivity(intent)
        if (isRTL()) {
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        } else {
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
        finishAffinity()
    }

    private fun setDotIndicator(position: Int) {

        val dots = Array(layouts.size) { TextView(this) }

        val colorsActive = resources.getIntArray(R.array.array_dot_active)
        val colorsInactive = resources.getIntArray(R.array.array_dot_inactive)

        binding.layoutDots.removeAllViews()
        for (i in dots.indices) {
            dots[i] = TextView(this)
            dots[i].text = Html.fromHtml("&#8226;", Html.FROM_HTML_MODE_LEGACY)
            dots[i].textSize = 35f
            dots[i].setTextColor(colorsInactive[position])
            binding.layoutDots.addView(dots[i])
        }

        if (dots.isNotEmpty())
            dots[position].setTextColor(colorsActive[position])
    }

}