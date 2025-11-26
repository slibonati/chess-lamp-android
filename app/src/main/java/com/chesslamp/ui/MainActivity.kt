package com.chesslamp.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import com.chesslamp.utils.PreferencesManager
import com.chesslamp.api.ApiClient
import androidx.recyclerview.widget.GridLayoutManager
import com.chesslamp.R
import com.chesslamp.databinding.ActivityMainBinding
import com.chesslamp.models.Theme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: ChessLampViewModel
    private lateinit var themeAdapter: ThemeAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        viewModel = ViewModelProvider(this, AndroidViewModelFactory.getInstance(application))[ChessLampViewModel::class.java]
        
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
        
        // Load initial data
        viewModel.loadStatus()
        viewModel.loadThemes()
    }
    
    private fun setupRecyclerView() {
        themeAdapter = ThemeAdapter { theme ->
            viewModel.setTheme(theme.id)
        }
        binding.themesRecyclerView.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = themeAdapter
        }
    }
    
    private fun setupObservers() {
        viewModel.status.observe(this) { status ->
            status?.let {
                updateUI(it)
            }
        }
        
        viewModel.themes.observe(this) { themes ->
            themes?.let {
                themeAdapter.submitList(it)
            }
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        viewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.applyButton.setOnClickListener {
            val myBrightness = binding.myTurnBrightnessSeekBar.progress
            val opponentBrightness = binding.opponentTurnBrightnessSeekBar.progress
            viewModel.setBrightness(myBrightness, opponentBrightness)
        }
        
        binding.dimmingSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setDimmingEnabled(isChecked)
        }
        
        binding.dimmingDurationSeekBar.setOnSeekBarChangeListener(
            object : android.widget.SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        val duration = (progress + 5) / 10.0 // 0.5 to 5.0 seconds
                        binding.dimmingDurationValue.text = "${duration}s"
                        viewModel.setDimmingDuration(duration)
                    }
                }
                override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
            }
        )
        
        binding.refreshButton.setOnClickListener {
            viewModel.loadStatus()
            viewModel.loadThemes()
        }
        
        binding.enableSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setEnabled(isChecked)
        }
        
        binding.settingsButton.setOnClickListener {
            showSettingsDialog()
        }
    }
    
    private fun showSettingsDialog() {
        val currentUrl = PreferencesManager.getServerUrl(this)
        val input = android.widget.EditText(this)
        input.hint = "http://192.168.1.55:5000"
        input.setText(currentUrl)
        input.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
        input.setPadding(50, 20, 50, 20)
        
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("Server Settings")
            .setMessage("Change server IP address:\n\nCurrent: $currentUrl")
            .setView(input)
            .setPositiveButton("Save", null) // Set to null first to prevent auto-dismiss
            .setNegativeButton("Cancel", null)
            .create()
        
        dialog.setOnShowListener {
            val saveButton = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
            saveButton.setOnClickListener {
                val newUrl = input.text.toString().trim()
                if (newUrl.isEmpty()) {
                    Toast.makeText(this, "URL cannot be empty", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                // Basic validation - should start with http://
                if (!newUrl.startsWith("http://") && !newUrl.startsWith("https://")) {
                    Toast.makeText(this, "URL must start with http:// or https://", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                // Ensure URL ends with /
                val url = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
                ApiClient.updateBaseUrl(this, url)
                Toast.makeText(this, "Server URL updated!\nConnecting to: $url", Toast.LENGTH_LONG).show()
                dialog.dismiss()
                
                // Reload data with new URL
                viewModel.loadStatus()
                viewModel.loadThemes()
            }
        }
        
        dialog.show()
    }
    
    private fun updateUI(status: com.chesslamp.models.Status) {
        binding.apply {
            // Update enable/disable toggle (temporarily remove listener to avoid loop)
            enableSwitch.setOnCheckedChangeListener(null)
            enableSwitch.isChecked = status.enabled
            enabledStatusText.text = if (status.enabled) "ON" else "OFF"
            enableSwitch.setOnCheckedChangeListener { _, isChecked ->
                viewModel.setEnabled(isChecked)
            }
            
            myTurnBrightnessSeekBar.progress = status.myTurnBrightness
            opponentTurnBrightnessSeekBar.progress = status.opponentTurnBrightness
            myTurnBrightnessValue.text = "${status.myTurnBrightness}%"
            opponentTurnBrightnessValue.text = "${status.opponentTurnBrightness}%"
            
            dimmingSwitch.isChecked = status.gradualDimEnabled
            val durationProgress = (status.gradualDimDuration * 10).toInt() - 5
            dimmingDurationSeekBar.progress = durationProgress.coerceIn(0, 45)
            dimmingDurationValue.text = "${status.gradualDimDuration}s"
            
            // Update color previews
            myTurnColorPreview.setBackgroundColor(
                android.graphics.Color.parseColor(status.myTurnColor)
            )
            opponentTurnColorPreview.setBackgroundColor(
                android.graphics.Color.parseColor(status.opponentTurnColor)
            )
            
            // Game status
            if (status.currentGameId != null) {
                gameStatusText.text = "Game: ${status.currentGameId.take(8)}..."
                gameStatusText.visibility = View.VISIBLE
            } else {
                gameStatusText.visibility = View.GONE
            }
        }
    }
}

