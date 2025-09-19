package com.example.findmydevice.utils

import android.app.AlertDialog
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.BatteryManager
import android.os.Build
import android.os.CountDownTimer
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.RecognizerIntent
import android.util.Log
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat.startActivityForResult
import androidx.core.app.NotificationCompat
import androidx.core.os.HandlerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import com.cesarferreira.clapdetector.library.ClapDetector
import com.example.findmydevice.R
import com.example.findmydevice.activities.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.tensorflow.lite.task.audio.classifier.AudioClassifier
import java.io.IOException
import java.util.Locale
import java.util.Random
import kotlin.jvm.java


class MyService() : Service() {

    private var mp: MediaPlayer? = null
    private var dataSourceFactory: DefaultDataSource.Factory? = null
    private var player: ExoPlayer? = null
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
    private var filesLength = intArrayOf(
        5,
        10,
        30,
        60
    )
    private var vibrator: Vibrator? = null
    private var batteryFlag = false
    private var batterCheck = true
    var appSound = 0
    var appSoundLength = 0
    private var countDownTimer: CountDownTimer? = null
    private var soundFlag = false
    private var vibrationEnable = true
    private var flashLightEnable = true
    private var isFlashlightOn = false
    private var isAlarming = false

    private val AMPLITUDE_DIFF_HIGH = 25000
    private var AMPLITUDE_THRESHOLD = 13000
    private var clapDetectionCounter = 0
    private var mediaRecorder: MediaRecorder? = null
    private lateinit var outputFile: String
    private var mediaPlayer: MediaPlayer? = null
    private var handler: Handler? = null
    private var alreadyPlayed = 0
    private lateinit var audioRecord: AudioRecord

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            Actions.START.toString() -> {
                startMyService()
                SharedRepository.updateDialog(true)
            }

            Actions.STOP.toString() -> {
//                clapDetector.cancel()
                stopForeground(true)
                stopSelf()
                SharedRepository.updateData(false)
                if (handler != null) {
                    handler!!.removeCallbacksAndMessages(null)
                }
            }

