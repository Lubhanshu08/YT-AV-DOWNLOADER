package com.example.ytdlpdownloader

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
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
    
    private val progressReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == DownloadService.ACTION_PROGRESS_UPDATE) {
                val progress = intent.getIntExtra(DownloadService.EXTRA_PROGRESS, 0)
                val status = intent.getStringExtra(DownloadService.EXTRA_STATUS) ?: ""
                
                binding.progressBar.visibility = if (progress in 1..99) View.VISIBLE else View.GONE
                binding.progressBar.progress = progress
                binding.statusText.text = status
                
                if (progress == 100 || status.startsWith("Error")) {
                    binding.downloadBtn.isEnabled = true
                    binding.fetchBtn.isEnabled = true
                }
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val storageGranted = permissions[Manifest.permission.WRITE_EXTERNAL_STORAGE] ?: (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
        
        if (storageGranted) {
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
                val permissionsToRequest = mutableListOf<String>()
                
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && 
                    ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                }

                if (permissionsToRequest.isNotEmpty()) {
                    permissionLauncher.launch(permissionsToRequest.toTypedArray())
                } else {
                    startDownload(url, selectedFormatId!!)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(progressReceiver, IntentFilter(DownloadService.ACTION_PROGRESS_UPDATE))
    }

    override fun onPause() {
        super.onPause()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(progressReceiver)
    }

    private fun fetchFormats(url: String) {
        binding.fetchBtn.isEnabled = false
        binding.statusText.text = "Fetching formats..."
        binding.formatRecyclerView.visibility = View.GONE
        binding.formatListTitle.visibility = View.GONE
        binding.downloadBtn.isEnabled = false

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val request = YoutubeDLRequest(url).apply {
                    addOption("--no-playlist")
                }
                val info = YoutubeDL.getInstance().getInfo(request)
                videoInfo = info
                
                val formats = info.formats?.filter { it.fileSize > 0 || it.fileSizeApproximate > 0 } ?: emptyList()
                val isPro = PreferenceUtils.isPro(requireContext())

                withContext(Dispatchers.Main) {
                    val adapter = FormatAdapter(formats, isPro) { format ->
                        if (format.height > 1080 && !isPro) {
                            showProDialog()
                            binding.downloadBtn.isEnabled = false
                        } else {
                            selectedFormatId = format.formatId
                            isVideoOnly = format.vcodec != null && format.vcodec != "none" && (format.acodec == null || format.acodec == "none")
                            binding.downloadBtn.isEnabled = true
                            binding.statusText.text = "Selected: ${if (format.height > 0) "${format.height}p" else "Audio"} (${format.ext})"
                        }
                    }
                    
                    binding.formatRecyclerView.apply {
                        layoutManager = LinearLayoutManager(requireContext())
                        this.adapter = adapter
                        visibility = View.VISIBLE
                    }
                    
                    binding.formatListTitle.visibility = View.VISIBLE
                    binding.statusText.text = "Formats fetched (${formats.size}). Select one below."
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

        val title = videoInfo?.title ?: "Unknown Video"
        val ext = videoInfo?.ext ?: "mp4"

        val serviceIntent = Intent(requireContext(), DownloadService::class.java).apply {
            putExtra(DownloadService.EXTRA_URL, url)
            putExtra(DownloadService.EXTRA_FORMAT_ID, formatId)
            putExtra(DownloadService.EXTRA_IS_VIDEO_ONLY, isVideoOnly)
            putExtra(DownloadService.EXTRA_TITLE, title)
            putExtra(DownloadService.EXTRA_EXT, ext)
        }

        ContextCompat.startForegroundService(requireContext(), serviceIntent)
    }

    private fun showProDialog() {
        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.upgrade_pro_title))
            .setMessage(getString(R.string.upgrade_pro_message))
            .setPositiveButton(getString(R.string.go_to_settings)) { _, _ ->
                // Navigate to settings (assuming you have a nav graph)
                try {
                    val navHostFragment = requireActivity().supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as androidx.navigation.fragment.NavHostFragment
                    navHostFragment.navController.navigate(R.id.nav_settings)
                } catch (e: Exception) {
                    Toast.makeText(context, "Please go to Settings tab to upgrade", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}