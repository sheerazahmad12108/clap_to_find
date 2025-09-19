package com.example.findmydevice.utils

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocalHelper {
    fun setLocale(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = Configuration()
        config.setLocale(locale)
        config.setLayoutDirection(locale) // RTL support

        return context.createConfigurationContext(config)
    }
}