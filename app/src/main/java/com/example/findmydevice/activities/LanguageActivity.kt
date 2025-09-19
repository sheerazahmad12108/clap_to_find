package com.example.findmydevice.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.Window
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.example.findmydevice.R
import com.example.findmydevice.adapters.LanguageAdapter
import com.example.findmydevice.databinding.ActivityLanguageBinding
import com.example.findmydevice.model.LanguageItem
import com.example.findmydevice.utils.LanguageList
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import java.util.Locale
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import com.example.findmydevice.utils.Utils.isPremiumUser
import com.example.findmydevice.utils.Utils.isRTL
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LanguageActivity : AppCompatActivity() {

    val binding by lazy {
        ActivityLanguageBinding.inflate(layoutInflater)
    }

    private lateinit var languageAdapter: LanguageAdapter
    private lateinit var listLanguage: ArrayList<LanguageItem>
    private var positionSelected: Int = 0
    private var languageSelected: String = ""
    private var onBoarding: Boolean = false
    private var language: String = ""
    private var interstitialAd: InterstitialAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val window: Window? = window
        window?.setStatusBarColor(ContextCompat.getColor(this, R.color.my_statusbar_color))

//        if (Locale.getDefault().layoutDirection == View.LAYOUT_DIRECTION_RTL) {
//            window!!.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL
//        } else {
//            window!!.decorView.layoutDirection = View.LAYOUT_DIRECTION_LTR
//        }


        setContentView(binding.root)

        if (this.isPremiumUser()) {
            binding.adView.visibility = View.GONE
        } else {

            MobileAds.initialize(this)
            InterstitialAd.load(
                this,
                resources.getString(R.string.interstitial_id),
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        Log.d("AdMobsLogs", adError.toString())
                        interstitialAd = null
                    }
                }
            )

            MobileAds.initialize(this) {}
            val adRequest = AdRequest.Builder().build()
            binding.adView.loadAd(adRequest)
        }


        val preferences = getSharedPreferences("Settings", MODE_PRIVATE)
        positionSelected = preferences.getInt("app_position", 0)
        languageSelected = preferences.getString("app_lang", "")!!
        onBoarding = intent.getBooleanExtra("onboarding", false)

        when (positionSelected) {
            0 -> {
                language = "en"
            }

            1 -> {
                language = "ar"
            }

            2 -> {
                language = "zh"
            }

            3 -> {
                language = "ur"
            }
        }

        Log.d("app_position: ", positionSelected.toString())
        Log.d("app_position: ", languageSelected)
        Log.d("app_position: ", language)


        val locale = Locale(language)
        Locale.setDefault(locale)

        val configuration = Configuration()
        configuration.locale = locale
        baseContext.resources.updateConfiguration(
            configuration, baseContext.resources.displayMetrics
        )
