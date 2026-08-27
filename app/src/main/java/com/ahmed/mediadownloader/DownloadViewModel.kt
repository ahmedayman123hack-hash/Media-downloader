package com.ahmed.mediadownloader

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class DownloadUiState(
    val url: String = "",
    val isRunning: Boolean = false,
    val progress: Float = 0f,
    val statusLine: String = "",
    val lastFile: File? = null,
    val error: String? = null
)

class DownloadViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(DownloadUiState())
    val state: StateFlow<DownloadUiState> = _state

    fun onUrlChange(newUrl: String) {
        _state.value = _state.value.copy(url = newUrl, error = null)
    }

    fun startDownload() {
        val url = _state.value.url.trim()
        if (url.isEmpty()) {
            _state.value = _state.value.copy(error = "الصق رابط أولاً")
            return
        }

        _state.value = _state.value.copy(
            isRunning = true,
            progress = 0f,
            error = null,
            statusLine = "جاري تجهيز محرك التحميل..."
        )

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                Downloader.download(getApplication(), url) { progress, line ->
                    _state.value = _state.value.copy(
                        progress = (progress / 100f).coerceIn(0f, 1f),
                        statusLine = line
                    )
                }
            }

            _state.value = when (result) {
                is DownloadResult.Success -> _state.value.copy(
                    isRunning = false,
                    progress = 1f,
                    lastFile = result.file,
                    statusLine = "تم الحفظ: ${result.file.name}"
                )
                is DownloadResult.Failure -> _state.value.copy(
                    isRunning = false,
                    error = result.message,
                    statusLine = ""
                )
            }
        }
    }
}
