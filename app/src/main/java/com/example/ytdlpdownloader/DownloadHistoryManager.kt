package com.example.ytdlpdownloader

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object DownloadHistoryManager {
    private const val FILE_NAME = "downloads_history.json"

    fun addDownload(context: Context, item: DownloadItem) {
        val history = getHistory(context).toMutableList()
        history.add(0, item) // Add to top
        saveHistory(context, history)
    }

    fun getHistory(context: Context): List<DownloadItem> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()

        return try {
            val jsonString = file.readText()
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<DownloadItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    DownloadItem(
                        obj.getString("title"),
                        obj.getString("url"),
                        obj.getString("filePath"),
                        obj.getLong("timestamp")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun removeDownload(context: Context, timestamp: Long) {
        val history = getHistory(context).filter { it.timestamp != timestamp }
        saveHistory(context, history)
    }

    fun clearHistory(context: Context) {
        saveHistory(context, emptyList())
    }

    private fun saveHistory(context: Context, history: List<DownloadItem>) {
        try {
            val jsonArray = JSONArray()
            history.forEach {
                val obj = JSONObject()
                obj.put("title", it.title)
                obj.put("url", it.url)
                obj.put("filePath", it.filePath)
                obj.put("timestamp", it.timestamp)
                jsonArray.put(obj)
            }
            val file = File(context.filesDir, FILE_NAME)
            file.writeText(jsonArray.toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
