package com.veltara.core

import org.junit.Assert.*
import org.junit.Test

class CommandAndPolicyTest {
    private fun nav(d: Destination) = VoiceCommand.Navigate(d)

    @Test fun exampleCommandsFromTheBrief() {
        val cases = mapOf(
            "Task Center খোলো" to nav(Destination.TASKS),
            "Open Code Studio" to nav(Destination.CODE_STUDIO),
            "Browser workspace খোলো" to nav(Destination.BROWSER),
            "এই কাজ pause করো" to VoiceCommand.ControlTask(TaskAction.PAUSE),
            "আমার project দেখাও" to nav(Destination.PROJECTS),
            "Home-এ ফিরে যাও" to nav(Destination.HOME),
        )
        for ((text, expected) in cases) assertEquals(text, expected, VoiceCommandParser.parse(text))
    }

    @Test fun banglaAndBanglishVariants() {
        assertEquals(nav(Destination.SETTINGS), VoiceCommandParser.parse("সেটিংস খোলো।"))
        assertEquals(nav(Destination.CHAT), VoiceCommandParser.parse("chat kholo"))
        assertEquals(nav(Destination.TASKS), VoiceCommandParser.parse("Tasks"))
        assertEquals(VoiceCommand.ControlTask(TaskAction.CANCEL), VoiceCommandParser.parse("এই কাজ বন্ধ করো"))
        assertEquals(VoiceCommand.ControlTask(TaskAction.RESUME), VoiceCommandParser.parse("resume this task"))
    }

    @Test fun ordinarySentencesStayDictation() {
        for (text in listOf(
            "আমার project এর জন্য একটা plan লিখে দাও",
            "how do I open a project in Android Studio",
            "stop",
            "কাজ নিয়ে চিন্তা হচ্ছে",
            "don't pause this task",
            "",
        )) assertTrue(text, VoiceCommandParser.parse(text) is VoiceCommand.Dictation)
    }

    @Test fun browserPolicy() {
        assertEquals("https://example.com/a", BrowserPolicy.normalize("example.com/a"))
        assertEquals("https://example.com", BrowserPolicy.normalize("http://example.com"))
        assertEquals("https://duckduckgo.com/?q=kotlin+flow", BrowserPolicy.normalize("kotlin flow"))
        for (bad in listOf("javascript:alert(1)", "file:///sdcard/a", "intent://x#Intent;end", "data:text/html,hi", "https://bank.com@evil.test", "")) {
            assertNull(bad, BrowserPolicy.normalize(bad))
        }
        assertEquals(LinkDecision.ASK_EXTERNAL, BrowserPolicy.decide("tel:123"))
        assertEquals(LinkDecision.BLOCK, BrowserPolicy.decide("http://example.com"))
    }
}
