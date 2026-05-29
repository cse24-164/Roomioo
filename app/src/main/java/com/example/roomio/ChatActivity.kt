package com.example.roomio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class ChatActivity : AppCompatActivity() {

    private val viewModel: ChatViewModel by viewModels()

    private lateinit var rvMessages: RecyclerView
    private lateinit var etMessage: TextInputEditText
    private lateinit var btnSend: FloatingActionButton
    private lateinit var btnBack: ImageButton
    private lateinit var tvContactName: TextView
    private lateinit var tvStatus: TextView

    private lateinit var adapter: ChatAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        initViews()
        setupRecyclerView()

        val landlordId = intent.getStringExtra("landlord_id") ?: ""
        val landlordName = intent.getStringExtra("landlord_name") ?: ""

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Please log in to chat", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val currentUserId = currentUser.uid
        val chatId = listOf(currentUserId, landlordId)
            .filter { it.isNotBlank() }
            .sorted()
            .joinToString("_")

        if (chatId.isBlank() || landlordId.isBlank()) {
            Toast.makeText(this, "Cannot open chat: missing contact info", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        viewModel.initialize(chatId, currentUserId, landlordName, landlordId)
        observeViewModel()
        setupListeners()
    }

    private fun initViews() {
        rvMessages = findViewById(R.id.rvMessages)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        btnBack = findViewById(R.id.btnBack)
        tvContactName = findViewById(R.id.tvContactName)
        tvStatus = findViewById(R.id.tvStatus)
    }

    private fun setupRecyclerView() {
        adapter = ChatAdapter()
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        rvMessages.layoutManager = layoutManager
        rvMessages.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.messages.observe(this) { messages ->
            adapter.submitList(messages)
            rvMessages.post {
                if (messages.isNotEmpty()) {
                    rvMessages.smoothScrollToPosition(messages.size - 1)
                }
            }
        }

        viewModel.contactName.observe(this) { name ->
            tvContactName.text = name
        }

        viewModel.isOnline.observe(this) { isOnline ->
            tvStatus.text = if (isOnline) "Online" else "Offline"
            tvStatus.setTextColor(
                if (isOnline) getColor(R.color.online_green)
                else getColor(R.color.text_gray)
            )
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnSend.setOnClickListener {
            val text = etMessage.text?.toString()?.trim().orEmpty()
            if (text.isBlank()) return@setOnClickListener
            viewModel.sendMessage(text)
            etMessage.setText("")
        }
    }
}

// ─── Adapter ────────────────────────────────────────────────────────────────

class ChatAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val VIEW_TYPE_DATE_HEADER = 0
        const val VIEW_TYPE_RECEIVED_TEXT = 1
        const val VIEW_TYPE_SENT_TEXT = 2
        const val VIEW_TYPE_RECEIVED_IMAGE = 3
        const val VIEW_TYPE_RECEIVED_FILE = 4
    }

    private var messages: List<ChatMessage> = emptyList()

    fun submitList(newList: List<ChatMessage>) {
        val oldSize = messages.size
        messages = newList
        if (newList.size > oldSize) {
            notifyItemRangeInserted(oldSize, newList.size - oldSize)
        } else {
            notifyDataSetChanged()
        }
    }

    override fun getItemViewType(position: Int): Int {
        val msg = messages[position]
        return when {
            msg.type == MessageType.DATE_HEADER -> VIEW_TYPE_DATE_HEADER
            msg.type == MessageType.IMAGE -> VIEW_TYPE_RECEIVED_IMAGE
            msg.type == MessageType.FILE -> VIEW_TYPE_RECEIVED_FILE
            msg.senderType == SenderType.ME -> VIEW_TYPE_SENT_TEXT
            else -> VIEW_TYPE_RECEIVED_TEXT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_DATE_HEADER -> DateHeaderViewHolder(
                inflater.inflate(R.layout.item_date_header, parent, false)
            )
            VIEW_TYPE_SENT_TEXT -> SentMessageViewHolder(
                inflater.inflate(R.layout.item_message_sent, parent, false)
            )
            VIEW_TYPE_RECEIVED_IMAGE -> ReceivedImageViewHolder(
                inflater.inflate(R.layout.item_message_received, parent, false)
            )
            VIEW_TYPE_RECEIVED_FILE -> ReceivedFileViewHolder(
                inflater.inflate(R.layout.item_message_received, parent, false)
            )
            else -> ReceivedMessageViewHolder(
                inflater.inflate(R.layout.item_message_received, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]
        when (holder) {
            is DateHeaderViewHolder -> holder.bind(msg)
            is ReceivedMessageViewHolder -> holder.bind(msg)
            is SentMessageViewHolder -> holder.bind(msg)
            is ReceivedImageViewHolder -> holder.bind(msg)
            is ReceivedFileViewHolder -> holder.bind(msg)
        }
    }

    override fun getItemCount() = messages.size

    class DateHeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvDate: TextView = view.findViewById(R.id.tvDateHeader)
        fun bind(msg: ChatMessage) { tvDate.text = msg.dateLabel }
    }

    class ReceivedMessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val layoutText: LinearLayout = view.findViewById(R.id.layoutTextBubble)
        private val tvMessage: TextView = view.findViewById(R.id.tvMessage)
        private val tvTimestamp: TextView = view.findViewById(R.id.tvTimestamp)

        fun bind(msg: ChatMessage) {
            layoutText.visibility = View.VISIBLE
            tvMessage.text = msg.text
            tvTimestamp.text = msg.timestamp
        }
    }

    class SentMessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvMessage: TextView = view.findViewById(R.id.tvMessage)
        private val tvTimestamp: TextView = view.findViewById(R.id.tvTimestamp)

        fun bind(msg: ChatMessage) {
            tvMessage.text = msg.text
            tvTimestamp.text = msg.timestamp
        }
    }

    class ReceivedImageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val layoutImage: LinearLayout = view.findViewById(R.id.layoutImageBubble)
        private val tvCaption: TextView = view.findViewById(R.id.tvImageCaption)
        private val tvSubCaption: TextView = view.findViewById(R.id.tvImageSubCaption)
        private val tvTimestamp: TextView = view.findViewById(R.id.tvImageTimestamp)

        fun bind(msg: ChatMessage) {
            layoutImage.visibility = View.VISIBLE
            tvCaption.text = msg.imageCaption
            tvSubCaption.text = msg.imageSubCaption
            tvTimestamp.text = msg.timestamp
        }
    }

    class ReceivedFileViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val layoutFile: LinearLayout = view.findViewById(R.id.layoutFileBubble)
        private val tvFileName: TextView = view.findViewById(R.id.tvFileName)
        private val tvFileSize: TextView = view.findViewById(R.id.tvFileSize)

        fun bind(msg: ChatMessage) {
            layoutFile.visibility = View.VISIBLE
            tvFileName.text = msg.fileName
            tvFileSize.text = msg.fileSize
        }
    }
}
