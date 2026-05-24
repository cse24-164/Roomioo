package com.example.roomio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

// Message types
enum class MessageType {
    TEXT, IMAGE, FILE, DATE_HEADER
}

// Sender types
enum class SenderType {
    ME, OTHER
}

data class ChatMessage(
    val id: String,
    val type: MessageType,
    val senderType: SenderType,
    // Text message
    val text: String = "",
    // Image message
    val imageUrl: String = "",
    val imageCaption: String = "",
    val imageSubCaption: String = "",
    // File message
    val fileName: String = "",
    val fileSize: String = "",
    // Date header
    val dateLabel: String = "",
    // Timestamp shown on bubble
    val timestamp: String = ""
)

class ChatViewModel : ViewModel() {

    private val _messages = MutableLiveData<List<ChatMessage>>()
    val messages: LiveData<List<ChatMessage>> = _messages

    private val _contactName = MutableLiveData<String>()
    val contactName: LiveData<String> = _contactName

    private val _isOnline = MutableLiveData<Boolean>()
    val isOnline: LiveData<Boolean> = _isOnline

    // Holds current input text (optional two-way binding)
    private val _inputText = MutableLiveData<String>("")
    val inputText: LiveData<String> = _inputText

    init {
        loadMockConversation()
    }

    private fun loadMockConversation() {
        _contactName.value = "Mr. Kagiso Molapo"
        _isOnline.value = true

        _messages.value = listOf(
            ChatMessage(
                id = "0",
                type = MessageType.DATE_HEADER,
                senderType = SenderType.OTHER,
                dateLabel = "TODAY"
            ),
            ChatMessage(
                id = "1",
                type = MessageType.TEXT,
                senderType = SenderType.OTHER,
                text = "Hello! I saw your interest in the studio apartment near the University of Botswana. Are you still looking for a place for the next semester?",
                timestamp = "09:15 AM"
            ),
            ChatMessage(
                id = "2",
                type = MessageType.TEXT,
                senderType = SenderType.ME,
                text = "Hi Mr. Molapo! Yes, I am. I was wondering if the rent includes utilities like water and electricity? Also, is there high-speed Wi-Fi available?",
                timestamp = "09:22 AM"
            ),
            ChatMessage(
                id = "3",
                type = MessageType.TEXT,
                senderType = SenderType.OTHER,
                text = "The rent includes water, but electricity is pre-paid. We have a fiber connection installed, and it's shared among the students in the block for a small monthly fee.",
                timestamp = "09:25 AM"
            ),
            ChatMessage(
                id = "4",
                type = MessageType.TEXT,
                senderType = SenderType.OTHER,
                text = "I can send you the floor plan and some recent photos of the common areas if you'd like?",
                timestamp = "09:26 AM"
            ),
            ChatMessage(
                id = "5",
                type = MessageType.TEXT,
                senderType = SenderType.ME,
                text = "That would be great, thank you! I'm specifically looking for a quiet study environment.",
                timestamp = "09:30 AM"
            ),
            ChatMessage(
                id = "6",
                type = MessageType.IMAGE,
                senderType = SenderType.OTHER,
                imageCaption = "Common Study Lounge",
                imageSubCaption = "We have a strict 'quiet hours' policy from 8 PM to 8 AM to ensure everyone can focus.",
                timestamp = "09:35 AM"
            ),
            ChatMessage(
                id = "7",
                type = MessageType.FILE,
                senderType = SenderType.OTHER,
                fileName = "floor-plan-block-b.pdf",
                fileSize = "1.2 MB",
                timestamp = "09:35 AM"
            )
        )
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        val newMessage = ChatMessage(
            id = System.currentTimeMillis().toString(),
            type = MessageType.TEXT,
            senderType = SenderType.ME,
            text = text.trim(),
            timestamp = getCurrentTime()
        )

        val updatedList = _messages.value.orEmpty().toMutableList()
        updatedList.add(newMessage)
        _messages.value = updatedList

        _inputText.value = ""
    }

    fun onInputChanged(text: String) {
        _inputText.value = text
    }

    private fun getCurrentTime(): String {
        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR)
        val minute = calendar.get(java.util.Calendar.MINUTE)
        val amPm = if (calendar.get(java.util.Calendar.AM_PM) == java.util.Calendar.AM) "AM" else "PM"
        return String.format("%02d:%02d %s", if (hour == 0) 12 else hour, minute, amPm)
    }
}