//        setLocale(languageSelected, positionSelected)
        binding.tvSound.text = getString(R.string.language)
        binding.tvSave.text = getString(R.string.save)
        listLanguage = LanguageList.getLanguageList(this)
        setAdapter()

        binding.tvSave.setOnClickListener {
//            when (val position = positionSelected) {
//                0 -> {
//                    setLocale("en", position)
//                    recreate()
//                }
//
//                1 -> {
//                    setLocale("ar", position)
//                    recreate()
//                }
//
//                2 -> {
//                    setLocale("zh", position)
//                    recreate()
//                }
//
//                3 -> {
//                    setLocale("fr", position)
//                    recreate()
//                }
//
//                4 -> {
//                    setLocale("de", position)
//                    recreate()
//                }
//
//                5 -> {
//                    setLocale("hi", position)
//                    recreate()
//                }
//
//                6 -> {
//                    setLocale("es", position)
//                    recreate()
//                }
//
//                7 -> {
//                    setLocale("bn", position)
//                    recreate()
//                }
//
//                8 -> {
//                    setLocale("ru", position)
//                    recreate()
//                }
//
//                9 -> {
//                    setLocale("pt", position)
//                    recreate()
//                }
//
//                10 -> {
//                    setLocale("ur", position)
//                    recreate()
//                }
//
//                11 -> {
//                    setLocale("in", position)
//                    recreate()
//                }
//
//                12 -> {
//                    setLocale("ja", position)
//                    recreate()
//                }
//
//                13 -> {
//                    setLocale("tr", position)
//                    recreate()
//                }
//
//                14 -> {
//                    setLocale("ko", position)
//                    recreate()
//                }
//
//                15 -> {
//                    setLocale("vi", position)
//                    recreate()
//                }
//            }
//            if(onBoarding){
//                CheckPermissions.askPermissions(this)
//            } else {
//                finish()
//            }

            val locale = Locale(language)
            Locale.setDefault(locale)

            val configuration = Configuration()
            configuration.locale = locale
            baseContext.resources.updateConfiguration(
                configuration, baseContext.resources.displayMetrics
            )
            getSharedPreferences("Settings", MODE_PRIVATE).edit {
                putString("app_lang", languageSelected)
                putInt("app_position", positionSelected)
            }
            if (onBoarding) {
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                if (isRTL()) {
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                } else {
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
                }
                finishAffinity()
            } else {
                if (this.isPremiumUser()) {
                    val intent = Intent(this@LanguageActivity, MainActivity::class.java)
                    startActivity(intent)
                    if (isRTL()) {
                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                    } else {
                        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
                    }
                    finishAffinity()
                } else {
                    showInterstitial()
                }
            }
        }

        if (onBoarding) {
            binding.ivBack.visibility = View.GONE
        } else {
            binding.ivBack.visibility = View.VISIBLE
        }

        binding.ivBack.setOnClickListener {
            onBackPressed()
        }

    }

    private fun setAdapter() {

        languageAdapter = LanguageAdapter(listLanguage, this)
        binding.rvLanguage.layoutManager = GridLayoutManager(this, 2)
        binding.rvLanguage.adapter = languageAdapter

        languageAdapter.setSingleSelection(positionSelected)
        // Applying OnClickListener to our Adapter
        languageAdapter.setOnClickListener(object : LanguageAdapter.OnClickListener {
            override fun onClick(position: Int, model: LanguageItem?) {
                positionSelected = position
                when (position) {
                    0 -> {
                        setLocale("en", position)
//                        recreate()
                    }

                    1 -> {
                        setLocale("ar", position)
//                        recreate()
                    }

                    2 -> {
                        setLocale("zh", position)
//                        recreate()
                    }
//
                    3 -> {
                        setLocale("ur", position)
//                        recreate()
                    }
                }
            }
        })
    }

    @SuppressLint("CommitPrefEdits")
    private fun setLocale(language: String, position: Int) {
//        val locale = Locale(language)
//        Locale.setDefault(locale)
//
//        val configuration = Configuration()
//        configuration.locale = locale
//        baseContext.resources.updateConfiguration(
//            configuration, baseContext.resources.displayMetrics
//        )
//
//        getSharedPreferences("Settings", MODE_PRIVATE).edit {
//            putString("app_lang", language)
//            putInt("app_position", position)
//        }
        languageSelected = language
        positionSelected = position

        this.language = language
    }

    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
        super.onBackPressed()
        if (isRTL()) {
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        } else {
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }

    private fun showInterstitial() {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                lifecycleScope.launch {
                    delay(500)
                    val intent = Intent(this@LanguageActivity, MainActivity::class.java)
                    startActivity(intent)
                    if (isRTL()) {
                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                    } else {
                        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
                    }
                    finishAffinity()
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                val intent = Intent(this@LanguageActivity, MainActivity::class.java)
                startActivity(intent)
                if (isRTL()) {
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                } else {
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
                }
                finishAffinity()
            }
        }

        if (interstitialAd != null) {
            interstitialAd?.show(this@LanguageActivity)
        } else {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            if (isRTL()) {
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            } else {
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            }
            finishAffinity()
        }
    }

}