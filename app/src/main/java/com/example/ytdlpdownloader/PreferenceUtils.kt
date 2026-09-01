package com.example.ytdlpdownloader

import android.content.Context
import android.content.SharedPreferences

object PreferenceUtils {
    private const val PREF_NAME = "yt_downloader_prefs"
    private const val KEY_IS_PRO = "is_pro"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isPro(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_PRO, false)
    }

    fun setPro(context: Context, isPro: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_IS_PRO, isPro).apply()
    }
}
