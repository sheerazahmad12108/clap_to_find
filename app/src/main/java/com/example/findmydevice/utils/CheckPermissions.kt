package com.example.findmydevice.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.content.ContextCompat.checkSelfPermission
import com.example.findmydevice.activities.MainActivity
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener

object CheckPermissions {

    fun checkPermissions(context: Context): Boolean {
        var result = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            result = !(
                    checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) != PackageManager.PERMISSION_GRANTED ||
                    checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED)

        } else {
            result = checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        }
        return result
    }

    fun askPermissions(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Dexter.withContext(activity)
                .withPermissions(
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.POST_NOTIFICATIONS
                ).withListener(object : MultiplePermissionsListener {
                    override fun onPermissionsChecked(report: MultiplePermissionsReport?) {
                        if (report?.deniedPermissionResponses?.size!! > 0) {
                            Toast.makeText(
                                activity,
                                "Permission Denied",
                                Toast.LENGTH_LONG
                            ).show()
                            activity.startActivity(Intent(activity, MainActivity::class.java))
                            activity.finish()
                        } else {
                            activity.startActivity(Intent(activity, MainActivity::class.java))
                            activity.finish()
                        }
                    }

                    override fun onPermissionRationaleShouldBeShown(
                        permissions: MutableList<PermissionRequest?>?,
                        token: PermissionToken?
                    ) {

                    }
                }).check()
        } else {
            Dexter.withContext(activity)
                .withPermissions(
                    Manifest.permission.RECORD_AUDIO
                ).withListener(object : MultiplePermissionsListener {
                    override fun onPermissionsChecked(report: MultiplePermissionsReport?) {
                        if (report?.deniedPermissionResponses?.size!! > 0) {
                            Toast.makeText(
                                activity,
                                "Permission Denied",
                                Toast.LENGTH_LONG
                            ).show()
                            activity.startActivity(Intent(activity, MainActivity::class.java))
                            activity.finish()
                        } else {
                            activity.startActivity(Intent(activity, MainActivity::class.java))
                            activity.finish()
                        }

                    }

                    override fun onPermissionRationaleShouldBeShown(
                        permissions: MutableList<PermissionRequest?>?,
                        token: PermissionToken?
                    ) {
                        Toast.makeText(
                            activity,
                            "Permission Check",
                            Toast.LENGTH_LONG
                        )
                            .show()
                    }
                }).check()
        }
    }
}