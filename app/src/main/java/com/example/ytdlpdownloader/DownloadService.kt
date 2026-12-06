package com.example.ytdlpdownloader

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import java.util.regex.Pattern

class DownloadService : Service() {

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private lateinit var notificationManager: NotificationManager

    companion object {
        const val CHANNEL_ID = "DownloadChannel"
        const val NOTIFICATION_ID = 101

        const val ACTION_PROGRESS_UPDATE = "action_progress_update"
        const val EXTRA_PROGRESS = "extra_progress"
        const val EXTRA_SPEED = "extra_speed"
        const val EXTRA_ETA = "extra_eta"
        const val EXTRA_STATUS = "extra_status"
        
        const val EXTRA_URL = "extra_url"
        const val EXTRA_FORMAT_ID = "extra_format_id"
        const val EXTRA_IS_VIDEO_ONLY = "extra_is_video_only"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_EXT = "extra_ext"
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val url = intent?.getStringExtra(EXTRA_URL) ?: return START_NOT_STICKY
        val formatId = intent.getStringExtra(EXTRA_FORMAT_ID) ?: return START_NOT_STICKY
        val isVideoOnly = intent.getBooleanExtra(EXTRA_IS_VIDEO_ONLY, false)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Unknown Video"
        val ext = intent.getStringExtra(EXTRA_EXT) ?: "mp4"

        startForeground(NOTIFICATION_ID, createNotification("Starting download...", 0, true))
        
        serviceScope.launch {
            startDownload(url, formatId, isVideoOnly, title, ext)
        }

        return START_NOT_STICKY
    }

    private fun startDownload(url: String, formatId: String, isVideoOnly: Boolean, title: String, ext: String) {
        try {
            val request = YoutubeDLRequest(url).apply {
                addOption("--no-playlist")
            }
            val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadDir.exists()) downloadDir.mkdirs()
            
            request.addOption("-o", "${downloadDir.absolutePath}/%(title)s.%(ext)s")
            
            val finalFormatId = if (isVideoOnly) "$formatId+bestaudio/best" else formatId
            request.addOption("-f", finalFormatId)

            val speedRegex = Pattern.compile("(\\d+\\.?\\d*)([KM]i?B/s)")

            // Throttle notification updates so we don't freeze the system UI
            var lastUpdateMs = System.currentTimeMillis()

            YoutubeDL.getInstance().execute(request) { progress, etaInSeconds, line ->
                val currentTimeMs = System.currentTimeMillis()
                
                if (progress > 0 && (currentTimeMs - lastUpdateMs > 1000 || progress >= 100f)) {
                    lastUpdateMs = currentTimeMs
                    
                    val speedMatcher = speedRegex.matcher(line)
                    val speed = if (speedMatcher.find()) speedMatcher.group(0) else ""
                    val formattedEta = formatEta(etaInSeconds)
                    
                    val progressInt = progress.toInt()
                    val statusText = "Downloading: $progressInt% | Speed: $speed | ETA: $formattedEta"
                    
                    // Update Notification
                    notificationManager.notify(NOTIFICATION_ID, createNotification(statusText, progressInt, false))
                    
                    // Broadcast to UI
                    broadcastProgress(progressInt, speed, formattedEta, statusText)
                }
            }

            // Success
            val file = File(downloadDir, "$title.$ext")
            DownloadHistoryManager.addDownload(
                applicationContext,
                DownloadItem(title, url, file.absolutePath, System.currentTimeMillis())
            )
            
            notificationManager.notify(NOTIFICATION_ID, createNotification("Download complete!", 100, false))
            broadcastProgress(100, "", "", "Download complete!\nSaved in: Downloads folder")
            
            stopForeground(STOP_FOREGROUND_DETACH)
            stopSelf()
            
        } catch (e: Exception) {
            Log.e("DownloadService", "Download failed", e)
            val errorText = "Error: ${e.message}"
            notificationManager.notify(NOTIFICATION_ID, createNotification("Download failed", 0, false))
            broadcastProgress(0, "", "", errorText)
            
            stopForeground(STOP_FOREGROUND_DETACH)
            stopSelf()
        }
    }
    
    private fun broadcastProgress(progress: Int, speed: String, eta: String, status: String) {
        val intent = Intent(ACTION_PROGRESS_UPDATE).apply {
            putExtra(EXTRA_PROGRESS, progress)
            putExtra(EXTRA_SPEED, speed)
            putExtra(EXTRA_ETA, eta)
            putExtra(EXTRA_STATUS, status)
        }
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    private fun createNotification(contentText: String, progress: Int, indeterminate: Boolean): Notification {
        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Downloading Video")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(100, progress, indeterminate)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Downloads",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows progress of video downloads"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }
    
    private fun formatEta(seconds: Long): String {
        if (seconds <= 0) return "00:00"
        val m = seconds / 60
        val s = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", m, s)
    }
}
