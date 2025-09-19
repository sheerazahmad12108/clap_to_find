package com.example.findmydevice.utils

import android.content.Context
import com.example.findmydevice.R
import com.example.findmydevice.model.LanguageItem

object LanguageList {
    fun getLanguageList(context: Context): ArrayList<LanguageItem> {
        val list = ArrayList<LanguageItem>()
        list.add(LanguageItem(R.drawable.english, context.resources.getString(R.string.english)))
        list.add(LanguageItem(R.drawable.arabic, context.resources.getString(R.string.arabic)))
        list.add(LanguageItem(R.drawable.china, context.resources.getString(R.string.chinese)))
//        list.add(LanguageItem(R.drawable.france, context.resources.getString(R.string.french)))
//        list.add(LanguageItem(R.drawable.japan, context.resources.getString(R.string.japanese)))
//        list.add(LanguageItem(R.drawable.germany, context.resources.getString(R.string.dutch)))
//        list.add(LanguageItem(R.drawable.poland, context.resources.getString(R.string.polish)))
//        list.add(LanguageItem(R.drawable.norway, context.resources.getString(R.string.norwegian)))
//        list.add(LanguageItem(R.drawable.hindi, context.resources.getString(R.string.hindi)))
//        list.add(LanguageItem(R.drawable.romania, context.resources.getString(R.string.romanian)))
//        list.add(LanguageItem(R.drawable.italy, context.resources.getString(R.string.italian)))
//        list.add(LanguageItem(R.drawable.indonasia, context.resources.getString(R.string.indonesian)))
        list.add(LanguageItem(R.drawable.pakistan, context.resources.getString(R.string.urdu)))
//        list.add(LanguageItem(R.drawable.malay, context.resources.getString(R.string.malay)))
//        list.add(LanguageItem(R.drawable.korean, context.resources.getString(R.string.korean)))
//        list.add(LanguageItem(R.drawable.russian, context.resources.getString(R.string.russian)))
//        list.add(LanguageItem(R.drawable.turkish, context.resources.getString(R.string.turkish)))
//        list.add(LanguageItem(R.drawable.english, context.resources.getString(R.string.spanish)))
//        list.add(LanguageItem(R.drawable.portugal, context.resources.getString(R.string.portuguese)))
//        list.add(LanguageItem(R.drawable.ukraine, context.resources.getString(R.string.ukrainian)))
//        list.add(LanguageItem(R.drawable.vietnamese, context.resources.getString(R.string.vietnamese)))
//        list.add(LanguageItem(R.drawable.thai, context.resources.getString(R.string.thai)))
        return list
    }
}