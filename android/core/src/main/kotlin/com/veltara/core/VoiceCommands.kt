package com.veltara.core

enum class Destination { HOME, CHAT, TASKS, PROJECTS, BROWSER, SETTINGS, CODE_STUDIO }

enum class TaskAction { PAUSE, RESUME, CANCEL }

sealed interface VoiceCommand {
    data class Navigate(val destination: Destination) : VoiceCommand
    data class ControlTask(val action: TaskAction) : VoiceCommand
    /** Not a command: the transcript goes to the chat box for the user to review. */
    data class Dictation(val text: String) : VoiceCommand
}

/**
 * Small fixed vocabulary for VELTARA's own screens (Bangla, English, Banglish).
 * A command needs a verb or must be just the destination name, so ordinary sentences
 * that merely mention "task" or "project" stay dictation.
 */
object VoiceCommandParser {
    private val destinations = listOf(
        Destination.CODE_STUDIO to listOf("code studio", "coding studio", "কোড স্টুডিও", "কোডিং স্টুডিও"),
        Destination.TASKS to listOf("task center", "task centre", "tasks", "task", "টাস্ক সেন্টার", "টাস্ক", "কাজের তালিকা"),
        Destination.BROWSER to listOf("browser workspace", "browser", "ব্রাউজার ওয়ার্কস্পেস", "ব্রাউজার"),
        Destination.PROJECTS to listOf("projects", "project", "প্রজেক্ট", "প্রোজেক্ট"),
        Destination.SETTINGS to listOf("settings", "setting", "সেটিংস", "সেটিং"),
        Destination.CHAT to listOf("chat", "চ্যাট"),
        Destination.HOME to listOf("home", "হোম"),
    )
    private val verbs = listOf(
        "open", "show", "go to", "go back", "back to", "take me", "kholo", "khulo", "dekhao", "jao",
        "খোলো", "খুলো", "খুলুন", "খোল", "দেখাও", "দেখান", "যাও", "যান", "ফিরে", "চলো",
    )
    private val taskWords = listOf("task", "kaj", "kaaj", "কাজ", "টাস্ক")
    private val actions = listOf(
        TaskAction.PAUSE to listOf("pause", "পজ", "বিরতি", "থামাও", "thamao"),
        TaskAction.RESUME to listOf("resume", "continue", "রিজিউম", "আবার শুরু", "চালু করো", "চালিয়ে যাও", "chalu koro"),
        TaskAction.CANCEL to listOf("cancel", "stop", "বাতিল", "বন্ধ করো", "bondho koro", "batil"),
    )
    private val fillers = setOf(
        "the", "my", "me", "please", "to", "this", "that", "amar", "ei", "e", "a",
        "আমার", "এই", "টা", "এ", "তে", "করো", "করুন", "দাও", "প্লিজ", "koro",
    )

    fun parse(transcript: String): VoiceCommand {
        val original = transcript.trim()
        // Keeps letters, digits and Bangla vowel signs (Unicode marks); everything else splits words.
        val words = original.lowercase().split(Regex("[^\\p{L}\\p{M}\\p{N}]+")).filter { it.isNotEmpty() }
        if (words.isEmpty() || words.size > 7) return VoiceCommand.Dictation(original)

        for ((action, names) in actions) {
            val rest = strip(words, names) ?: continue
            val afterTask = strip(rest, taskWords) ?: continue
            if (afterTask.all { it in fillers }) return VoiceCommand.ControlTask(action)
        }
        for ((destination, names) in destinations) {
            var rest = strip(words, names, suffixes = listOf("এ", "ে", "তে")) ?: continue
            var hasVerb = false
            while (true) {
                rest = strip(rest, verbs) ?: break
                hasVerb = true
            }
            val leftover = rest.filterNot { it in fillers }
            if (leftover.isEmpty() && (hasVerb || rest.size == 0)) return VoiceCommand.Navigate(destination)
        }
        return VoiceCommand.Dictation(original)
    }

    /** Removes the first whole-word occurrence of any phrase; null when none is present. */
    private fun strip(words: List<String>, phrases: List<String>, suffixes: List<String> = emptyList()): List<String>? {
        for (phrase in phrases) {
            val target = phrase.split(' ')
            for (start in 0..words.size - target.size) {
                val matches = target.indices.all { i ->
                    val word = words[start + i]
                    word == target[i] || (i == target.lastIndex && suffixes.any { word == target[i] + it || word == "${target[i]}-$it" })
                }
                if (matches) return words.subList(0, start) + words.subList(start + target.size, words.size)
            }
        }
        return null
    }
}
