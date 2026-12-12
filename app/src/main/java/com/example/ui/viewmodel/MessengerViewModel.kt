package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SecureTokenStorage
import com.example.data.remote.DirectChatRequest
import com.example.data.remote.MessengerReadRequest
import com.example.data.remote.MessengerReportRequest
import com.example.data.remote.NetworkModule
import com.example.data.remote.SendMessengerMessageRequest
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.WebSocket
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Response

data class MessengerConversation(
    val id: Int,
    val kind: String,
    val title: String,
    val classId: Int?,
    val lastMessage: String,
    val lastMessageAt: String,
    val unread: Int
)

data class MessengerContact(
    val id: Int,
    val name: String,
    val level: String
)

data class MessengerMessage(
    val id: Long,
    val conversationId: Int,
    val senderType: String,
    val senderId: Int,
    val senderName: String,
    val message: String,
    val createdAt: String
)

class MessengerViewModel(application: Application) : AndroidViewModel(application) {
    private val _conversations = MutableStateFlow<List<MessengerConversation>>(emptyList())
    val conversations = _conversations.asStateFlow()
    private val _contacts = MutableStateFlow<List<MessengerContact>>(emptyList())
    val contacts = _contacts.asStateFlow()
    private val _messages = MutableStateFlow<List<MessengerMessage>>(emptyList())
    val messages = _messages.asStateFlow()
    private val _activeConversation = MutableStateFlow<Int?>(null)
    val activeConversation = _activeConversation.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    private val _sending = MutableStateFlow(false)
    val sending = _sending.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val tokenStorage = SecureTokenStorage(application)
    private val api = NetworkModule.createApiService(
        tokenStorage = tokenStorage,
        onUnauthorized = { _error.value = "نشست شما منقضی شده است. دوباره وارد شوید." }
    )
    private var pollingJob: Job? = null
    private var messengerSocket: WebSocket? = null

    init {
        refreshConversations()
        refreshContacts()
    }

    private fun responseJson(response: Response<ResponseBody>): JSONObject {
        val raw = (if (response.isSuccessful) response.body() else response.errorBody())?.string().orEmpty()
        val json = runCatching { JSONObject(raw) }.getOrNull()
        if (!response.isSuccessful) {
            throw IllegalStateException(json?.optString("error")?.takeIf { it.isNotBlank() } ?: "ارتباط با پیام‌رسان ناموفق بود.")
        }
        return json ?: JSONObject()
    }

    fun refreshConversations() {
        viewModelScope.launch {
            try {
                val json = responseJson(api.getMessengerResource("conversations"))
                val array = json.optJSONArray("items")
                val result = buildList {
                    if (array != null) for (i in 0 until array.length()) {
                        val item = array.optJSONObject(i) ?: continue
                        add(
                            MessengerConversation(
                                id = item.optInt("id"),
                                kind = item.optString("kind"),
                                title = item.optString("title").ifBlank { "گفتگوی خصوصی" },
                                classId = item.optInt("class_id").takeIf { it > 0 },
                                lastMessage = item.optString("last_message").takeUnless { it == "null" }.orEmpty(),
                                lastMessageAt = item.optString("last_message_at").takeUnless { it == "null" }.orEmpty(),
                                unread = item.optInt("unread")
                            )
                        )
                    }
                }
                _conversations.value = result
                _error.value = null
            } catch (error: Exception) {
                _error.value = error.message ?: "دریافت گفتگوها انجام نشد."
            }
        }
    }

    fun refreshContacts() {
        viewModelScope.launch {
            try {
                val json = responseJson(api.getMessengerResource("contacts"))
                val array = json.optJSONArray("items")
                _contacts.value = buildList {
                    if (array != null) for (i in 0 until array.length()) {
                        val item = array.optJSONObject(i) ?: continue
                        add(MessengerContact(item.optInt("id"), item.optString("name"), item.optString("level")))
                    }
                }
            } catch (error: Exception) {
                _error.value = error.message ?: "دریافت فهرست هم‌کلاسی‌ها انجام نشد."
            }
        }
    }

