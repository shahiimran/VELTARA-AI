package com.veltara.core

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

object AppDataCodec {
    private const val VERSION = 1

    fun encode(data: AppData): String = obj(
        "version" to VERSION,
        "tasks" to data.tasks.map(::task),
        "messages" to data.messages.map {
            obj("id" to it.id, "role" to it.role, "text" to it.text, "timestamp" to it.timestamp, "state" to it.state)
        },
        "projects" to data.projects.map { obj("id" to it.id, "name" to it.name, "createdAt" to it.createdAt) },
        "sources" to data.sources.map {
            obj("id" to it.id, "url" to it.url, "title" to it.title, "note" to it.note, "savedAt" to it.savedAt)
        },
        "activity" to data.activity.map { obj("timestamp" to it.timestamp, "message" to it.message) },
        "settings" to data.settings.let {
            obj(
                "baseUrl" to it.baseUrl, "fastModel" to it.fastModel, "balancedModel" to it.balancedModel,
                "mode" to it.mode, "voiceLocale" to it.voiceLocale, "animations" to it.animations,
                "agentEnabled" to it.agentEnabled,
            )
        },
    ).toString()

    private fun task(t: Task) = obj(
        "id" to t.id, "title" to t.title, "description" to t.description, "status" to t.status,
        "priority" to t.priority, "createdAt" to t.createdAt, "updatedAt" to t.updatedAt, "projectId" to t.projectId,
        "subtasks" to t.subtasks.map { obj("id" to it.id, "title" to it.title, "done" to it.done) },
        "checkpoints" to t.checkpoints.map {
            obj("id" to it.id, "timestamp" to it.timestamp, "note" to it.note, "done" to it.doneStepIds)
        },
        "events" to t.events.map { obj("seq" to it.sequence, "timestamp" to it.timestamp, "message" to it.message) },
    )

    /** Throws on unreadable or newer-format input so that the caller never overwrites it blindly. */
    fun decode(text: String): AppData {
        val root = Json.parseToJsonElement(text) as? JsonObject ?: throw IllegalArgumentException("Not a JSON object")
        val version = root.long("version")
        require(version == VERSION.toLong()) { "Unsupported data version: $version" }
        val settings = root["settings"] as? JsonObject ?: JsonObject(emptyMap())
        return AppData(
            tasks = root.objects("tasks").map(::decodeTask),
            messages = root.objects("messages").map {
                val state = enumOr(it.str("state"), ChatMessage.MessageState.COMPLETE)
                ChatMessage(
                    id = it.str("id")!!, role = enumOr(it.str("role"), ChatMessage.Role.USER),
                    text = it.str("text").orEmpty(), timestamp = it.long("timestamp") ?: 0,
                    // A reply that was streaming when the process died was interrupted, not finished.
                    state = if (state == ChatMessage.MessageState.STREAMING) ChatMessage.MessageState.STOPPED else state,
                )
            },
            projects = root.objects("projects").map {
                Project(it.str("id")!!, it.str("name").orEmpty(), it.long("createdAt") ?: 0)
            },
            sources = root.objects("sources").map {
                SourceNote(it.str("id")!!, it.str("url").orEmpty(), it.str("title").orEmpty(), it.str("note").orEmpty(), it.long("savedAt") ?: 0)
            },
            activity = root.objects("activity").map { ActivityEntry(it.long("timestamp") ?: 0, it.str("message").orEmpty()) },
            settings = Settings(
                baseUrl = settings.str("baseUrl").orEmpty(),
                fastModel = settings.str("fastModel").orEmpty(),
                balancedModel = settings.str("balancedModel").orEmpty(),
                mode = enumOr(settings.str("mode"), ResponseMode.BALANCED),
                voiceLocale = settings.str("voiceLocale") ?: "bn-BD",
                animations = settings.str("animations") != "false",
                agentEnabled = settings.str("agentEnabled") == "true",
            ),
        )
    }

    private fun decodeTask(o: JsonObject) = Task(
        id = o.str("id")!!, title = o.str("title").orEmpty(), description = o.str("description").orEmpty(),
        // An unknown status must never come back as something that looks active or done.
        status = enumOr(o.str("status"), TaskStatus.PAUSED),
        priority = enumOr(o.str("priority"), Priority.NORMAL),
        subtasks = o.objects("subtasks").map { Subtask(it.str("id")!!, it.str("title").orEmpty(), it.bool("done")) },
        createdAt = o.long("createdAt") ?: 0, updatedAt = o.long("updatedAt") ?: 0,
        checkpoints = o.objects("checkpoints").map { c ->
            val done = (c["done"] as? kotlinx.serialization.json.JsonArray)
                ?.map { (it as kotlinx.serialization.json.JsonPrimitive).content }.orEmpty()
            Checkpoint(c.str("id")!!, c.long("timestamp") ?: 0, c.str("note").orEmpty(), done)
        },
        events = o.objects("events").map { TaskEvent(it.long("seq") ?: 0, it.long("timestamp") ?: 0, it.str("message").orEmpty()) },
        projectId = o.str("projectId"),
    )
}

/** Single-file persistence with atomic replace. Unreadable files are set aside, never destroyed. */
class AppStore(private val file: File) {
    data class Loaded(val data: AppData, val quarantined: File?)

    fun load(): Loaded {
        if (!file.exists()) return Loaded(AppData(), null)
        return try {
            Loaded(AppDataCodec.decode(file.readText()), null)
        } catch (e: Exception) {
            val aside = File(file.parentFile, "${file.name}.corrupt-${System.currentTimeMillis()}")
            if (!file.renameTo(aside)) throw IOException("Cannot set aside unreadable data file", e)
            Loaded(AppData(), aside)
        }
    }

    @Synchronized
    fun save(data: AppData) {
        file.parentFile?.mkdirs()
        val temp = File(file.parentFile, "${file.name}.tmp")
        temp.outputStream().use {
            it.write(AppDataCodec.encode(data).toByteArray())
            it.fd.sync()
        }
        Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }
}
