package com.example.findmydevice.fragments.nav_fragments

import android.content.Context
import android.content.Context.AUDIO_SERVICE
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.findmydevice.R
import com.example.findmydevice.adapters.SoundAdapter
import com.example.findmydevice.databinding.FragmentSoundBinding
import com.example.findmydevice.model.SoundItem
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import com.example.findmydevice.utils.Actions
import com.example.findmydevice.utils.MyService
import com.example.findmydevice.utils.VolumeObserver
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class SoundFragment : Fragment() {

    private lateinit var binding: FragmentSoundBinding
    private lateinit var adapter: SoundAdapter
    private var list = ArrayList<SoundItem>()
    private var appSound = 0
    private var mp: MediaPlayer? = null
    private var files = intArrayOf(
        R.raw.air_horn,
        R.raw.jingle_bells,
        R.raw.spooky_holloween,
        R.raw.gun_fire,
        R.raw.piano,
        R.raw.cow,
        R.raw.police_siren,
        R.raw.lion_roar,
        R.raw.i_am_here,
        R.raw.train_horn,
        R.raw.telephone_ring,
        R.raw.ambulance_siren,
    )
    private var soundFlag = false
    private var play = false
    private var interstitialAd: InterstitialAd? = null
    private var positionSelected: Int = 0
    var isPaused = false

    private var soundSensitivity: Int = 0
    private var appSchedule: Boolean = false
    private var selectedHourStart = 0
    private var selectedMinuteStart = 0
    private var selectedHourEnd = 0
    private var selectedMinuteEnd = 0
    private var appSoundLength = 0
    private var appFlash: Boolean = true
    private var appVibration: Boolean = true
    private lateinit var audioManager: AudioManager
    private lateinit var volumeObserver: VolumeObserver

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentSoundBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        positionSelected = arguments?.getInt("position") ?: 0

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

//        adapter = SoundAdapter()
        getList()

        val preferences = requireContext().getSharedPreferences("Settings", MODE_PRIVATE)
        appSound = preferences.getInt("app_sound", 0)
        soundSensitivity = preferences.getInt("app_sound_sensitivity", 0)
        appSchedule = preferences.getBoolean("app_schedule", false)
        selectedHourStart = preferences.getInt("schedule_start_hour", 0)
        selectedMinuteStart = preferences.getInt("schedule_start_minute", 0)
        selectedHourEnd = preferences.getInt("schedule_end_hour", 0)
        selectedMinuteEnd = preferences.getInt("schedule_end_minute", 0)
        appSoundLength = preferences.getInt("app_sound_length", 0)
        appFlash = preferences.getBoolean("app_flash", true)
        appVibration = preferences.getBoolean("app_vibration", true)
        binding.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }
//        mp = MediaPlayer.create(requireContext(), files[appSound])
        binding.ivSoundIcon.setImageResource(list[positionSelected].ivSoundItem)
//        binding.rvSounds.layoutManager = GridLayoutManager(requireContext(), 3)
//        binding.rvSounds.adapter = adapter
////        adapter.updateList(list)
//        adapter.updatePosition(appSound)
//        adapter.onItemClick(onItemClick = object : SoundAdapter.OnItemClick {
//            override fun onItemClick(position: Int) {
//                adapter.updatePosition(position)
//                appSound = position
//                if (soundFlag) {
//                    if (mp != null && mp!!.isPlaying) {
//                        mp!!.stop()
//                        soundFlag = false
//                    }
//                }
//                playSound()
//            }
//
//        })

