package com.example.ytdlpdownloader

data class DownloadItem(
    val title: String,
    val url: String,
    val filePath: String,
    val timestamp: Long
)
