package com.example.roomio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

enum class MessageType { TEXT, IMAGE, FILE, DATE_HEADER }
enum class SenderType { ME, OTHER }

data class ChatMessage(
    val id: String,
    val type: MessageType,
    val senderType: SenderType,
    val text: String = "",
    val imageUrl: String = "",
    val imageCaption: String = "",
    val imageSubCaption: String = "",
    val fileName: String = "",
    val fileSize: String = "",
    val dateLabel: String = "",
    val timestamp: String = ""
)

class ChatViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _messages = MutableLiveData<List<ChatMessage>>()
    val messages: LiveData<List<ChatMessage>> = _messages

    private val _contactName = MutableLiveData<String>("...")
    val contactName: LiveData<String> = _contactName

    private val _isOnline = MutableLiveData<Boolean>(false)
    val isOnline: LiveData<Boolean> = _isOnline

    private val _inputText = MutableLiveData<String>("")
    val inputText: LiveData<String> = _inputText

    private var chatId: String = ""
    private var currentUserId: String = ""
    private var messagesListener: ListenerRegistration? = null

    fun initialize(chatId: String, currentUserId: String, contactName: String, contactId: String) {
        this.chatId = chatId
        this.currentUserId = currentUserId

        if (contactName.isNotBlank()) {
            _contactName.value = contactName
        } else if (contactId.isNotBlank()) {
            db.collection("users").document(contactId).get()
                .addOnSuccessListener { doc ->
                    _contactName.value = doc.getString("name") ?: "Landlord"
                }
        }

        // Ensure the chat document exists
        if (chatId.isNotBlank() && contactId.isNotBlank()) {
            val chatRef = db.collection("chats").document(chatId)
            chatRef.get().addOnSuccessListener { snap ->
                if (!snap.exists()) {
                    chatRef.set(mapOf(
                        "participants" to listOf(currentUserId, contactId),
                        "lastMessage" to "",
                        "lastMessageTime" to Timestamp.now()
                    ))
                }
            }
        }

        listenForMessages()
    }

    private fun listenForMessages() {
        if (chatId.isBlank()) return
        messagesListener?.remove()
        messagesListener = db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val msgs = snapshot.documents.mapNotNull { doc ->
                    val senderId = doc.getString("senderId") ?: return@mapNotNull null
                    val text = doc.getString("text") ?: ""
                    val ts = doc.getTimestamp("timestamp")
                    ChatMessage(
                        id = doc.id,
                        type = MessageType.TEXT,
                        senderType = if (senderId == currentUserId) SenderType.ME else SenderType.OTHER,
                        text = text,
                        timestamp = formatTimestamp(ts)
                    )
                }
                _messages.postValue(msgs)
            }
    }

    fun sendMessage(text: String) {
        if (text.isBlank() || chatId.isBlank() || currentUserId.isBlank()) return

        val msg = hashMapOf(
            "senderId" to currentUserId,
            "text" to text.trim(),
            "timestamp" to Timestamp.now()
        )
        val chatRef = db.collection("chats").document(chatId)
        chatRef.collection("messages").add(msg)
        chatRef.update(
            "lastMessage", text.trim(),
            "lastMessageTime", Timestamp.now()
        ).addOnFailureListener {
            // If update fails (doc may not exist yet), set instead
            chatRef.set(
                mapOf(
                    "lastMessage" to text.trim(),
                    "lastMessageTime" to Timestamp.now()
                ),
                com.google.firebase.firestore.SetOptions.merge()
            )
        }

        _inputText.value = ""
    }

    fun onInputChanged(text: String) { _inputText.value = text }

    private fun formatTimestamp(ts: Timestamp?): String {
        if (ts == null) return ""
        val cal = java.util.Calendar.getInstance()
        cal.time = ts.toDate()
        val hour = cal.get(java.util.Calendar.HOUR)
        val minute = cal.get(java.util.Calendar.MINUTE)
        val amPm = if (cal.get(java.util.Calendar.AM_PM) == java.util.Calendar.AM) "AM" else "PM"
        return String.format("%02d:%02d %s", if (hour == 0) 12 else hour, minute, amPm)
    }

    override fun onCleared() {
        super.onCleared()
        messagesListener?.remove()
    }
}
