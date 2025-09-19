package com.example.findmydevice.fragments.nav_fragments

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout
import android.widget.RatingBar
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.fragment.findNavController
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.QueryProductDetailsParams
import com.example.findmydevice.R
import com.example.findmydevice.activities.LanguageActivity
import com.example.findmydevice.databinding.DailogRatingBinding
import com.example.findmydevice.databinding.FragmentSettingsBinding
import com.example.findmydevice.utils.Utils.getNavOptionsForDirection
import com.example.findmydevice.utils.Utils.isPremiumUser
import com.example.findmydevice.utils.Utils.isRTL
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import androidx.core.content.edit


class SettingsFragment : Fragment() {

    private lateinit var binding: FragmentSettingsBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentSettingsBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val window: Window? = requireActivity().window
        window?.statusBarColor = ContextCompat.getColor(requireContext(), R.color.white)

        WindowInsetsControllerCompat(window!!, window.decorView).isAppearanceLightStatusBars = true

//        billingManager = BillingManager(requireContext())

        if (requireContext().isPremiumUser()) {
            binding.adView.visibility = View.GONE
        } else {
            MobileAds.initialize(requireContext()) {}
            val adRequest = AdRequest.Builder().build()
            binding.adView.loadAd(adRequest)
        }

        binding.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.llLanguage.setOnClickListener {
            val intent = Intent(requireContext(), LanguageActivity::class.java)
            intent.putExtra("onboarding", false)
            requireActivity().startActivity(intent)
            if (isRTL()) {
                requireActivity().overridePendingTransition(
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
                )
            } else {
                requireActivity().overridePendingTransition(
                    R.anim.slide_in_right,
                    R.anim.slide_out_left
                )
            }
        }

        binding.llPrivacyPolicy.setOnClickListener {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                "https://sites.google.com/view/connect-apps-privacy-policy/home".toUri()
            )
            startActivity(browserIntent)
        }

        binding.llFeedback.setOnClickListener {
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_EMAIL, arrayOf("info@connect-techno.com"))
                putExtra(Intent.EXTRA_SUBJECT, "Feedback")
                type = "message/rfc822" // Mime type for email
            }

            startActivity(sendIntent)
        }

        binding.llRateUs.setOnClickListener {
            showRateDialog(requireContext())
        }

        var pinfo: PackageInfo? = null
        try {
            pinfo = requireContext().packageManager.getPackageInfo(requireContext().packageName, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
//        val versionNumber: Int = pinfo?.versionCode ?: 0
        val versionName: String = pinfo?.versionName ?: ""

        binding.tvVersion.text = versionName

//        initBillingClient()

//        if (requireContext().isPremiumUser()) {
            binding.llPremium.visibility = View.GONE
//        } else {
//            binding.llPremium.visibility = View.VISIBLE
//        }

        binding.llPremium.setOnClickListener {
            getPrice()
            findNavController().navigate(
                R.id.action_settingsFragment_to_purchaseFragment,
                null,
                getNavOptionsForDirection()
            )
        }

        binding.llhowToUse.setOnClickListener {
            findNavController().navigate(
                R.id.action_settingsFragment_to_howToUseFragment,
                null,
                getNavOptionsForDirection()
            )
        }
    }

    private fun showRateDialog(context: Context) {
        val dialog = Dialog(context)
        val dialogBinding: DailogRatingBinding = DailogRatingBinding.inflate(
            LayoutInflater.from(context)
        )
        dialog.setContentView(dialogBinding.root)
        dialog.setCancelable(true)
        dialog.window!!.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window!!.setLayout(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
        )
        dialogBinding.ratingBar.onRatingBarChangeListener =
            RatingBar.OnRatingBarChangeListener { _, rating, b ->
                if (rating == 5.0f || rating == 4.0f) {
                    dialogBinding.ivEmoji.setImageResource(R.drawable.emoji_extra_happy)
                    dialogBinding.btnRatings.text =
                        resources.getString(R.string.rate_on_play_store)
                } else if (rating == 3.0f || rating == 2.0f) {
                    dialogBinding.ivEmoji.setImageResource(R.drawable.emoji_happy)
                    dialogBinding.btnRatings.text = resources.getString(R.string.rate)
                } else {
                    dialogBinding.ivEmoji.setImageResource(R.drawable.emoji_sad)
                    dialogBinding.btnRatings.text = resources.getString(R.string.rate)
                }
                Log.d("rating: ", dialogBinding.ratingBar.rating.toString())
            }
        dialogBinding.btnRatings.setOnClickListener {
            if (dialogBinding.ratingBar.rating > 3.0f) {
                val uri = "market://details?id=${requireContext().packageName}".toUri()
                val goToMarket = Intent(Intent.ACTION_VIEW, uri)
                goToMarket.addFlags(
                    Intent.FLAG_ACTIVITY_NO_HISTORY or
                            Intent.FLAG_ACTIVITY_NEW_DOCUMENT or
                            Intent.FLAG_ACTIVITY_MULTIPLE_TASK
                )
                try {
                    startActivity(goToMarket)
                } catch (_: ActivityNotFoundException) {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            "https://play.google.com/store/apps/details?id=${requireContext().packageName}".toUri()
                        )
                    )
                }
            } else if (dialogBinding.ratingBar.rating > 0 && dialogBinding.ratingBar.rating <= 3.0) {
                val sendIntent: Intent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_EMAIL, arrayOf("info@connect-techno.com"))
                    putExtra(Intent.EXTRA_SUBJECT, "Feedback")
                    type = "message/rfc822" // Mime type for email
                }

                startActivity(sendIntent)
            }
        }

        dialog.show()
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
                            val prefs = requireContext().getSharedPreferences("Settings", Context.MODE_PRIVATE)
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

}