            Actions.PAUSE.toString() -> {
//                startAlarm()


//                if (soundFlag) {
//                    if (mp != null && mp!!.isPlaying) {
//                        mp!!.stop()
////                        mp!!.release()
//                        countDownTimer?.cancel()
//                        soundFlag = false
//                    }
//                    if (isFlashlightOn) {
//                        toggleFlashlight()
//                    }
//                }
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    @OptIn(UnstableApi::class)
    @RequiresApi(Build.VERSION_CODES.O)
    private fun startMyService() {

//        startRecording()

        val preferences = applicationContext.getSharedPreferences("Settings", MODE_PRIVATE)
        appSound = preferences.getInt("app_sound", 0)
        appSoundLength = preferences.getInt("app_sound_length", 0)
        vibrationEnable = preferences.getBoolean("app_vibration", true)
        flashLightEnable = preferences.getBoolean("app_flash", true)

        Log.d("app_sound", "app_sound: $appSound")
        val intent = Intent(this, MyService::class.java)
        intent.action = Actions.STOP.toString()
        val pStopSelf = PendingIntent
            .getService(
                this, 0, intent,
                PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

//        val intentActivity = Intent(this, MainActivity::class.java).apply {
//            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//        }

        val intentStopAlarm = Intent(this, MyService::class.java)
        intentStopAlarm.action = Actions.PAUSE.toString()
        val stopAlarm = PendingIntent
            .getService(
                this, 0, intentStopAlarm,
                PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        dataSourceFactory = DefaultDataSource.Factory(this.baseContext)
        player = ExoPlayer.Builder(this.baseContext).build()
        val rawUri = RawResourceDataSource.buildRawResourceUri(files[appSound])
        val mediaItem = MediaItem.fromUri(rawUri)

        player!!.setMediaItem(mediaItem)
        player!!.repeatMode = Player.REPEAT_MODE_ONE
        player!!.prepare()
//        mp = MediaPlayer.create(this.baseContext, files[appSound])
//        playAudio()
//        showDialog()
        startAudioDispatcher()
//        detect()
        val action: NotificationCompat.Action = NotificationCompat.Action(
            R.drawable.clap,  // Icon
            "Shutdown",  // Title
            pStopSelf
        )

        val actionAlarm: NotificationCompat.Action = NotificationCompat.Action(
            R.drawable.shutdown,  // Icon
            "stop Alarm",  // Title
            stopAlarm
        )
        val notification = NotificationCompat.Builder(this, "my_channel")
            .setContentTitle("Clap to find")
            .setSmallIcon(R.drawable.clap)
            .setOngoing(true)
            .addAction(action)
            .build()
        startForeground(1001, notification)

//        this.registerReceiver(this.mBatInfoReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    private fun startAlarm() {
        val intentStopAlarm = Intent(this, MyService::class.java)
        intentStopAlarm.action = Actions.START.toString()
        val stopAlarm = PendingIntent
            .getService(
                this, 0, intentStopAlarm,
                PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        val actionAlarm: NotificationCompat.Action = NotificationCompat.Action(
            R.drawable.shutdown,  // Icon
            "stop Alarm",  // Title
            stopAlarm
        )
        val notification = NotificationCompat.Builder(this, "my_channel_alarm")
            .setContentTitle("Alarm")
            .setSmallIcon(R.drawable.shutdown)
            .setOngoing(true)
            .addAction(actionAlarm)
            .build()
        startForeground(1001, notification)
    }

//    private val clapDetector = ClapDetector()

    @RequiresApi(Build.VERSION_CODES.O)
    private fun startAudioDispatcher() {
        funProcess()
//        clapDetector.detectClapAnd {
//            if (!isAlarming) {
//                isAlarming = true
//            vibrator?.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
//                CoroutineScope(Dispatchers.Main).launch {
//                    playAudio()
//                }
//            modifyText()
//            toggleFlashlight()
//            if (secondsLeft == 0) {
//                secondsLeft = 10
//            }
//            }
//        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun detect() {
        CoroutineScope(Dispatchers.Main).launch {
            startRecording()
            delay(5000)
//            playRecording()
            clapRunnable.run()
        }
//        if(mediaRecorder!!.maxAmplitude >= AMPLITUDE_THRESHOLD){
//            clapDetectionCounter++
//            if(clapDetectionCounter >= 2){
//                clapDetectionCounter = 0
//                CoroutineScope(Dispatchers.Main).launch {
//                    playAudio()
//                }
//            }
//        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun playAudio() {
//        mp = MediaPlayer.create(this.baseContext, files[appSound])
        try {
//            if (mp != null && !mp!!.isPlaying) {
//                mp!!.release()
//                mp = MediaPlayer.create(this, files[appSound])
//            if (mp != null && !mp!!.isPlaying) {
//                val afd = resources.openRawResourceFd(R.raw.air_horn)
//                mp!!.prepare()
//                mp!!.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
//                mp!!.isLooping = true
//                mp!!.start()
//            } else {
//                mp!!.isLooping = true
//                mp!!.start()
//            }
//            mp!!.prepare()
            if (alreadyPlayed >= 1) {
//                val afd = this.baseContext.resources.openRawResourceFd(R.raw.air_horn) ?: return
//                mp!!.setDataSource(afd)
//                mp!!.prepare()
//                mp!!.start()
                player!!.prepare()
                player!!.play()
                player!!.seekTo(filesLength[appSoundLength].toLong())
            } else {
                player!!.play()
                player!!.seekTo(filesLength[appSoundLength].toLong())
//                mp!!.start()
            }
//            mp!!.isLooping = true
//            mp!!.start()
            soundFlag = true
//            }
        } catch (e: IllegalStateException) {
            Log.d("StateException", "playAudio: $e")
        }

        // Define the duration for playback (e.g., 10 seconds)
//        val playbackDuration = 100_000L // 10,000 milliseconds = 10 seconds
        val playbackDuration =
            filesLength[appSoundLength] * 1000L // 10,000 milliseconds = 10 seconds


        countDownTimer = object : CountDownTimer(playbackDuration, 2_000L) {
            override fun onTick(millisUntilFinished: Long) {
                // Optional: Update UI or perform actions every tick
                if (vibrationEnable) {
                    vibrator?.vibrate(
                        VibrationEffect.createOneShot(
                            500,
                            VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                }
                if (flashLightEnable) {
                    toggleFlashlight()
                }
            }

            override fun onFinish() {
                player!!.stop()
//                if (mp != null) {
//                try {
//                    Log.d("mediaPlayer", "onFinish: " + mp!!.isPlaying)
////                    if (mp!!.isPlaying) {
////                        mp!!.stop()
//////                            mp!!.release()
////                        soundFlag = false
                        alreadyPlayed++
////                        if (isFlashlightOn) {
////                            toggleFlashlight()
////                        }
////                    }
//                    isAlarming = false
//                } catch (e: IllegalStateException) {
//                    Log.d("StateException", "onFinish: $e")
//                }
//                finally {
////                    mp!!.release()
//                    mp = null
//                }
            }
//            }
        }.start()

        // Set up CountDownTimer to stop playback after the specified duration
//        batteryFlag = false

        if (flashLightEnable) {
            toggleFlashlight()
        }
    }

    private val mBatInfoReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        @RequiresApi(Build.VERSION_CODES.O)
        override fun onReceive(ctxt: Context?, intent: Intent) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val batteryPct = level * 100 / scale.toFloat()
//            text.text = "$batteryPct%"

            val status: Int = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isCharging: Boolean = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL

            batteryFlag = if (isCharging) {
                false
                //                text.text = "Charging $batteryPct%"
            } else {
                true
                //                vibrator?.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
                //                playAudio()
                //                if (batteryPct < 100) {


                //                    modifyText()
                //                }
                //                text.text = "No Charging"
            }
//
//            if(batteryFlag){
//
//            }
        }
    }

    private fun toggleFlashlight() {
        val cameraManager = getSystemService(CAMERA_SERVICE) as CameraManager
        try {
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                val characteristics = cameraManager.getCameraCharacteristics(id)
                val hasFlash =
                    characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val lensFacing = characteristics.get(CameraCharacteristics.LENS_FACING)
                hasFlash && lensFacing == CameraCharacteristics.LENS_FACING_BACK
            }
            cameraId?.let {
                isFlashlightOn = !isFlashlightOn
                cameraManager.setTorchMode(it, isFlashlightOn)
            }
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    private fun showDialog() {

//        val inflater = LayoutInflater.from(this)
        val inflater = getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater

//        val view = inflater.inflate(R.layout.your_layout, null)
//
        val dialogView = inflater.inflate(R.layout.custom_dialog, null)
        val alertDialog = AlertDialog.Builder(applicationContext)
            .setView(dialogView)
            .create()

        dialogView.findViewById<TextView>(R.id.tvStopAlarm).setOnClickListener {
            // Handle the input
            alertDialog.dismiss()
        }
        alertDialog.setCancelable(false)

        alertDialog.show()
    }

    private fun startRecording() {

        outputFile = "${externalCacheDir?.absolutePath}/recorded_audio.3gp"

        mediaRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setOutputFile(outputFile)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)

            try {
                prepare()
                start()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private val clapRunnable = Runnable {
//        if(mediaRecorder!!.maxAmplitude >= AMPLITUDE_THRESHOLD){
        clapDetectionCounter++
//            if(clapDetectionCounter >= 2){
        clapDetectionCounter = 0
        playRecording()
//            }
//        }
    }

    private fun playRecording() {
        mediaPlayer = MediaPlayer().apply {
            try {
                setDataSource(outputFile)
                prepare()
                start()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }

//        mediaPlayer?.setOnCompletionListener {
//            it.release()
//            mediaPlayer = null
//        }
    }

    private fun funProcess() {
        val preferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val allowClap = preferences.getBoolean("allow_clap", true)
        val allowWhistle = preferences.getBoolean("allow_whistle", false)
        val allowSnap = preferences.getBoolean("allow_snaping", false)
        val isActive = preferences.getBoolean("active", false)


        var audioClassifier: AudioClassifier? = null
        val handlerThread = HandlerThread("backgroundThread")
        handlerThread.start()
        handler = HandlerCompat.createAsync(handlerThread.looper)

        try {
            audioClassifier = AudioClassifier.createFromFile(this, "yamnet.tflite")
        } catch (e: IOException) {
            e.printStackTrace()
            return
        }

        val createInputTensorAudio = audioClassifier.createInputTensorAudio()
        audioRecord = audioClassifier.createAudioRecord()
        val finalAudioClassifier = audioClassifier

        handler!!.post(object : Runnable {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun run() {
                try {
                    audioRecord.startRecording()
                    createInputTensorAudio.load(audioRecord)

                    for (classifications in finalAudioClassifier.classify(createInputTensorAudio)) {
                        for (category in classifications.categories) {
                            val index = category.index
                            val score = category.score

                            if (score > 0.5) {
                                val isClap =
                                    index == 54 || index == 55 || index == 56 || index == 57 || index == 58 || index == 59 || index == 60 || index == 421 || index == 425 || index == 420
                                val isWhistle = index == 35
                                val isSnap = index == 45 // Example snap index, change as needed

                                Log.i(
                                    "SoundCheck",
                                    "Detected: ${category.label}, index=$index, score=$score"
                                )

                                // Strict check: perform action ONLY if detected sound is allowed
                                when {
                                    isClap && allowClap -> {
                                        Log.i("SoundDetected", "Clap detected and allowed.")
                                        CoroutineScope(Dispatchers.Main).launch {
                                            playAudio()
                                        }
                                        //                                        if (isActive && !AlertActivity.ON_SCREEN) {
                                        //                                            AlertActivity.ON_SCREEN = true
                                        //                                            val intent = Intent(this@MyServices, AlertActivity::class.java)
                                        //                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        //                                            startActivity(intent)
                                        //                                        }
                                    }

                                    isWhistle && allowWhistle -> {
                                        Log.i("SoundDetected", "Whistle detected and allowed.")
                                        //                                        if (isActive && !AlertActivity.ON_SCREEN) {
                                        //                                            AlertActivity.ON_SCREEN = true
                                        //                                            val intent = Intent(this@MyServices, AlertActivity::class.java)
                                        //                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        //                                            startActivity(intent)
                                        //                                        }
                                    }

                                    isSnap && allowSnap -> {
                                        Log.i("SoundDetected", "Snap detected and allowed.")
                                        //                                        if (isActive && !AlertActivity.ON_SCREEN) {
                                        //                                            AlertActivity.ON_SCREEN = true
                                        //                                            val intent = Intent(this@MyServices, AlertActivity::class.java)
                                        //                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        //                                            startActivity(intent)
                                        //                                        }
                                    }

                                    else -> {
                                        // Sound detected but not allowed or irrelevant sound
                                        Log.i(
                                            "SoundIgnored",
                                            "Detected sound ignored due to preferences or unknown sound."
                                        )
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("AudioProcessingError", e.message ?: "Unknown error")
                }
                handler!!.postDelayed(this, 500L)
            }
        })
    }


}

enum class Actions {
    START, STOP, PAUSE
}