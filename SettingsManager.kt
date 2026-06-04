package com.maitra.maitragpt.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maitra.maitragpt.ai.GeminiEngine
import com.maitra.maitragpt.database.ChatDao
import com.maitra.maitragpt.database.ChatMessage
import com.maitra.maitragpt.database.MessageRole
import com.maitra.maitragpt.settings.SettingsManager
import com.maitra.maitragpt.voice.SpeechRecognitionManager
import com.maitra.maitragpt.voice.SpeechState
import com.maitra.maitragpt.voice.TextToSpeechManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val inputText: String = "",
    val streamingText: String = "",
    val errorMessage: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val geminiEngine: GeminiEngine,
    private val chatDao: ChatDao,
    private val settingsManager: SettingsManager,
    private val speechManager: SpeechRecognitionManager,
    private val ttsManager: TextToSpeechManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            chatDao.getMessagesForSession("default").collect { msgs ->
                _uiState.update { it.copy(messages = msgs) }
            }
        }
        viewModelScope.launch {
            speechManager.speechState.collect { state ->
                when (state) {
                    is SpeechState.Listening -> _uiState.update { it.copy(isListening = true) }
                    is SpeechState.Result -> { _uiState.update { it.copy(isListening = false) }; sendMessage(state.text) }
                    is SpeechState.Idle -> _uiState.update { it.copy(isListening = false) }
                    is SpeechState.Error -> _uiState.update { it.copy(isListening = false, errorMessage = state.message) }
                    else -> {}
                }
            }
        }
        viewModelScope.launch {
            ttsManager.isSpeaking.collect { speaking -> _uiState.update { it.copy(isSpeaking = speaking) } }
        }
        viewModelScope.launch {
            settingsManager.geminiApiKey.collect { key -> if (key.isNotBlank()) geminiEngine.initialize(key) }
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            chatDao.insertMessage(ChatMessage(role = MessageRole.USER, content = text))
            _uiState.update { it.copy(inputText = "", isLoading = true, streamingText = "") }
            val history = chatDao.getLastNMessages(10).reversed()
            var fullResponse = ""
            geminiEngine.sendMessageStream(text, history).collect { chunk ->
                fullResponse += chunk
                _uiState.update { it.copy(streamingText = fullResponse) }
            }
            if (fullResponse.isNotBlank()) {
                chatDao.insertMessage(ChatMessage(role = MessageRole.ASSISTANT, content = fullResponse))
                ttsManager.speak(fullResponse)
            }
            _uiState.update { it.copy(isLoading = false, streamingText = "") }
        }
    }

    fun updateInput(text: String) = _uiState.update { it.copy(inputText = text) }
    fun startVoiceInput() = speechManager.startListeningForCommand()
    fun stopVoiceInput() = speechManager.stopListening()
    fun stopSpeaking() = ttsManager.stop()
    fun clearChat() = viewModelScope.launch { chatDao.clearSession("default") }
    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
}
