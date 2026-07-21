package com.example.ytdlpdownloader

import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.ytdlpdownloader.databinding.FragmentHomeBinding
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import com.yausername.youtubedl_android.mapper.VideoInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var videoInfo: VideoInfo? = null
    private var selectedFormatId: String? = null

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
                startDownload(url, selectedFormatId!!)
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
                        selectedFormatId = if (position == 0) "best" else formats[position - 1].formatId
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
                val downloadDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                if (downloadDir != null && !downloadDir.exists()) downloadDir.mkdirs()
                
                request.addOption("-o", "${downloadDir?.absolutePath}/%(title)s.%(ext)s")
                request.addOption("-f", formatId)

                YoutubeDL.getInstance().execute(request) { progress, etaInSeconds, line ->
                    lifecycleScope.launch(Dispatchers.Main) {
                        if (progress > 0) {
                            binding.progressBar.progress = progress.toInt()
                            binding.statusText.text = "Downloading: $progress% (ETA: ${etaInSeconds}s)"
                        } else {
                            Log.d("HomeFragment", "yt-dlp: $line")
                        }
                    }
                }

                withContext(Dispatchers.Main) {
                    binding.statusText.text = "Download complete!\nSaved in: ${downloadDir?.absolutePath}"
                    binding.downloadBtn.isEnabled = true
                    binding.fetchBtn.isEnabled = true
                    binding.progressBar.visibility = View.GONE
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}