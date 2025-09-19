package com.example.findmydevice.fragments.nav_fragments

import android.app.Dialog
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager.LayoutParams
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.util.UnstableApi
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.example.findmydevice.R
import com.example.findmydevice.adapters.SoundAdapter
import com.example.findmydevice.databinding.FragmentMainBinding
import com.example.findmydevice.model.SoundItem
import com.example.findmydevice.utils.Actions
import com.example.findmydevice.utils.CheckPermissions
import com.example.findmydevice.utils.MyService
import com.example.findmydevice.utils.Utils.getNavOptionsForDirection
import com.example.findmydevice.utils.Utils.isPremiumUser
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.tasks.Task
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.launch
import java.util.Locale

class MainFragment : Fragment() {

    private lateinit var binding: FragmentMainBinding
    private var activate: Boolean = false
    private var appFlash: Boolean = true
    private var appVibration: Boolean = true
    private lateinit var preferences: SharedPreferences
    private var positionSelected: Int = 0
    private var language: String = ""

    private lateinit var adapter: SoundAdapter
    private var list = ArrayList<SoundItem>()
    private var appSound = 0
    private var interstitialAd: InterstitialAd? = null
    private var reviewShown = false  // prevent multiple dialogs


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMainBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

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

    @OptIn(UnstableApi::class)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        checkSubscriptionStatus(requireContext())

        val window: Window? = requireActivity().window
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window?.statusBarColor = ContextCompat.getColor(requireContext(), R.color.status_bar)

        WindowInsetsControllerCompat(window!!, window.decorView).isAppearanceLightStatusBars = true

        if (requireContext().isPremiumUser()) {
            binding.adViewLarge.visibility = View.GONE
            binding.adView.visibility = View.GONE
        } else {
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

            MobileAds.initialize(requireContext()) {}
            val adRequest = AdRequest.Builder().build()
            binding.adView.loadAd(adRequest)
            binding.adViewLarge.loadAd(adRequest)
        }

        appFlash = preferences.getBoolean("app_flash", true)
        appVibration = preferences.getBoolean("app_vibration", true)
        appSound = preferences.getInt("app_sound", 0)

        binding.ivActivate.setOnClickListener {
            val checkPermission = CheckPermissions.checkPermissions(requireContext())
            if (checkPermission) {
                if (activate) {
                    activate = false
                    binding.ivActivate.setImageResource(R.drawable.icon_active)
                    binding.tvClick.text = getString(R.string.click_to_activate)
                    binding.ivRangeLines.visibility = View.GONE
                    preferences.edit {
                        putBoolean("app_activate", false)
                    }
                    val intent = Intent(requireContext(), MyService::class.java)
                    intent.action = Actions.STOP.toString()
                    if (requireContext().isPremiumUser()) {
                        requireActivity().startService(intent)
                    } else {
                        showInterstitial(intent)
                    }
//                    requireActivity().startService(intent)
                } else {
                    activate = true
                    binding.ivActivate.setImageResource(R.drawable.icon_activated)
                    binding.tvClick.text = getString(R.string.clap_or_whistle)
                    binding.ivRangeLines.visibility = View.VISIBLE
                    val intent = Intent(requireContext(), MyService::class.java)
                    intent.action = Actions.START.toString()
                    requireActivity().startService(intent)
                    preferences.edit {
                        putBoolean("app_activate", activate)
                    }
                    findNavController().navigate(
                        R.id.action_mainFragment_to_activatedFragment,
                        null,
                        getNavOptionsForDirection()
                    )
                }
            } else {
                showPermissionDialog()
            }
        }

        binding.ivSettings.setOnClickListener {
//            findNavController().navigate(
//                R.id.action_mainFragment_to_settingsFragment,
//                null,
//                getNavOptionsForDirection()
//            )
            if (requireContext().isPremiumUser()) {
                findNavController().navigate(
                    R.id.action_mainFragment_to_settingsFragment,
                    null,
                    getNavOptionsForDirection()
                )
            } else {
                showInterstitial()
            }
        }

