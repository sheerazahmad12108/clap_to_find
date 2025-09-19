package com.example.findmydevice.fragments.nav_fragments

import android.annotation.SuppressLint
import android.app.TimePickerDialog
import android.content.Context
import android.content.Context.AUDIO_SERVICE
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.navigation.fragment.findNavController
import com.example.findmydevice.R
import com.example.findmydevice.databinding.FragmentMoreSettingsBinding
import com.example.findmydevice.utils.Actions
import com.example.findmydevice.utils.MyService
import com.example.findmydevice.utils.VolumeObserver
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import java.util.Calendar
import java.util.Locale


class MoreSettingsFragment : Fragment() {

    private lateinit var binding: FragmentMoreSettingsBinding
    private var soundSensitivity: Int = 0
    private var appSchedule: Boolean = false
    private var selectedHourStart = 0
    private var selectedMinuteStart = 0
    private var selectedHourEnd = 0
    private var selectedMinuteEnd = 0
    private var appSoundLength = 0
    private lateinit var audioManager: AudioManager
    private lateinit var volumeObserver: VolumeObserver
    private lateinit var preferences: SharedPreferences
    private var positionSelected: Int = 0
    private var language: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentMoreSettingsBinding.inflate(layoutInflater, container, false)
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

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("DefaultLocale")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        MobileAds.initialize(requireContext()) {}
        val adRequest = AdRequest.Builder().build()
        binding.adView.loadAd(adRequest)

        soundSensitivity = preferences.getInt("app_sound_sensitivity", 0)
        appSchedule = preferences.getBoolean("app_schedule", false)
        selectedHourStart = preferences.getInt("schedule_start_hour", 0)
        selectedMinuteStart = preferences.getInt("schedule_start_minute", 0)
        selectedHourEnd = preferences.getInt("schedule_end_hour", 0)
        selectedMinuteEnd = preferences.getInt("schedule_end_minute", 0)
        appSoundLength = preferences.getInt("app_sound_length", 0)


        val formattedTimeStart = String.format("%02d:%02d", selectedHourStart, selectedMinuteStart)
        binding.btnStart.text = formattedTimeStart

        val formattedTimeEnd = String.format("%02d:%02d", selectedHourEnd, selectedMinuteEnd)
        binding.btnEnd.text = formattedTimeEnd

