package com.example.findmydevice.utils

import android.app.Activity
import android.content.Context
import android.os.Build
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.navigation.NavOptions
import com.example.findmydevice.R
import com.google.android.play.core.review.ReviewException
import com.google.android.play.core.review.ReviewManagerFactory
import java.time.LocalDateTime
import java.util.Locale

object Utils {
    @RequiresApi(Build.VERSION_CODES.O)
    fun compareSelectedTimeWithCurrent(context: Context, hour: Int, minute: Int) {
        val currentDateTime = LocalDateTime.now()
        val selectedDateTime = currentDateTime.withHour(hour).withMinute(minute).withSecond(0).withNano(0)

        when {
            selectedDateTime.isBefore(currentDateTime) -> {
                // Selected time is in the past
                Toast.makeText(context, "Selected time is in the past.", Toast.LENGTH_SHORT).show()
            }
            selectedDateTime.isAfter(currentDateTime) -> {
                // Selected time is in the future
                Toast.makeText(context, "Selected time is in the future.", Toast.LENGTH_SHORT).show()
            }
            else -> {
                // Selected time is equal to current time
                Toast.makeText(context, "Selected time is the current time.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun getNavOptionsForDirection(): NavOptions {
        return if (isRTL()) {
            NavOptions.Builder()
                .setEnterAnim(R.anim.slide_in_left)
                .setExitAnim(R.anim.slide_out_right)
                .setPopEnterAnim(R.anim.slide_in_right)
                .setPopExitAnim(R.anim.slide_out_left)
                .build()
        } else {
            NavOptions.Builder()
                .setEnterAnim(R.anim.slide_in_right)
                .setExitAnim(R.anim.slide_out_left)
                .setPopEnterAnim(R.anim.slide_in_left)
                .setPopExitAnim(R.anim.slide_out_right)
                .build()
        }
    }

    fun isRTL(): Boolean {
        return TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == View.LAYOUT_DIRECTION_RTL
    }

    fun Context.isPremiumUser(): Boolean {
        val prefs = getSharedPreferences("Settings", Context.MODE_PRIVATE)
        return prefs.getBoolean("is_premium", false)
    }

    fun showInAppReview(activity: Activity) {
        val manager = ReviewManagerFactory.create(activity)
        manager.requestReviewFlow().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val reviewInfo = task.result
                manager.launchReviewFlow(activity, reviewInfo)
//                val preferences = activity.getSharedPreferences("Settings", MODE_PRIVATE)
//                preferences.edit {
//                    putBoolean("in_app_review", false)
//                }
            } else {
                Log.d("app_review", task.exception.toString())
                (task.exception as ReviewException).errorCode
            }
        }
    }
}