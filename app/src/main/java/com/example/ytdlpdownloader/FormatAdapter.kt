package com.example.ytdlpdownloader

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ytdlpdownloader.databinding.ItemFormatBinding
import com.yausername.youtubedl_android.mapper.VideoFormat
import java.util.Locale

class FormatAdapter(
    private val formats: List<VideoFormat>,
    private val onFormatSelected: (VideoFormat) -> Unit
) : RecyclerView.Adapter<FormatAdapter.FormatViewHolder>() {

    private var selectedPosition = -1

    inner class FormatViewHolder(val binding: ItemFormatBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FormatViewHolder {
        val binding = ItemFormatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FormatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FormatViewHolder, position: Int) {
        val format = formats[position]
        val binding = holder.binding

        // Ext & Resolution
        binding.extBadge.text = format.ext?.uppercase(Locale.getDefault()) ?: "N/A"
        binding.resolutionText.text = if (format.height > 0) "${format.height}p" else "Audio Only"

        // Details
        val fps = if (format.fps > 0) "${format.fps}fps" else ""
        val codec = format.vcodec ?: ""
        val type = if (format.vcodec != null && format.vcodec != "none") {
            if (format.acodec != null && format.acodec != "none") "Video+Audio" else "Video only"
        } else "Audio only"
        
        val details = listOfNotNull(
            fps.takeIf { it.isNotEmpty() },
            codec.takeIf { it.isNotEmpty() && it != "none" },
            type
        ).joinToString(" • ")
        binding.detailsText.text = details

        // Size
        binding.sizeText.text = formatFileSize(format.fileSize)

        // Selection handling
        binding.cardView.strokeWidth = if (selectedPosition == position) 4 else 0
        
        binding.root.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)
            onFormatSelected(format)
        }
    }

    override fun getItemCount() = formats.size

    private fun formatFileSize(size: Long): String {
        if (size <= 0) return "Unknown"
        val kb = size / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1 -> String.format(Locale.getDefault(), "%.1f GB", gb)
            mb >= 1 -> String.format(Locale.getDefault(), "%.1f MB", mb)
            else -> String.format(Locale.getDefault(), "%.1f KB", kb)
        }
    }
}