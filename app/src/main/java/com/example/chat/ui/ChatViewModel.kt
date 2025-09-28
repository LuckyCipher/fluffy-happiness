package com.example.chat.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chat.BuildConfig
import com.example.chat.data.ChatRepository
import com.example.chat.data.OpenAIClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.sse.EventSource

data class UiState(
    val apiKey: String = "",
    val input: String = "",
    val isSending: Boolean = false,
    val error: String? = null
)

class ChatViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ChatRepository(app.applicationContext)
    private var stream: EventSource? = null

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    val history = repo.history.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setApiKey(k: String) { _state.update { it.copy(apiKey = k) } }
    fun setInput(t: String) { _state.update { it.copy(input = t) } }
    fun clearError() { _state.update { it.copy(error = null) } }

    fun clearHistory() {
        viewModelScope.launch { repo.clear() }
    }

    fun send() {
        val key = state.value.apiKey
        val text = state.value.input.trim()
        if (key.isBlank() || text.isBlank()) return

        viewModelScope.launch { repo.add("user", text) }
        _state.update { it.copy(input = "", isSending = true, error = null) }

        val pairs = listOf("user" to text)

        val client = OpenAIClient(
            apiKeyProvider = { key },
            baseUrl = BuildConfig.OPENAI_BASE_URL,
            model = BuildConfig.OPENAI_MODEL
        )

        stream?.cancel()
        stream = client.startChatStream(
            messages = pairs,
            onDelta = { _ -> /* could live-update */ },
            onComplete = { full ->
                viewModelScope.launch {
                    repo.add("assistant", full)
                    _state.update { it.copy(isSending = false) }
                }
            },
            onError = { e ->
                viewModelScope.launch {
                    _state.update { it.copy(isSending = false, error = e.message ?: "Unknown error") }
                }
            }
        )
    }
}
