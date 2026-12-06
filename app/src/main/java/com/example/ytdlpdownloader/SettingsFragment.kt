package com.example.ytdlpdownloader

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.ytdlpdownloader.databinding.FragmentSettingsBinding
import com.google.firebase.auth.FirebaseAuth
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateProUi()

        // Setup Dark Mode Switch
        val isDark = PreferenceUtils.isDarkMode(requireContext())
        binding.darkModeSwitch.isChecked = isDark
        binding.darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            PreferenceUtils.setDarkMode(requireContext(), isChecked)
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        binding.updateBtn.setOnClickListener {
            updateYtDlp()
        }

        binding.logoutBtn.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(requireContext(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        binding.upgradeBtn.setOnClickListener {
            // In a real app, this would open a payment page or Google Play Billing
            Toast.makeText(context, "Redirecting to Upgrade page...", Toast.LENGTH_SHORT).show()
            openUrl("https://www.buymeacoffee.com/lubhanshu") // Example
        }

        binding.coffeeBtn.setOnClickListener {
            openUrl("https://www.buymeacoffee.com/lubhanshu")
        }

        binding.paypalBtn.setOnClickListener {
            openUrl("https://paypal.me/lubhanshu")
        }

        // Hidden debug feature: Long press developer info to toggle Pro status
        binding.developerInfo.setOnLongClickListener {
            val currentStatus = PreferenceUtils.isPro(requireContext())
            PreferenceUtils.setPro(requireContext(), !currentStatus)
            updateProUi()
            Toast.makeText(context, "Pro Status Toggled: ${!currentStatus}", Toast.LENGTH_SHORT).show()
            true
        }
    }

    private fun updateProUi() {
        val isPro = PreferenceUtils.isPro(requireContext())
        if (isPro) {
            binding.proStatusTitle.text = "Pro Membership: ACTIVE"
            binding.proStatusDesc.text = "Thank you for supporting the app!"
            binding.upgradeBtn.visibility = View.GONE
        } else {
            binding.proStatusTitle.text = "Pro Membership: FREE"
            binding.proStatusDesc.text = "Unlock 4K, 8K, and batch downloads."
            binding.upgradeBtn.visibility = View.VISIBLE
        }
    }

    private fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateYtDlp() {
        binding.updateBtn.isEnabled = false
        binding.updateStatusText.text = "Status: Updating..."

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val result = YoutubeDL.getInstance().updateYoutubeDL(requireContext())
                withContext(Dispatchers.Main) {
                    binding.updateStatusText.text = "Status: Update Successful"
                    Toast.makeText(context, "yt-dlp updated!", Toast.LENGTH_SHORT).show()
                    binding.updateBtn.isEnabled = true
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.updateStatusText.text = "Status: Update Failed"
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    binding.updateBtn.isEnabled = true
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