        adapter = SoundAdapter(requireContext())
        getList()

        binding.rvSounds.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.rvSounds.adapter = adapter
        adapter.updateList(list)
        adapter.updatePosition(appSound)
        adapter.onItemClick(onItemClick = object : SoundAdapter.OnItemClick {
            override fun onItemClick(position: Int) {
                adapter.updatePosition(position)
                appSound = position
                val bundle = Bundle()
                bundle.putInt("position", position)
                if (requireContext().isPremiumUser()) {
                    findNavController().navigate(
                        R.id.action_mainFragment_to_soundFragment,
                        bundle,
                        getNavOptionsForDirection()
                    )
                } else {
                    showInterstitial(bundle)
                }
            }

            override fun onLockedItemClick(position: Int) {
                getPrice()
                findNavController().navigate(
                    R.id.action_mainFragment_to_purchaseFragment,
                    null,
                    getNavOptionsForDirection()
                )
            }

        })

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!reviewShown) {
                    showInAppReview()
                } else {
//                    requireActivity().finish()  // Exit app if already shown
                    showExitPopup()  // Exit app if already shown
                }
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

    }

    override fun onResume() {
        super.onResume()
        activate = preferences.getBoolean("app_activate", true)

        if (activate) {
            binding.ivActivate.setImageResource(R.drawable.icon_activated)
            binding.tvClick.text = getString(R.string.clap_or_whistle)
            binding.ivRangeLines.visibility = View.VISIBLE
        } else {
            binding.ivActivate.setImageResource(R.drawable.icon_active)
            binding.tvClick.text = getString(R.string.click_to_activate)
            binding.ivRangeLines.visibility = View.GONE
        }
    }

    private fun showPermissionDialog() {
        val dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.permission_dialog)
        dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog.window?.setLayout(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        dialog.show()
        val continuePermission = dialog.findViewById<TextView>(R.id.tvContinue)
        continuePermission.setOnClickListener {
            dialog.dismiss()
            CheckPermissions.askPermissions(requireActivity())
        }
    }

    private fun getList() {
        list.clear()
        list.add(SoundItem(R.drawable.sound, resources.getString(R.string.horn)))
        list.add(SoundItem(R.drawable.bell, resources.getString(R.string.jingle_bell)))
        list.add(SoundItem(R.drawable.halloween, resources.getString(R.string.halloween)))
        list.add(SoundItem(R.drawable.gun, resources.getString(R.string.gunfire)))
        list.add(SoundItem(R.drawable.piano, resources.getString(R.string.piano)))
        list.add(SoundItem(R.drawable.cow, resources.getString(R.string.cow)))
        list.add(SoundItem(R.drawable.police, resources.getString(R.string.police_alarm)))
        list.add(SoundItem(R.drawable.lion, resources.getString(R.string.lion_roar)))
        list.add(SoundItem(R.drawable.human, resources.getString(R.string.i_am_here)))
        list.add(SoundItem(R.drawable.train, resources.getString(R.string.train_horn)))
        list.add(SoundItem(R.drawable.phone, resources.getString(R.string.phone_ring)))
        list.add(SoundItem(R.drawable.ambulance, resources.getString(R.string.ambulance)))
    }

    private fun showInterstitial(bundle: Bundle) {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                lifecycleScope.launch {
                    findNavController().navigate(
                        R.id.action_mainFragment_to_soundFragment,
                        bundle,
                        getNavOptionsForDirection()
                    )
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                findNavController().navigate(
                    R.id.action_mainFragment_to_soundFragment,
                    bundle,
                    getNavOptionsForDirection()
                )

            }
        }

        if (interstitialAd != null) {
            interstitialAd?.show(requireActivity())
        } else {
            findNavController().navigate(
                R.id.action_mainFragment_to_soundFragment,
                bundle,
                getNavOptionsForDirection()
            )
        }
    }

    private fun showInterstitial() {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                lifecycleScope.launch {
                    findNavController().navigate(
                        R.id.action_mainFragment_to_settingsFragment,
                        null,
                        getNavOptionsForDirection()
                    )
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                findNavController().navigate(
                    R.id.action_mainFragment_to_settingsFragment,
                    null,
                    getNavOptionsForDirection()
                )

            }
        }

        if (interstitialAd != null) {
            interstitialAd?.show(requireActivity())
        } else {
            findNavController().navigate(
                R.id.action_mainFragment_to_settingsFragment,
                null,
                getNavOptionsForDirection()
            )
        }
    }

    private fun showInterstitial(intent: Intent) {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                requireActivity().startService(intent)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                requireActivity().startService(intent)
            }
        }

        if (interstitialAd != null) {
            interstitialAd?.show(requireActivity())
        } else {
            requireActivity().startService(intent)
        }
    }

    private fun showInAppReview() {
        val manager = ReviewManagerFactory.create(requireActivity())
        val request = manager.requestReviewFlow()

        request.addOnCompleteListener { task: Task<ReviewInfo> ->
            if (task.isSuccessful) {
                val reviewInfo = task.result
                val flow = manager.launchReviewFlow(requireActivity(), reviewInfo)
                flow.addOnCompleteListener {
                    // After review dialog is closed
                    reviewShown = true
//                    requireActivity().finish()  // Close the app
                    showExitPopup()  // Close the app
                }
            } else {
                // If failed to launch, fallback
                Toast.makeText(requireContext(), "Unable to show review popup", Toast.LENGTH_SHORT)
                    .show()
                reviewShown = true
                showExitPopup()
            }
        }
    }

    private fun showExitPopup() {
        val dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.exit_popup)
        dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog.window?.setLayout(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        dialog.show()
        val exit = dialog.findViewById<TextView>(R.id.tvExit)
        val cancel = dialog.findViewById<TextView>(R.id.tvCancel)
        cancel.setOnClickListener {
            dialog.dismiss()
        }
        exit.setOnClickListener {
            dialog.dismiss()
            requireActivity().finish()
        }
    }

    private fun getPrice(){
        val billingClient = BillingClient.newBuilder(requireContext())
            .setListener { _, _ -> }
            .enablePendingPurchases()
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    val params = QueryProductDetailsParams.newBuilder()
                        .setProductList(
                            listOf(
                                QueryProductDetailsParams.Product.newBuilder()
                                    .setProductId("find_device_premium") // Your product ID
                                    .setProductType(BillingClient.ProductType.SUBS)
                                    .build()
                            )
                        ).build()

                    billingClient.queryProductDetailsAsync(params) { result, productDetailsList ->
                        if (result.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                            val offerDetails = productDetailsList[0]
                                .subscriptionOfferDetails?.firstOrNull()

                            val price = offerDetails
                                ?.pricingPhases
                                ?.pricingPhaseList
                                ?.lastOrNull { it.priceAmountMicros > 0L }
                                ?.formattedPrice

                            Log.d("PRICE", "Price is: $price")
                            val prefs = requireContext().getSharedPreferences("Settings", MODE_PRIVATE)
                            prefs.edit { putString("price", price.toString()) }
//                            myPrice = price.toString()
                        }
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                // Retry connection if needed
            }
        })
    }

    private fun checkSubscriptionStatus(context: Context) {
        val billingClient = BillingClient.newBuilder(context)
            .enablePendingPurchases()
            .setListener { _, _ -> }
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    val params = QueryPurchasesParams.newBuilder()
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()

                    billingClient.queryPurchasesAsync(params) { _, purchasesList ->
                        val isSubscribed = purchasesList.any { purchase ->
                            purchase.products.contains("find_device_premium")
                        }
                        savePremiumStatus(isSubscribed)
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                // Optional: handle retry
            }
        })
    }

    private fun savePremiumStatus(isPremium: Boolean) {
        val prefs = requireContext().getSharedPreferences("Settings", Context.MODE_PRIVATE)
        prefs.edit { putBoolean("is_premium", isPremium) }
    }
}