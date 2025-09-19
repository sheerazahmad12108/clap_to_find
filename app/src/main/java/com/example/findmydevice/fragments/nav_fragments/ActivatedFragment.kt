package com.example.findmydevice.fragments.nav_fragments

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.findmydevice.R
import com.example.findmydevice.databinding.FragmentActivatedBinding
import com.example.findmydevice.utils.Utils.isPremiumUser
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.launch
import java.util.Locale

class ActivatedFragment : Fragment() {

    private lateinit var binding: FragmentActivatedBinding
    private var interstitialAd: InterstitialAd? = null
    private lateinit var preferences: SharedPreferences
    private var positionSelected: Int = 0
    private var language: String = ""

    override fun onAttach(context: Context) {
        preferences = requireContext().getSharedPreferences("Settings", MODE_PRIVATE)
        positionSelected = preferences.getInt("app_position", 0)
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
        super.onAttach(setLocaleAndDirection(context, language)) // "ur" for Urdu
    }

    private fun setLocaleAndDirection(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = Configuration()
        config.setLocale(locale)
        config.setLayoutDirection(locale)

        return context.createConfigurationContext(config)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentActivatedBinding.inflate(inflater, container, false)
        // Inflate the layout for this fragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val window: Window? = requireActivity().window
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window?.statusBarColor = ContextCompat.getColor(requireContext(), R.color.white)
        }

        WindowInsetsControllerCompat(window, window?.decorView).isAppearanceLightStatusBars = true

        MobileAds.initialize(requireContext())
        InterstitialAd.load(
            requireContext(),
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

        if (requireContext().isPremiumUser()) {
            binding.adView.visibility = View.GONE
        } else {
            MobileAds.initialize(requireContext()) {}
            val adRequest = AdRequest.Builder().build()
            binding.adView.loadAd(adRequest)
        }

        binding.tvOkay.setOnClickListener {
//            showInterstitial()
            findNavController().popBackStack()
        }

    }

    private fun showInterstitial() {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                lifecycleScope.launch {
//                    delay(500)
//                    val intent = Intent(requireContext(), MyService::class.java)
//                    intent.action = Actions.STOP.toString()
//                    requireActivity().startService(intent)
                    findNavController().popBackStack()
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                findNavController().popBackStack()
            }
        }

        if (interstitialAd != null) {
            interstitialAd?.show(requireActivity())
        } else {
            findNavController().popBackStack()
        }
    }
}