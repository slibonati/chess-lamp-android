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
        
        // Setup toolbar (with null check)
        try {
            setSupportActionBar(binding.toolbar)
            // Title will come from app name in manifest (no duplicate)
        } catch (e: Exception) {
            // Toolbar might not be available, continue without it
        }
        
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
            // Use horizontal scrollable layout for cleaner theme display
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(
                this@MainActivity,
                androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = themeAdapter
        }
    }
    
    private fun setupObservers() {
        viewModel.status.observe(this) { status ->
            status?.let {
                updateUI(it)
                // Update selected theme when status changes
                themeAdapter.setSelectedThemeId(it.theme)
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
        try {
            binding.dimmingSwitch.setOnCheckedChangeListener { _, isChecked ->
                viewModel.setDimmingEnabled(isChecked)
            }
            
            // Material Slider listeners - apply immediately on change
            binding.myTurnBrightnessSeekBar.addOnChangeListener { _, value, fromUser ->
                if (fromUser) {
                    val brightness = value.toInt()
                    binding.myTurnBrightnessValue.text = "$brightness%"
                    // Apply immediately - get current opponent brightness
                    val opponentBrightness = binding.opponentTurnBrightnessSeekBar.value.toInt()
                    viewModel.setBrightness(brightness, opponentBrightness)
                }
            }
            
            binding.opponentTurnBrightnessSeekBar.addOnChangeListener { _, value, fromUser ->
                if (fromUser) {
                    val brightness = value.toInt()
                    binding.opponentTurnBrightnessValue.text = "$brightness%"
                    // Apply immediately - get current my turn brightness
                    val myBrightness = binding.myTurnBrightnessSeekBar.value.toInt()
                    viewModel.setBrightness(myBrightness, brightness)
                }
            }
            
            // Set step size for dimming slider
            try {
                binding.dimmingDurationSeekBar.stepSize = 0.1f
            } catch (e: Exception) {
                // Slider might not support stepSize, continue without it
            }
            
            binding.dimmingDurationSeekBar.addOnChangeListener { _, value, fromUser ->
                if (fromUser) {
                    val duration = value.toDouble()
                    binding.dimmingDurationValue.text = "${String.format("%.1f", duration)}s"
                    viewModel.setDimmingDuration(duration)
                }
            }
            
            binding.enableSwitch.setOnCheckedChangeListener { _, isChecked ->
                viewModel.setEnabled(isChecked)
            }
            
            binding.settingsButton.setOnClickListener {
                showSettingsDialog()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error setting up UI: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun showSettingsDialog() {
        val currentUrl = PreferencesManager.getServerUrl(this)
        val input = android.widget.EditText(this)
        input.hint = "http://192.168.1.38:5000"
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
            enableSwitch.setOnCheckedChangeListener { _, isChecked ->
                viewModel.setEnabled(isChecked)
            }
            
            myTurnBrightnessSeekBar.value = status.myTurnBrightness.toFloat()
            opponentTurnBrightnessSeekBar.value = status.opponentTurnBrightness.toFloat()
            myTurnBrightnessValue.text = "${status.myTurnBrightness}%"
            opponentTurnBrightnessValue.text = "${status.opponentTurnBrightness}%"
            
            dimmingSwitch.isChecked = status.gradualDimEnabled
            dimmingDurationSeekBar.value = status.gradualDimDuration.toFloat().coerceIn(0.5f, 5.0f)
            dimmingDurationValue.text = "${String.format("%.1f", status.gradualDimDuration)}s"
            
            // Update color previews
            // Update color previews - make them circular with border
            val myColor = android.graphics.Color.parseColor(status.myTurnColor)
            val opponentColor = android.graphics.Color.parseColor(status.opponentTurnColor)
            
            // Create circular drawable with border for "Your Turn" (matching theme card border: 2dp)
            val myTurnDrawable = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(myColor)
                setStroke(
                    (2 * resources.displayMetrics.density).toInt(),
                    resources.getColor(R.color.shape_border, null)
                )
            }
            myTurnColorPreview.background = myTurnDrawable
            
            // Create circular drawable with border for "Opponent Turn" (matching theme card border: 2dp)
            val opponentTurnDrawable = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(opponentColor)
                setStroke(
                    (2 * resources.displayMetrics.density).toInt(),
                    resources.getColor(R.color.shape_border, null)
                )
            }
            opponentTurnColorPreview.background = opponentTurnDrawable
            
            // Set consistent chip colors (same color for all chips)
            try {
                myTurnChip.setChipBackgroundColorResource(R.color.chip_background)
                opponentTurnChip.setChipBackgroundColorResource(R.color.chip_background)
            } catch (e: Exception) {
                // Chips might not be available, ignore
            }
            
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

