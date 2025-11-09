package ru.yandex.praktikumchatapp.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.retryWhen

class ChatRepository(
    private val api: ChatApi = ChatApi()
) {

    fun getReplyMessage(): Flow<String> {
        val initialDelay = 1000L
        val maxRetries = 3
        
        return api.getReply()
            .retryWhen { cause, attempt ->
                if (cause is Exception && attempt < maxRetries) {
                    val delayTime = initialDelay * (1 shl attempt.toInt())
                    delay(delayTime)
                    true
                } else {
                    val delayTime = initialDelay * (1 shl maxRetries)
                    delay(delayTime)
                    true
                }
            }
    }
}