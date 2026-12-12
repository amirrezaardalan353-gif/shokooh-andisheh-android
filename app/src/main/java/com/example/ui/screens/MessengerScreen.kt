package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.Routes
import com.example.ui.components.StudentBottomNavBar
import com.example.ui.theme.ShokoohTheme
import com.example.ui.viewmodel.MessengerConversation
import com.example.ui.viewmodel.MessengerViewModel

@Composable
fun MessengerScreen(
    viewModel: MessengerViewModel,
    currentStudentId: Int,
    onNavigate: (String) -> Unit
) {
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val activeId by viewModel.activeConversation.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val sending by viewModel.sending.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    var showContacts by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    val active = conversations.firstOrNull { it.id == activeId }

    LaunchedEffect(Unit) {
        viewModel.refreshConversations()
        viewModel.refreshContacts()
    }
    LaunchedEffect(activeId) {
        if (activeId == null) {
            while (true) {
                delay(10000)
                viewModel.refreshConversations()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            StudentBottomNavBar(currentRoute = Routes.MESSAGES, onNavigate = onNavigate)
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).imePadding()
        ) {
            if (activeId == null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("پیام‌رسان شکوه", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("گفتگوهای خصوصی و گروه‌های کلاسی", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row {
                        IconButton(onClick = { viewModel.refreshConversations(); viewModel.refreshContacts() }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "به‌روزرسانی")
                        }
                        IconButton(onClick = { showContacts = !showContacts }) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = "گفتگوی جدید")
                        }
                    }
                }
                if (error != null) {
                    Text(error.orEmpty(), modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                if (showContacts) {
                    Text("شروع گفتگوی خصوصی با هم‌کلاسی‌ها", modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp), style = MaterialTheme.typography.titleSmall)
                    LazyColumn(modifier = Modifier.fillMaxWidth().weight(0.42f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(contacts, key = { it.id }) { contact ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                onClick = { showContacts = false; viewModel.startDirectChat(contact.id) },
                                colors = CardDefaults.cardColors(containerColor = ShokoohTheme.colors.surfaceCard)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(40.dp)) {
                                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.padding(9.dp), tint = MaterialTheme.colorScheme.primary)
                                    }
                                    Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                        Text(contact.name, fontWeight = FontWeight.SemiBold)
                                        Text(contact.level, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("گفتگو")
                                }
                            }
                        }
                    }
                }
                Text("گفتگوهای شما", modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 6.dp), style = MaterialTheme.typography.titleMedium)
                if (conversations.isEmpty()) {
                    Column(modifier = Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("هنوز گفتگویی ندارید", style = MaterialTheme.typography.titleMedium)
                        Text("گروه کلاس‌ها پس از ورود اعضا ساخته می‌شود.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = { showContacts = true; viewModel.refreshContacts() }, modifier = Modifier.padding(top = 12.dp)) { Text("شروع گفتگوی جدید") }
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(conversations, key = { it.id }) { item ->
                            ConversationRow(item = item, onClick = { viewModel.openConversation(item.id) })
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.closeConversation(); draft = "" }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(active?.title ?: "گفتگو", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(if (active?.kind == "class") "گروه کلاس" else "گفتگوی خصوصی", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (loading) Text("در حال دریافت…", style = MaterialTheme.typography.labelSmall)
                }
                if (error != null) {
                    Text(error.orEmpty(), modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow),
                    reverseLayout = false,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        val mine = message.senderType == "student" && message.senderId == currentStudentId
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
                            horizontalArrangement = if (mine) Arrangement.Start else Arrangement.End
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(0.86f),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (mine) MaterialTheme.colorScheme.primaryContainer else ShokoohTheme.colors.surfaceCard
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    if (!mine) Text(message.senderName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text(message.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(message.createdAt, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (!mine) {
                                            IconButton(onClick = { viewModel.reportMessage(message.id) }, modifier = Modifier.size(28.dp)) {
                                                Icon(Icons.Filled.Report, contentDescription = "گزارش پیام", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(17.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it.take(3000) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("پیام بنویسید…") },
                        maxLines = 4,
                        shape = RoundedCornerShape(22.dp)
                    )
                    IconButton(
                        onClick = { viewModel.sendMessage(draft); draft = "" },
                        enabled = draft.isNotBlank() && !sending
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "ارسال پیام", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(item: MessengerConversation, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = ShokoohTheme.colors.surfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(46.dp)) {
                Icon(if (item.kind == "class") Icons.Filled.Group else Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.padding(11.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(item.lastMessage.ifBlank { if (item.kind == "class") "گفتگوی گروهی کلاس" else "شروع گفتگو" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            if (item.unread > 0) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Text(item.unread.toString(), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
