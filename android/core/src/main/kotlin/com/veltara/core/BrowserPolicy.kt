package com.veltara.core

import java.net.URI
import java.net.URLEncoder

enum class LinkDecision { ALLOW, ASK_EXTERNAL, BLOCK }

/** Rules for the user-driven research browser. */
object BrowserPolicy {
    private val external = setOf("tel", "mailto", "sms", "smsto", "geo", "market")

    fun decide(url: String): LinkDecision {
        val scheme = url.substringBefore(':', "").lowercase()
        return when {
            scheme == "https" && host(url) != null -> LinkDecision.ALLOW
            scheme in external -> LinkDecision.ASK_EXTERNAL
            else -> LinkDecision.BLOCK // http, file, content, javascript, data, intent, unknown
        }
    }

    /** Turns address-bar input into an HTTPS URL or a web search. Null when it must not be opened. */
    fun normalize(input: String): String? {
        val text = input.trim()
        if (text.isEmpty()) return null
        if (Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:(?!\\d).*").matches(text)) {
            val upgraded = if (text.startsWith("http://", true)) "https://" + text.substring(7) else text
            return upgraded.takeIf { decide(it) == LinkDecision.ALLOW }
        }
        val looksLikeAddress = ' ' !in text && '.' in text && host("https://$text") != null
        return if (looksLikeAddress) "https://$text"
        else "https://duckduckgo.com/?q=" + URLEncoder.encode(text, "UTF-8")
    }

    private fun host(url: String): String? = try {
        URI(url).let { if (it.rawUserInfo != null) null else it.host }
    } catch (_: Exception) {
        null
    }
}