        binding.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }

        when (soundSensitivity) {
            0 -> {
                binding.ivSensitivityVeryHighSelect.setColorFilter(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.custom_green
                    ), android.graphics.PorterDuff.Mode.SRC_IN
                )
            }

            1 -> {
                binding.ivSensitivityHighSelect.setColorFilter(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.custom_green
                    ), android.graphics.PorterDuff.Mode.SRC_IN
                )
            }

            2 -> {
                binding.ivSensitivityAverageSelect.setColorFilter(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.custom_green
                    ), android.graphics.PorterDuff.Mode.SRC_IN
                )
            }
        }

        when (appSoundLength) {
            0 -> {
                binding.tvFiveSecond.setBackgroundResource(R.drawable.selected_bg)
                binding.tvFiveSecond.setTextColor(resources.getColor(R.color.white,null))

                binding.tvSeconds.text = resources.getString(R.string.five_seconds)
            }

            1 -> {
                binding.tvTenSeconds.setBackgroundResource(R.drawable.selected_bg)
                binding.tvTenSeconds.setTextColor(resources.getColor(R.color.white,null))

                binding.tvSeconds.text = resources.getString(R.string.ten_seconds)
            }

            2 -> {
                binding.tvThirtySeconds.setBackgroundResource(R.drawable.selected_bg)
                binding.tvThirtySeconds.setTextColor(resources.getColor(R.color.white,null))

                binding.tvSeconds.text = resources.getString(R.string.thirty_seconds)
            }

            3 -> {
                binding.tvOneMinute.setBackgroundResource(R.drawable.selected_bg)
                binding.tvOneMinute.setTextColor(resources.getColor(R.color.white,null))

                binding.tvSeconds.text = resources.getString(R.string.one_minute)
            }
        }

        binding.llVeryHigh.setOnClickListener {
            soundSensitivity = 0
            preferences.edit { putInt("app_sound_sensitivity", soundSensitivity) }
            binding.ivSensitivityVeryHighSelect.setColorFilter(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.custom_green
                ), android.graphics.PorterDuff.Mode.SRC_IN
            )
            binding.ivSensitivityHighSelect.setColorFilter(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.white
                ), android.graphics.PorterDuff.Mode.SRC_IN
            )
            binding.ivSensitivityAverageSelect.setColorFilter(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.white
                ), android.graphics.PorterDuff.Mode.SRC_IN
            )

        }

        binding.llHigh.setOnClickListener {
            soundSensitivity = 1
            preferences.edit { putInt("app_sound_sensitivity", soundSensitivity) }
            binding.ivSensitivityHighSelect.setColorFilter(
                ContextCompat.getColor(
                    context,
                    R.color.custom_green
                ), android.graphics.PorterDuff.Mode.SRC_IN
            )
            binding.ivSensitivityVeryHighSelect.setColorFilter(
                ContextCompat.getColor(
                    context,
                    R.color.white
                ), android.graphics.PorterDuff.Mode.SRC_IN
            )
            binding.ivSensitivityAverageSelect.setColorFilter(
                ContextCompat.getColor(
                    context,
                    R.color.white
                ), android.graphics.PorterDuff.Mode.SRC_IN
            )

        }

        binding.llAverage.setOnClickListener {
            soundSensitivity = 2
            preferences.edit { putInt("app_sound_sensitivity", soundSensitivity) }
            binding.ivSensitivityAverageSelect.setColorFilter(
                ContextCompat.getColor(
                    context,
                    R.color.custom_green
                ), android.graphics.PorterDuff.Mode.SRC_IN
            )
            binding.ivSensitivityHighSelect.setColorFilter(
                ContextCompat.getColor(
                    context,
                    R.color.white
                ), android.graphics.PorterDuff.Mode.SRC_IN
            )
            binding.ivSensitivityVeryHighSelect.setColorFilter(
                ContextCompat.getColor(
                    context,
                    R.color.white
                ), android.graphics.PorterDuff.Mode.SRC_IN
            )

        }

        if (appSchedule) {
            binding.toggleSchedule.isOn = true
            binding.toggleSchedule.colorOn =
                resources.getColor(R.color.custom_green, null)
            binding.toggleSchedule.colorOff = resources.getColor(R.color.white, null)
            binding.llScheduleTimer.visibility = View.VISIBLE
        } else {
            binding.toggleSchedule.isOn = false
            binding.toggleSchedule.colorOn =
                resources.getColor(R.color.white, null)
            binding.toggleSchedule.colorOff =
                resources.getColor(R.color.toggle_color_on_bg, null)
            binding.llScheduleTimer.visibility = View.GONE
        }

        binding.toggleSchedule.setOnToggledListener { _, isOn ->
            if (isOn) {
                binding.toggleSchedule.colorOn =
                    resources.getColor(R.color.custom_green, null)
                binding.toggleSchedule.colorOff = resources.getColor(R.color.white, null)
                preferences.edit { putBoolean("app_schedule", true) }
                binding.llScheduleTimer.visibility = View.VISIBLE
            } else {
                binding.toggleSchedule.colorOn =
                    resources.getColor(R.color.white, null)
                binding.toggleSchedule.colorOff =
                    resources.getColor(R.color.toggle_color_on_bg, null)
                preferences.edit { putBoolean("app_schedule", false) }
                binding.llScheduleTimer.visibility = View.GONE
            }
        }

        binding.btnStart.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePickerDialog = TimePickerDialog(
                requireContext(),
                { _, selectedHour, selectedMinute ->
                    this.selectedHourStart = selectedHour
                    this.selectedMinuteStart = selectedMinute
                    val formattedTime = String.format("%02d:%02d", selectedHour, selectedMinute)
                    binding.btnStart.text = formattedTime
                    preferences.edit { putInt("schedule_start_hour", selectedHour) }
                    preferences.edit { putInt("schedule_start_minute", selectedMinute) }
                },
                hour,
                minute,
                true
            )
            timePickerDialog.show()
        }

        binding.btnEnd.setOnClickListener {
//            Utils.compareSelectedTimeWithCurrent(requireContext(),selectedHourStart,selectedMinuteStart)
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePickerDialog = TimePickerDialog(
                requireContext(),
                { _, selectedHour, selectedMinute ->
                    this.selectedHourEnd = selectedHour
                    this.selectedMinuteEnd = selectedMinute
                    val formattedTime = String.format("%02d:%02d", selectedHour, selectedMinute)
                    binding.btnEnd.text = formattedTime
                    preferences.edit { putInt("schedule_end_hour", selectedHour) }
                    preferences.edit { putInt("schedule_end_minute", selectedMinute) }
                },
                hour,
                minute,
                true
            )
            timePickerDialog.show()
        }

        binding.tvFiveSecond.setOnClickListener {

            appSoundLength = 0
            binding.tvSeconds.text = resources.getString(R.string.five_seconds)

            binding.tvFiveSecond.setBackgroundResource(R.drawable.selected_bg)
            binding.tvFiveSecond.setTextColor(resources.getColor(R.color.white))

            binding.tvTenSeconds.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvTenSeconds.setTextColor(resources.getColor(R.color.black))

            binding.tvThirtySeconds.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvThirtySeconds.setTextColor(resources.getColor(R.color.black))

            binding.tvOneMinute.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvOneMinute.setTextColor(resources.getColor(R.color.black))

            preferences.edit { putInt("app_sound_length", appSoundLength) }
            preferences.edit {
                putBoolean("app_activate", false)
            }
            val intent = Intent(requireContext(), MyService::class.java)
            intent.action = Actions.STOP.toString()
            requireActivity().startService(intent)

        }

        binding.tvTenSeconds.setOnClickListener {

            appSoundLength = 1
            binding.tvSeconds.text = resources.getString(R.string.ten_seconds)

            binding.tvFiveSecond.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvFiveSecond.setTextColor(resources.getColor(R.color.black))

            binding.tvTenSeconds.setBackgroundResource(R.drawable.selected_bg)
            binding.tvTenSeconds.setTextColor(resources.getColor(R.color.white))

            binding.tvThirtySeconds.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvThirtySeconds.setTextColor(resources.getColor(R.color.black))

            binding.tvOneMinute.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvOneMinute.setTextColor(resources.getColor(R.color.black,null))

            preferences.edit { putInt("app_sound_length", appSoundLength) }
            preferences.edit {
                putBoolean("app_activate", false)
            }
            val intent = Intent(requireContext(), MyService::class.java)
            intent.action = Actions.STOP.toString()
            requireActivity().startService(intent)

        }

        binding.tvThirtySeconds.setOnClickListener {

            appSoundLength = 2
            binding.tvSeconds.text = resources.getString(R.string.thirty_seconds)

            binding.tvFiveSecond.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvFiveSecond.setTextColor(resources.getColor(R.color.black))

            binding.tvTenSeconds.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvTenSeconds.setTextColor(resources.getColor(R.color.black))

            binding.tvThirtySeconds.setBackgroundResource(R.drawable.selected_bg)
            binding.tvThirtySeconds.setTextColor(resources.getColor(R.color.white))

            binding.tvOneMinute.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvOneMinute.setTextColor(resources.getColor(R.color.black))

            preferences.edit { putInt("app_sound_length", appSoundLength) }

            preferences.edit {
                putBoolean("app_activate", false)
            }
            val intent = Intent(requireContext(), MyService::class.java)
            intent.action = Actions.STOP.toString()
            requireActivity().startService(intent)

        }

        binding.tvOneMinute.setOnClickListener {

            appSoundLength = 3
            binding.tvSeconds.text = resources.getString(R.string.one_minute)

            binding.tvFiveSecond.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvFiveSecond.setTextColor(resources.getColor(R.color.black))

            binding.tvTenSeconds.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvTenSeconds.setTextColor(resources.getColor(R.color.black))

            binding.tvThirtySeconds.setBackgroundResource(R.drawable.unselected_bg)
            binding.tvThirtySeconds.setTextColor(resources.getColor(R.color.black))

            binding.tvOneMinute.setBackgroundResource(R.drawable.selected_bg)
            binding.tvOneMinute.setTextColor(resources.getColor(R.color.white))

            preferences.edit { putInt("app_sound_length", appSoundLength) }

            preferences.edit {
                putBoolean("app_activate", false)
            }
            val intent = Intent(requireContext(), MyService::class.java)
            intent.action = Actions.STOP.toString()
            requireActivity().startService(intent)

        }

        volumeAdjust()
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

}