package com.example.ytdlpdownloader

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.ytdlpdownloader.databinding.FragmentHomeBinding
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import com.yausername.youtubedl_android.mapper.VideoInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.regex.Pattern

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var videoInfo: VideoInfo? = null
    private var selectedFormatId: String? = null
    private var isVideoOnly: Boolean = false

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val url = binding.urlEditText.text.toString()
            if (url.isNotEmpty() && selectedFormatId != null) {
                startDownload(url, selectedFormatId!!)
            }
        } else {
            Toast.makeText(context, "Storage permission is required to download files", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.fetchBtn.setOnClickListener {
            val url = binding.urlEditText.text.toString()
            if (url.isNotEmpty()) {
                fetchFormats(url)
            } else {
                Toast.makeText(context, "Please enter a URL", Toast.LENGTH_SHORT).show()
            }
        }

        binding.downloadBtn.setOnClickListener {
        val url = binding.urlEditText.text.toString()
        if (url.isNotEmpty() && selectedFormatId != null) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                startDownload(url, selectedFormatId!!)
            }
        }
    }
}

    private fun fetchFormats(url: String) {
        binding.fetchBtn.isEnabled = false
        binding.statusText.text = "Fetching formats..."
        binding.formatInputLayout.visibility = View.GONE
        binding.downloadBtn.isEnabled = false

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val info = YoutubeDL.getInstance().getInfo(url)
                videoInfo = info
                
                val formats = info.formats ?: emptyList()
                val displayList = mutableListOf<String>()
                displayList.add("Best Quality (Auto)")
                
                displayList.addAll(formats.map { format ->
                    val resolution = if (format.height > 0) "${format.height}p" else ""
                    val fps = if (format.fps > 0) "${format.fps}fps" else ""
                    val ext = format.ext ?: ""
                    val note = format.formatNote ?: ""
                    val type = if (format.vcodec != null && format.vcodec != "none") {
                        if (format.acodec != null && format.acodec != "none") "Video+Audio" else "Video only"
                    } else "Audio only"
                    
                    "[$ext] $resolution $fps $note ($type)".trim()
                })

                withContext(Dispatchers.Main) {
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, displayList)
                    binding.formatAutoComplete.setAdapter(adapter)
                    binding.formatAutoComplete.setOnItemClickListener { _, _, position, _ ->
                        if (position == 0) {
                            selectedFormatId = "bestvideo+bestaudio/best"
                            isVideoOnly = false
                        } else {
                            val format = formats[position - 1]
                            selectedFormatId = format.formatId
                            isVideoOnly = format.vcodec != null && format.vcodec != "none" && (format.acodec == null || format.acodec == "none")
                        }
                        binding.downloadBtn.isEnabled = true
                        binding.statusText.text = "Selected: ${displayList[position]}"
                    }
                    
                    binding.formatInputLayout.visibility = View.VISIBLE
                    binding.statusText.text = "Formats fetched (${formats.size}). Select one above."
                    binding.fetchBtn.isEnabled = true
                }
            } catch (e: Exception) {
                Log.e("HomeFragment", "Failed to fetch formats", e)
                withContext(Dispatchers.Main) {
                    binding.statusText.text = "Error: ${e.message}"
                    binding.fetchBtn.isEnabled = true
                }
            }
        }
    }

    private fun startDownload(url: String, formatId: String) {
        binding.downloadBtn.isEnabled = false
        binding.fetchBtn.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE
        binding.progressBar.progress = 0
        binding.statusText.text = "Initializing download..."

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val request = YoutubeDLRequest(url)
                val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadDir.exists()) downloadDir.mkdirs()
                
                request.addOption("-o", "${downloadDir.absolutePath}/%(title)s.%(ext)s")
                
                val finalFormatId = if (isVideoOnly) "$formatId+bestaudio/best" else formatId
                request.addOption("-f", finalFormatId)

                val speedRegex = Pattern.compile("(\\d+\\.?\\d*)([KM]i?B/s)")

                YoutubeDL.getInstance().execute(request) { progress, etaInSeconds, line ->
                    lifecycleScope.launch(Dispatchers.Main) {
                        if (progress > 0) {
                            binding.progressBar.progress = progress.toInt()
                            
                            val speedMatcher = speedRegex.matcher(line)
                            val speed = if (speedMatcher.find()) speedMatcher.group(0) else ""
                            
                            val formattedEta = formatEta(etaInSeconds)
                            
                            binding.statusText.text = "Downloading: $progress% \nSpeed: $speed | ETA: $formattedEta"
                        } else {
                            Log.d("HomeFragment", "yt-dlp: $line")
                        }
                    }
                }

                withContext(Dispatchers.Main) {
                    binding.statusText.text = "Download complete!\nSaved in: Downloads folder"
                    binding.downloadBtn.isEnabled = true
                    binding.fetchBtn.isEnabled = true
                    binding.progressBar.visibility = View.GONE
                    
                    // Save to history
                    val title = videoInfo?.title ?: "Unknown Video"
                    val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    val ext = videoInfo?.ext ?: "mp4"
                    val file = File(downloadDir, "$title.$ext")
                    
                    DownloadHistoryManager.addDownload(
                        requireContext(),
                        DownloadItem(title, url, file.absolutePath, System.currentTimeMillis())
                    )
                }
            } catch (e: Exception) {
                Log.e("HomeFragment", "Download failed", e)
                withContext(Dispatchers.Main) {
                    binding.statusText.text = "Error: ${e.message}"
                    binding.downloadBtn.isEnabled = true
                    binding.fetchBtn.isEnabled = true
                    binding.progressBar.visibility = View.GONE
                }
            }
        }
    }

    private fun formatEta(seconds: Long): String {
        if (seconds <= 0) return "00:00"
        val m = seconds / 60
        val s = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", m, s)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}