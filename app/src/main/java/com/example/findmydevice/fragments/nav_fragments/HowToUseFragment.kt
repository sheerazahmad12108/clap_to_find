package com.example.findmydevice.fragments.nav_fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.findmydevice.databinding.FragmentHowToUseBinding
import com.example.findmydevice.utils.Utils.isPremiumUser
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds

class HowToUseFragment : Fragment() {

    private lateinit var binding: FragmentHowToUseBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentHowToUseBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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
    }

}

