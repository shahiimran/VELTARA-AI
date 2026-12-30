package com.veltara.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.veltara.app.AppViewModel
import com.veltara.app.Screen
import com.veltara.core.ChatMessage
import com.veltara.core.ResponseMode

@Composable
fun ModeSelector(model: AppViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for ((mode, label) in listOf(ResponseMode.FAST to "Smart Fast", ResponseMode.BALANCED to "Balanced")) {
            FilterChip(
                selected = model.data.settings.mode == mode,
                onClick = { model.setSettings { it.copy(mode = mode) } },
                label = { Text(label) },
            )
        }
    }
}

@Composable
fun ChatScreen(model: AppViewModel, onVoice: () -> Unit) {
    val messages = model.data.messages
    val list = rememberLazyListState()
    var confirmClear by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) list.scrollToItem(messages.lastIndex, Int.MAX_VALUE / 2)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("screen-CHAT")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ModeSelector(model)
            Spacer(Modifier.weight(1f))
            if (messages.isNotEmpty()) TextButton(onClick = { confirmClear = true }) { Text("মুছুন") }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = list, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (messages.isEmpty()) item {
                Panel {
                    Heading("নতুন কথোপকথন")
                    if (model.providerReady) Muted("বাংলা বা English-এ লিখুন।")
                    else {
                        Text("AI provider configure না করলে উত্তর আসবে না।", color = Amber)
                        Button(onClick = { model.navigate(Screen.SETTINGS) }) { Text("Settings খুলুন") }
                    }
                }
            }
            items(messages, key = { it.id }) { message ->
                val mine = message.role == ChatMessage.Role.USER
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                    Surface(
                        color = if (mine) MaterialTheme.colorScheme.primaryContainer else SurfaceColor,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth(0.9f),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Muted(if (mine) "আপনি" else "VELTARA")
                            SelectionContainer { Text(message.text.ifEmpty { "…" }) }
                            when (message.state) {
                                ChatMessage.MessageState.STOPPED -> Muted("থামানো হয়েছে — উত্তর অসম্পূর্ণ")
                                ChatMessage.MessageState.FAILED -> Text("ব্যর্থ", color = Red)
                                else -> Unit
                            }
                            if (!mine && message.state == ChatMessage.MessageState.COMPLETE) {
                                TextButton(onClick = { saving = message.text }) { Text("Project-এ save") }
                            }
                        }
                    }
                }
            }
        }
        model.chatError?.let { Text(it, color = Red) }
        val last = messages.lastOrNull()
        if (!model.chatStreaming && model.providerReady && last != null &&
            (last.role == ChatMessage.Role.USER || last.state != ChatMessage.MessageState.COMPLETE)
        ) {
            TextButton(onClick = model::retry) { Text("আবার চেষ্টা করুন") }
        }
        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.Bottom) {
            IconButton(onClick = onVoice) { Icon(Icons.Filled.Mic, "Voice input") }
            OutlinedTextField(
                model.chatDraft, { model.chatDraft = it },
                placeholder = { Text("VELTARA-কে লিখুন…") },
                maxLines = 5,
                modifier = Modifier.weight(1f).testTag("composer"),
            )
            if (model.chatStreaming) {
                IconButton(onClick = model::stopChat) { Icon(Icons.Filled.Stop, "Stop", tint = Red) }
            } else {
                IconButton(
                    enabled = model.chatDraft.isNotBlank(),
                    onClick = { model.send(model.chatDraft) },
                    modifier = Modifier.testTag("send"),
                ) { Icon(Icons.AutoMirrored.Filled.Send, "পাঠান") }
            }
        }
    }

    if (confirmClear) ConfirmDialog(
        "Chat মুছবেন?", "এই ফোনের সব message মুছে যাবে।", "মুছুন",
        onConfirm = model::clearChat, onDismiss = { confirmClear = false },
    )
    saving?.let { text ->
        SaveToProjectDialog(model, onDismiss = { saving = null }) { projectId ->
            val name = "reply-${System.currentTimeMillis()}.md"
            if (model.saveFile(projectId, name, text, false)) model.notice = "$name save হয়েছে"
        }
    }
}

@Composable
fun SaveToProjectDialog(model: AppViewModel, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("কোন project?") },
        text = {
            LazyColumn {
                if (model.data.projects.isEmpty()) item { Text("আগে Projects থেকে একটি project তৈরি করুন।") }
                items(model.data.projects, key = { it.id }) { project ->
                    TextButton(onClick = { onDismiss(); onPick(project.id) }) { Text(project.name) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("থাক") } },
    )
}