    fun startDirectChat(studentId: Int) {
        viewModelScope.launch {
            try {
                val json = responseJson(api.startDirectChat(body = DirectChatRequest(studentId)))
                val id = json.optInt("conversation_id")
                if (id > 0) {
                    refreshConversations()
                    openConversation(id)
                }
            } catch (error: Exception) {
                _error.value = error.message ?: "شروع گفتگو انجام نشد."
            }
        }
    }

    fun openConversation(id: Int) {
        pollingJob?.cancel()
        messengerSocket?.close(1000, "switch conversation")
        messengerSocket = null
        _activeConversation.value = id
        _messages.value = emptyList()
        pollingJob = viewModelScope.launch {
            _loading.value = true
            loadNewMessages(id, 0L)
            markRead(id)
            messengerSocket = NetworkModule.openMessengerSocket(tokenStorage, id) {
                viewModelScope.launch {
                    loadNewMessages(id, _messages.value.lastOrNull()?.id ?: 0L)
                    markRead(id)
                    refreshConversations()
                }
            }
            _loading.value = false
            while (_activeConversation.value == id) {
                delay(15000)
                loadNewMessages(id, _messages.value.lastOrNull()?.id ?: 0L)
                markRead(id)
                refreshConversations()
            }
        }
    }

    private suspend fun loadNewMessages(conversationId: Int, after: Long) {
        try {
            val json = responseJson(
                api.getMessengerResource("messages", conversationId = conversationId, after = after)
            )
            val array = json.optJSONArray("items")
            val incoming = buildList {
                if (array != null) for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    add(
                        MessengerMessage(
                            id = item.optLong("id"),
                            conversationId = item.optInt("conversation_id"),
                            senderType = item.optString("sender_type"),
                            senderId = item.optInt("sender_id"),
                            senderName = item.optString("sender_name").ifBlank { "عضو گفتگو" },
                            message = item.optString("message"),
                            createdAt = item.optString("created_at")
                        )
                    )
                }
            }
            if (incoming.isNotEmpty()) {
                _messages.value = (_messages.value + incoming).distinctBy { it.id }.sortedBy { it.id }
            }
            _error.value = null
        } catch (error: Exception) {
            _error.value = error.message ?: "دریافت پیام‌ها انجام نشد."
        }
    }

    private suspend fun markRead(conversationId: Int) {
        runCatching { api.markMessengerRead(body = MessengerReadRequest(conversationId)) }
    }

    fun sendMessage(text: String) {
        val conversationId = _activeConversation.value ?: return
        val safeText = text.trim()
        if (safeText.isEmpty() || _sending.value) return
        viewModelScope.launch {
            _sending.value = true
            try {
                responseJson(api.sendMessengerMessage(body = SendMessengerMessageRequest(conversationId, safeText)))
                loadNewMessages(conversationId, _messages.value.lastOrNull()?.id ?: 0L)
                refreshConversations()
            } catch (error: Exception) {
                _error.value = error.message ?: "ارسال پیام انجام نشد."
            } finally {
                _sending.value = false
            }
        }
    }

    fun reportMessage(messageId: Long) {
        viewModelScope.launch {
            try {
                responseJson(
                    api.reportMessengerMessage(
                        body = MessengerReportRequest(messageId.toInt(), "گزارش پیام نامناسب توسط زبان‌آموز")
                    )
                )
                _error.value = "گزارش برای بررسی مدیر آموزش ارسال شد."
            } catch (error: Exception) {
                _error.value = error.message ?: "ثبت گزارش انجام نشد."
            }
        }
    }

    fun closeConversation() {
        pollingJob?.cancel()
        pollingJob = null
        messengerSocket?.close(1000, "conversation closed")
        messengerSocket = null
        _activeConversation.value = null
        _messages.value = emptyList()
        refreshConversations()
    }

    override fun onCleared() {
        pollingJob?.cancel()
        messengerSocket?.close(1000, "view model cleared")
        messengerSocket = null
        super.onCleared()
    }
}
