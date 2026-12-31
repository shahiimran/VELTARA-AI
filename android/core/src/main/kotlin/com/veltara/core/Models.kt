package com.veltara.core

data class ChatMessage(
    val id: String,
    val role: Role,
    val text: String,
    val timestamp: Long,
    val state: MessageState = MessageState.COMPLETE,
) {
    enum class Role { USER, ASSISTANT }
    enum class MessageState { COMPLETE, STREAMING, STOPPED, FAILED }
}

data class Project(val id: String, val name: String, val createdAt: Long)

data class ActivityEntry(val timestamp: Long, val message: String)

data class SourceNote(val id: String, val url: String, val title: String, val note: String, val savedAt: Long)

data class Settings(
    val baseUrl: String = "",
    val fastModel: String = "",
    val balancedModel: String = "",
    val mode: ResponseMode = ResponseMode.BALANCED,
    val voiceLocale: String = "bn-BD",
    val animations: Boolean = true,
    /** Consent to send on-screen text to the AI provider so it can plan phone actions. Off by default. */
    val agentEnabled: Boolean = false,
)

data class AppData(
    val tasks: List<Task> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val projects: List<Project> = emptyList(),
    val sources: List<SourceNote> = emptyList(),
    val activity: List<ActivityEntry> = emptyList(),
    val settings: Settings = Settings(),
)
