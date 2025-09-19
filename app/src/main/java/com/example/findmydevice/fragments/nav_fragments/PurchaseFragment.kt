package com.example.findmydevice.fragments.nav_fragments

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.fragment.findNavController
import com.example.findmydevice.R
import com.example.findmydevice.databinding.FragmentPurchaseBinding
import com.example.findmydevice.utils.BillingManager


class PurchaseFragment : Fragment() {

    private lateinit var binding: FragmentPurchaseBinding

    private lateinit var billingManager: BillingManager
    private lateinit var price: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentPurchaseBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val window: Window? = requireActivity().window
        window?.statusBarColor = ContextCompat.getColor(requireContext(), R.color.white)

        WindowInsetsControllerCompat(window!!, window.decorView).isAppearanceLightStatusBars = true

        billingManager = BillingManager(requireContext())
        val preferences = requireContext().getSharedPreferences("Settings", MODE_PRIVATE)
        price = preferences.getString("price", "").toString()
        Log.d("App_purchase_Price", price)

        binding.tvTry3Days.text = resources.getString(R.string.try_3_days,price)

        binding.ivClose.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.tvPrivacy.setOnClickListener {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                "https://sites.google.com/view/connect-apps-privacy-policy/home".toUri()
            )
            startActivity(browserIntent)
        }

        binding.tvTermsUse.setOnClickListener {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                "https://sites.google.com/view/connect-apps-term-conditions/home".toUri()
            )
            startActivity(browserIntent)
        }

        binding.tvStartTrail.setOnClickListener {
            billingManager.launchPurchase(requireActivity())
        }

    }

}