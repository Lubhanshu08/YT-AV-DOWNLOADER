package com.example.ytdlpdownloader

import android.app.Application
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Apply theme immediately on startup
        if (PreferenceUtils.isDarkMode(this)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        try {
            YoutubeDL.getInstance().init(this)
            FFmpeg.getInstance().init(this)
            // Check for yt-dlp updates in background
            Thread {
                try {
                    YoutubeDL.getInstance().updateYoutubeDL(this)
                    Log.d("MainApplication", "yt-dlp updated successfully")
                } catch (e: Exception) {
                    Log.e("MainApplication", "failed to update yt-dlp", e)
                }
            }.start()
        } catch (e: YoutubeDLException) {
            Log.e("MainApplication", "failed to initialize youtubedl-android", e)
        }
    }
}