//        binding.tvApply.setOnClickListener {
//            val app_activate = preferences.getBoolean("app_activate", false)
//            preferences.edit { putInt("app_sound", appSound) }
//            if (app_activate) {
//                preferences.edit {
//                    putBoolean("app_activate", false)
//                }
//                val intent = Intent(requireContext(), MyService::class.java)
//                intent.action = Actions.STOP.toString()
//                requireActivity().startService(intent)
//            }
//
////            mp!!.release()
////
////            val intentStart = Intent(requireContext(), MyService::class.java)
////            intentStart.action = Actions.START.toString()
////            requireActivity().startService(intentStart)
////            findNavController().popBackStack()
//            showInterstitial()
//        }

        binding.ivPlayPause.setOnClickListener {
            handlePlayPause()
//            if(play){
//                mp!!.pause()
//            } else {
//                if (soundFlag) {
//                    if (mp != null && mp!!.isPlaying) {
//                        mp!!.stop()
//                        soundFlag = false
//                    }
//                }
//                playSound()
//            }
        }

        binding.ivSoundIcon.setOnClickListener {
            if (mp == null) {
                mp = MediaPlayer.create(requireContext(), files[positionSelected])
                mp?.setOnCompletionListener {
                    mp?.release()
                    mp = null
                    isPaused = false
                }
                mp?.start()
            } else {
                mp?.start()
            }
        }

        when (soundSensitivity) {
            0 -> {
                binding.tvLow.setBackgroundResource(R.drawable.selected_bg_new)
                binding.tvLow.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            }

            1 -> {
                binding.tvMedium.setBackgroundResource(R.drawable.selected_bg_new)
                binding.tvMedium.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.white
                    )
                )
            }

            2 -> {
                binding.tvHigh.setBackgroundResource(R.drawable.selected_bg_new)
                binding.tvHigh.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            }
        }

        binding.tvLow.setOnClickListener {
            soundSensitivity = 0
            binding.tvLow.setBackgroundResource(R.drawable.selected_bg_new)
            binding.tvLow.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))

            binding.tvMedium.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvMedium.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvHigh.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvHigh.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )
        }

        binding.tvMedium.setOnClickListener {
            soundSensitivity = 1
            binding.tvLow.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvLow.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvMedium.setBackgroundResource(R.drawable.selected_bg_new)
            binding.tvMedium.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))

            binding.tvHigh.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvHigh.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )
        }

        binding.tvHigh.setOnClickListener {
            soundSensitivity = 2
            binding.tvLow.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvLow.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvMedium.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvMedium.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvHigh.setBackgroundResource(R.drawable.selected_bg_new)
            binding.tvHigh.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        }

        when (appSoundLength) {
            0 -> {
                binding.tvFiveSecond.setBackgroundResource(R.drawable.selected_bg_new)
                binding.tvFiveSecond.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.white
                    )
                )
            }

            1 -> {
                binding.tvTenSeconds.setBackgroundResource(R.drawable.selected_bg_new)
                binding.tvTenSeconds.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.white
                    )
                )
            }

            2 -> {
                binding.tvThirtySeconds.setBackgroundResource(R.drawable.selected_bg_new)
                binding.tvThirtySeconds.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.white
                    )
                )
            }

            3 -> {
                binding.tvOneMinute.setBackgroundResource(R.drawable.selected_bg_new)
                binding.tvOneMinute.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.white
                    )
                )
            }
        }

        binding.tvFiveSecond.setOnClickListener {
            appSoundLength = 0
            binding.tvSeconds.text = resources.getString(R.string.five_seconds)
            binding.tvFiveSecond.setBackgroundResource(R.drawable.selected_bg_new)
            binding.tvFiveSecond.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.white
                )
            )

            binding.tvTenSeconds.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvTenSeconds.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvThirtySeconds.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvThirtySeconds.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvOneMinute.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvOneMinute.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )
        }

        binding.tvTenSeconds.setOnClickListener {
            appSoundLength = 1
            binding.tvSeconds.text = resources.getString(R.string.ten_seconds)
            binding.tvFiveSecond.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvFiveSecond.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvTenSeconds.setBackgroundResource(R.drawable.selected_bg_new)
            binding.tvTenSeconds.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.white
                )
            )

            binding.tvThirtySeconds.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvThirtySeconds.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvOneMinute.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvOneMinute.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )
        }

        binding.tvThirtySeconds.setOnClickListener {
            appSoundLength = 2
            binding.tvSeconds.text = resources.getString(R.string.thirty_seconds)
            binding.tvFiveSecond.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvFiveSecond.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvTenSeconds.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvTenSeconds.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvThirtySeconds.setBackgroundResource(R.drawable.selected_bg_new)
            binding.tvThirtySeconds.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.white
                )
            )

            binding.tvOneMinute.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvOneMinute.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )
        }

        binding.tvOneMinute.setOnClickListener {
            appSoundLength = 3
            binding.tvSeconds.text = resources.getString(R.string.one_minute)
            binding.tvFiveSecond.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvFiveSecond.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvTenSeconds.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvTenSeconds.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvThirtySeconds.setBackgroundResource(R.drawable.unselected_bg_new)
            binding.tvThirtySeconds.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                )
            )

            binding.tvOneMinute.setBackgroundResource(R.drawable.selected_bg_new)
            binding.tvOneMinute.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.white
                )
            )
        }

        if (appFlash) {
            binding.toggleFlash.isOn = true
            binding.toggleFlash.colorOn =
                resources.getColor(R.color.custom_green, null)
            binding.toggleFlash.colorOff = resources.getColor(R.color.white, null)
        } else {
            binding.toggleFlash.isOn = false
            binding.toggleFlash.colorOn =
                resources.getColor(R.color.white, null)
            binding.toggleFlash.colorOff =
                resources.getColor(R.color.toggle_color_on_bg, null)
        }

        if (appVibration) {
            binding.toggleVibration.isOn = true
            binding.toggleVibration.colorOn =
                resources.getColor(R.color.custom_green, null)
            binding.toggleVibration.colorOff = resources.getColor(R.color.white, null)
        } else {
            binding.toggleVibration.isOn = false
            binding.toggleVibration.colorOn =
                resources.getColor(R.color.white, null)
            binding.toggleVibration.colorOff =
                resources.getColor(R.color.toggle_color_on_bg, null)
        }

        binding.toggleFlash.setOnToggledListener { _, isOn ->
            if (isOn) {
                binding.toggleFlash.colorOn =
                    resources.getColor(R.color.custom_green, null)
                binding.toggleFlash.colorOff = resources.getColor(R.color.white, null)
                appFlash = true
//                preferences.edit { putBoolean("app_flash", true) }
//                preferences.edit {
//                    putBoolean("app_activate", false)
//                }
//                val intent = Intent(requireContext(), MyService::class.java)
//                intent.action = Actions.STOP.toString()
//                requireActivity().startService(intent)

            } else {
                binding.toggleFlash.colorOn =
                    resources.getColor(R.color.white, null)
                binding.toggleFlash.colorOff =
                    resources.getColor(R.color.toggle_color_on_bg, null)
                appFlash = false
//                preferences.edit { putBoolean("app_flash", false) }
//                preferences.edit {
//                    putBoolean("app_activate", false)
//                }
//                val intent = Intent(requireContext(), MyService::class.java)
//                intent.action = Actions.STOP.toString()
//                requireActivity().startService(intent)
            }
        }

        binding.toggleVibration.setOnToggledListener { _, isOn ->
            if (isOn) {
                binding.toggleVibration.colorOn =
                    resources.getColor(R.color.custom_green, null)
                binding.toggleVibration.colorOff = resources.getColor(R.color.white, null)
//                preferences.edit { putBoolean("app_vibration", true) }
                appVibration = true

            } else {
                binding.toggleVibration.colorOn =
                    resources.getColor(R.color.white, null)
                binding.toggleVibration.colorOff =
                    resources.getColor(R.color.toggle_color_on_bg, null)
//                preferences.edit { putBoolean("app_vibration", false) }
                appVibration = false
            }
        }

        volumeAdjust()

        binding.tvApply.setOnClickListener {
            preferences.edit { putInt("app_sound_length", appSoundLength) }
            preferences.edit { putInt("app_sound_sensitivity", soundSensitivity) }
            preferences.edit { putInt("app_sound", positionSelected) }
            preferences.edit { putBoolean("app_flash", appFlash) }
            preferences.edit { putBoolean("app_vibration", appVibration) }
            preferences.edit {
                putBoolean("app_activate", false)
            }
            val intent = Intent(requireContext(), MyService::class.java)
            intent.action = Actions.STOP.toString()
            requireActivity().startService(intent)
            findNavController().popBackStack()
//            showInterstitial()
        }
    }

    private fun getList() {
        list.clear()
        list.add(SoundItem(R.drawable.sound, resources.getString(R.string.stream_air_horn)))
        list.add(SoundItem(R.drawable.bell, resources.getString(R.string.jingle_bell)))
        list.add(
            SoundItem(
                R.drawable.halloween,
                resources.getString(R.string.spooky_halloween)
            )
        )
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

    private fun playSound() {
        play = true
        playPauseIcon()
        if (mp != null && !mp!!.isPlaying) {
            mp!!.release()
            mp = MediaPlayer.create(requireContext(), files[positionSelected])
            mp!!.start()
            soundFlag = true
            mp!!.setOnCompletionListener {
                play = false
                playPauseIcon()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (mp != null) {
            mp!!.release()
            mp = null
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

    private fun playPauseIcon() {
        if (play) {
            binding.ivPlayPause.setImageResource(R.drawable.pause_icon)
        } else {
            binding.ivPlayPause.setImageResource(R.drawable.play_icon)
        }
    }

    fun playAudio(context: Context) {
        if (mp == null) {
            mp = MediaPlayer.create(context, files[positionSelected])
            mp?.setOnCompletionListener {
                Log.d("MediaPlayer", "Playback complete")
                mp?.release()
                mp = null
                isPaused = false
            }
        }

        if (isPaused) {
            mp?.start()  // Resume
            isPaused = false
        } else {
            mp?.start()  // Start from beginning
        }
    }

    fun pauseAudio() {
        mp?.let {
            if (it.isPlaying) {
                it.pause()
                isPaused = true
            }
        }
    }

    private fun handlePlayPause() {
        if (mp == null) {
            mp = MediaPlayer.create(requireContext(), files[positionSelected])
            mp?.setOnCompletionListener {
                binding.ivPlayPause.setImageResource(R.drawable.play_icon)
                mp?.release()
                mp = null
                isPaused = false
            }
            mp?.start()
            binding.ivPlayPause.setImageResource(R.drawable.pause_icon)
        } else {
            if (mp!!.isPlaying) {
                mp?.pause()
                isPaused = true
                binding.ivPlayPause.setImageResource(R.drawable.play_icon)
            } else if (isPaused) {
                mp?.start()
                isPaused = false
                binding.ivPlayPause.setImageResource(R.drawable.pause_icon)
            }
        }
    }

    private fun volumeAdjust() {
        // Get AudioManager
        audioManager = requireContext().getSystemService(AUDIO_SERVICE) as AudioManager
        volumeObserver = VolumeObserver(requireContext()) { newVolume ->
            binding.seekbar.progress = newVolume
        }
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
//        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

        binding.seekbar.max = maxVolume
//        binding.seekbar.progress = currentVolume

        binding.seekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        binding.seekbar.progress = currentVolume

        // Register observer
        requireContext().contentResolver.registerContentObserver(
            android.provider.Settings.System.CONTENT_URI,
            true,
            volumeObserver
        )
    }

    override fun onPause() {
        super.onPause()
        requireContext().contentResolver.unregisterContentObserver(volumeObserver)
    }

}