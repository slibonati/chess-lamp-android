package com.chesslamp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.chesslamp.api.ApiClient
import com.chesslamp.api.ChessLampApi
import com.chesslamp.models.Status
import com.chesslamp.models.Theme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChessLampViewModel(application: Application) : AndroidViewModel(application) {
    private val api: ChessLampApi
        get() = ApiClient.getApi(getApplication())
    
    private val _status = MutableLiveData<Status?>()
    val status: LiveData<Status?> = _status
    
    private val _themes = MutableLiveData<List<Theme>?>()
    val themes: LiveData<List<Theme>?> = _themes
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    fun loadStatus() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                _isLoading.postValue(true)
                val response = api.getStatus()
                val errorBody = if (!response.isSuccessful) {
                    try {
                        response.errorBody()?.string() ?: "No error details"
                    } catch (e: Exception) {
                        "Could not read error body"
                    }
                } else null
                
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val status = response.body()
                        if (status != null) {
                            _status.value = status
                            _error.value = null
                        } else {
                            _error.value = "Status response was null"
                        }
                    } else {
                        _error.value = "HTTP ${response.code()}: ${response.message()}\n$errorBody"
                    }
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    val errorMsg = if (e is IllegalArgumentException) {
                        "Parse error: ${e.message}\nCheck if server response format matches app"
                    } else {
                        "Connection error: ${e.javaClass.simpleName} - ${e.message}"
                    }
                    _error.value = errorMsg
                    _isLoading.value = false
                }
            }
        }
    }
    
    fun loadThemes() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.getThemes()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val themesList = response.body()?.themes
                        _themes.value = themesList
                        if (themesList.isNullOrEmpty()) {
                            _error.value = "No themes found"
                        } else {
                            _error.value = null
                        }
                    } else {
                        _error.value = "Failed to load themes: ${response.code()} - ${response.message()}"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Error loading themes: ${e.message}"
                }
            }
        }
    }
    
    fun setTheme(themeId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.setTheme(com.chesslamp.api.ThemeRequest(themeId))
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        loadStatus() // Refresh status after theme change
                        _error.value = null
                    } else {
                        _error.value = "Failed to set theme: ${response.code()}"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Error setting theme: ${e.message}"
                }
            }
        }
    }
    
    fun setBrightness(myTurn: Int, opponentTurn: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.setBrightness(
                    com.chesslamp.api.BrightnessRequest(myTurn, opponentTurn)
                )
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        loadStatus()
                        _error.value = null
                    } else {
                        _error.value = "Failed to set brightness: ${response.code()}"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Error setting brightness: ${e.message}"
                }
            }
        }
    }
    
    fun setDimmingEnabled(enabled: Boolean) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.setDimming(com.chesslamp.api.DimmingRequest(enabled = enabled))
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        loadStatus()
                        _error.value = null
                    } else {
                        _error.value = "Failed to set dimming: ${response.code()}"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Error setting dimming: ${e.message}"
                }
            }
        }
    }
    
    fun setDimmingDuration(duration: Double) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.setDimming(com.chesslamp.api.DimmingRequest(duration = duration))
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        loadStatus()
                        _error.value = null
                    } else {
                        _error.value = "Failed to set dimming duration: ${response.code()}"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Error setting dimming duration: ${e.message}"
                }
            }
        }
    }
    
    fun setEnabled(enabled: Boolean) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.setEnabled(com.chesslamp.api.EnableRequest(enabled))
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        loadStatus() // Refresh status after change
                        _error.value = null
                    } else {
                        _error.value = "Failed to toggle enabled: ${response.code()}"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Error toggling enabled: ${e.message}"
                }
            }
        }
    }
}

