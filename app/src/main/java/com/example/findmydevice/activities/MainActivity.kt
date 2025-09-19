package com.example.findmydevice.activities

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.Window
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.QueryPurchasesParams
import com.example.findmydevice.R
import com.example.findmydevice.databinding.ActivityMainBinding
import com.example.findmydevice.utils.Actions
import com.example.findmydevice.utils.MyService
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE
import com.google.android.play.core.install.model.UpdateAvailability
import java.util.Locale


class MainActivity : AppCompatActivity() {

    val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    private lateinit var navHostFragment: NavHostFragment
    private lateinit var navController: NavController
    private lateinit var preferences: android.content.SharedPreferences
    private var positionSelected: Int = 0
    private var languageSelected: String = ""

    private lateinit var appUpdateManager: AppUpdateManager
    private val MY_REQUEST_CODE = 123

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferences = getSharedPreferences("Settings", MODE_PRIVATE)
        val window: Window? = window
        window?.setStatusBarColor(ContextCompat.getColor(this, R.color.my_statusbar_color))

//        val preferences = getSharedPreferences("Settings", MODE_PRIVATE)
        positionSelected = preferences.getInt("app_position", 0)
        languageSelected = preferences.getString("app_lang", "")!!

        setLocale(languageSelected, positionSelected)

        // Initialize the AppUpdateManager
        appUpdateManager = AppUpdateManagerFactory.create(this)

//        if (Locale.getDefault().layoutDirection == View.LAYOUT_DIRECTION_RTL) {
//            window!!.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL
//        } else {
//            window!!.decorView.layoutDirection = View.LAYOUT_DIRECTION_LTR
//        }

        setContentView(binding.root)

//        checkSubscriptionStatus(this)

        window?.statusBarColor = ContextCompat.getColor(this, R.color.status_bar)

        WindowInsetsControllerCompat(window!!, window.decorView).isAppearanceLightStatusBars = true

        checkForAppUpdate()

//        bottomNav = binding.bottomNav
        // Find the NavController
        navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment_activity_main) as NavHostFragment
        navController = navHostFragment.navController
        // Set up Bottom Navigation Bar with NavController
//        bottomNav.setupWithNavController(navController)
        // Enhance user experience by clearing the back stack
//        bottomNavItemChangeListener(bottomNav)

//        binding.tvMain.setOnClickListener {

//        }
//
//        binding.btnAskPermission.setOnClickListener {
//            CheckPermissions.askPermissions(this@MainActivity)
//        }

    }

    override fun onResume() {
        super.onResume()
    }

    override fun onPause() {
        super.onPause()
        Log.d("activityLifeCycle", "onPause: ")
    }

    override fun onStop() {
        super.onStop()
        Log.d("activityLifeCycle", "onStop: ")
//        preferences.edit {
//            putBoolean("app_activate", false)
//        }
//
//        val intent = Intent(this@MainActivity, MyService::class.java)
//        intent.action = Actions.STOP.toString()
//        startService(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("activityLifeCycle", "onDestroy: ")

        preferences.edit {
            putBoolean("app_activate", false)
        }

        val intent = Intent(this@MainActivity, MyService::class.java)
        intent.action = Actions.STOP.toString()
        startService(intent)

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

    // Function to check for updates
    private fun checkForAppUpdate() {
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo: AppUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                && appUpdateInfo.isUpdateTypeAllowed(IMMEDIATE)
            ) {
                // Request the update
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    IMMEDIATE,
                    this,
                    MY_REQUEST_CODE
                )
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == MY_REQUEST_CODE) {
            when (resultCode) {
                Activity.RESULT_OK -> {
                    Toast.makeText(
                        this,
                        resources.getString(R.string.update_app_started),
                        Toast.LENGTH_SHORT
                    ).show()
                    // Update accepted, app will be updated in the background
                }

                Activity.RESULT_CANCELED -> {
                    // Update canceled by the user
                }

                ActivityResult.RESULT_IN_APP_UPDATE_FAILED -> {
                    // Update failed, handle the error
                }
            }
        }
        super.onActivityResult(requestCode, resultCode, data)
    }



}