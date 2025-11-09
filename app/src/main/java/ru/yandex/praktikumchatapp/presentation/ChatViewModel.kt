package ru.yandex.praktikumchatapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.yandex.praktikumchatapp.data.ChatRepository

class ChatViewModel(
    val isWithReplies: Boolean = true
) : ViewModel() {

    private val repository = ChatRepository()

    private val _chatState = MutableStateFlow(ChatState())
    val chatState: StateFlow<ChatState> = _chatState.asStateFlow()

    init {
        viewModelScope.launch {
            while (isWithReplies) {
                repository.getReplyMessage().collect { response ->

                    val currentState = _chatState.value
                    val currentMessages = currentState.messages
                    val newMessages = currentMessages + Message.OtherMessage(response)
                    
                    val shouldShowKeyboard = currentMessages.isEmpty()
                    
                    _chatState.value = currentState.copy(
                        messages = newMessages,
                        shouldShowKeyboard = shouldShowKeyboard
                    )

                }
            }
        }
    }

    fun sendMyMessage(messageText: String) {
        val currentState = _chatState.value
        val currentMessages = currentState.messages
        _chatState.value = currentState.copy(
            messages = currentMessages + Message.MyMessage(messageText),
            shouldShowKeyboard = currentState.shouldShowKeyboard
        )
    }
}