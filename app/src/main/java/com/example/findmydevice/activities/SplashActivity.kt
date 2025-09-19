package com.example.findmydevice.activities

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Window
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.findmydevice.R
import com.example.findmydevice.databinding.ActivitySplashBinding
import com.example.findmydevice.utils.Utils.getNavOptionsForDirection
import com.example.findmydevice.utils.Utils.isPremiumUser
import com.example.findmydevice.utils.Utils.isRTL
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private var positionSelected: Int = 0
    private var languageSelected: String = ""
    private var progressStatus = 0
    private lateinit var handler: Handler
    private var interstitialAd: InterstitialAd? = null
    private lateinit var preferences: SharedPreferences
    private var appOpenAd: AppOpenAd? = null
    val binding by lazy {
        ActivitySplashBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val window: Window? = window
        window?.setStatusBarColor(ContextCompat.getColor(this, R.color.my_statusbar_color))
        setContentView(binding.root)

//        MobileAds.initialize(this)
//        InterstitialAd.load(
//            this,
//            "ca-app-pub-7651324916149866/3557115327",
//            AdRequest.Builder().build(),
//            object : InterstitialAdLoadCallback() {
//                override fun onAdLoaded(ad: InterstitialAd) {
//                    interstitialAd = ad
//                }
//
//                override fun onAdFailedToLoad(adError: LoadAdError) {
//                    Log.d("AdMobsLogs", adError.toString())
//                    interstitialAd = null
//                }
//            }
//        )

        handler = Handler(Looper.getMainLooper())

        preferences = getSharedPreferences("Settings", MODE_PRIVATE)
        if (preferences.getBoolean("first_time", true)) {
            preferences.edit {
                putBoolean("first_time", false)
                putString("app_theme", "light")
                putString("app_language", "english")
                putBoolean("app_activate", false)
                putBoolean("app_flash", true)
                putBoolean("app_vibration", true)
                putInt("app_sound_length", 0)
                putInt("app_sound", 0)
                putInt("app_sound_sensitivity", 0)
                putBoolean("app_schedule", false)
                putInt("schedule_start_hour", 0)
                putInt("schedule_start_minute", 0)
                putInt("schedule_end_hour", 0)
                putInt("schedule_end_minute", 0)
            }
        }

        positionSelected = preferences.getInt("app_position", 0)
        languageSelected = preferences.getString("app_lang", "")!!

        setLocale(languageSelected, positionSelected)

//        if (preferences.getBoolean("onboarding", true)) {
//            preferences.edit {
//                putBoolean("onboarding", false)
//            }
//            lifecycleScope.launch {
//                delay(1000)
//                startActivity(
//                    Intent(
//                        this@SplashActivity,
//                        OnboardingActivity::class.java
//                    ).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
//                )
//                finish()
//            }
//        } else {
//            lifecycleScope.launch {
//                delay(1000)
//                startActivity(
//                    Intent(
//                        this@SplashActivity,
//                        MainActivity::class.java
//                    ).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
//                )
//                if (isRTL()) {
//                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
//                } else {
//                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
//                }
//                finish()
//            }
//        }

        binding.tvHeading.text = getString(R.string.clap_to_find_my_device)
        binding.tvAds.text = getString(R.string.action_contains_advertisement)

        if (isInternetAvailable(this)) {
            if (isPremiumUser()) {
                showAdWithProgressDelay()
                simulateProgress()
            } else {
                loadAppOpenAd()
                simulateProgress()
//                goToMain()
            }
        } else {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
        }

    }

    @SuppressLint("CommitPrefEdits")
    private fun setLocale(language: String, position: Int) {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val configuration = Configuration()
        configuration.locale = locale
        baseContext.resources.updateConfiguration(
            configuration,
            baseContext.resources.displayMetrics
        )

        getSharedPreferences("Settings", MODE_PRIVATE).edit {
            putString("app_lang", language)
            putInt("app_position", position)
        }
    }

    fun updateProgress(value: Int) {
        binding.progressBar.progress = value.coerceIn(0, binding.progressBar.max)
    }

    private fun loadInterstitial() {
        InterstitialAd.load(
            this,
            "ca-app-pub-7651324916149866/3557115327",
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            interstitialAd = null
                            goToMain()
//                            showInterstitial()
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            interstitialAd = null
                            goToMain()
//                            showInterstitial()
                        }
                    }
                    showAdWithProgressDelay()
                }

                override fun onAdFailedToLoad(loadError: LoadAdError) {
                    interstitialAd = null
//                    showInterstitial()
                    goToMain()
                }
            }
        )
    }

    private fun simulateProgress() {
        Thread {
            while (progressStatus < 90) {
                progressStatus++
                handler.post { binding.progressBar.progress = progressStatus }
                Thread.sleep(30)
            }
        }.start()
    }

    private fun showAdWithProgressDelay() {
        handler.postDelayed({
            binding.progressBar.progress = 100
//            interstitialAd?.show(this) ?: showInterstitial()
            appOpenAd?.show(this) ?: goToMain()
        }, 1000)  // slight delay to reach full
    }

    private fun goToMain() {
        if (preferences.getBoolean("onboarding", true)) {
            preferences.edit {
                putBoolean("onboarding", false)
            }
            lifecycleScope.launch {
                delay(1000)
                startActivity(
                    Intent(
                        this@SplashActivity,
                        OnboardingActivity::class.java
                    ).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                )
                finish()
            }
        } else {
//            lifecycleScope.launch {
//                delay(1000)
            startActivity(
                Intent(
                    this@SplashActivity,
                    MainActivity::class.java
                ).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
            if (isRTL()) {
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            } else {
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }
            finish()
//            }
        }
    }

    private fun showInterstitial() {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                goToMain()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                goToMain()

            }
        }

        if (interstitialAd != null) {
            interstitialAd?.show(this)
        } else {
            goToMain()
        }
    }

    private fun isInternetAvailable(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun loadAppOpenAd() {
        val adRequest = AdRequest.Builder().build()
        AppOpenAd.load(
            this,
            resources.getString(R.string.open_add_id),  // Replace with real ID in production
            adRequest,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    Log.d("AppOpenAd", "Ad Loaded")
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            appOpenAd = null
                            goToMain()
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            appOpenAd = null
                            goToMain()
                        }
                    }
                    showAdWithProgressDelay()

                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    appOpenAd = null
                    Log.e("AppOpenAd", "Failed to load: ${loadAdError.message}")
                    goToMain()
                }
            }
        )
    }
}