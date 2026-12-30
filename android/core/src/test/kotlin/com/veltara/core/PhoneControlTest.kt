package com.veltara.core

import org.junit.Assert.*
import org.junit.Test

class PhoneControlTest {
    private fun parse(text: String) = PhoneCommandParser.parse(text)

    @Test fun parsesBanglaBanglishAndEnglish() {
        for (t in listOf("open YouTube", "YouTube kholo", "YouTube খোলো।", "YouTube open koro")) {
            assertEquals(t, PhoneCommand.OpenApp("YouTube"), parse(t))
        }
        assertEquals(PhoneCommand.OpenApp("ইউটিউব"), parse("ইউটিউব চালু করো"))
        assertEquals(PhoneCommand.Tap("Search"), parse("tap on Search"))
        assertEquals(PhoneCommand.Tap("সার্চ"), parse("সার্চ এ ক্লিক করো"))
        assertEquals(PhoneCommand.Tap("Send"), parse("Send chapo"))
        assertEquals(PhoneCommand.Type("আমি আসছি"), parse("লেখো আমি আসছি"))
        assertEquals(PhoneCommand.Type("lofi song"), parse("type lofi song"))
        assertEquals(PhoneCommand.Scroll(true), parse("নিচে যাও"))
        assertEquals(PhoneCommand.Scroll(false), parse("upore jao"))
        assertEquals(PhoneCommand.Back, parse("পিছনে যাও"))
        assertEquals(PhoneCommand.Home, parse("go home"))
        assertEquals(PhoneCommand.Stop, parse("থামো"))
    }

    @Test fun ordinaryTalkDoesNothing() {
        for (t in listOf("", "আজকে কী করবো", "how are you", "open", "আমার জন্য একটা চিঠি লিখে দাও")) assertNull(t, parse(t))
    }

    @Test fun matcherPrefersExactAndRefusesGuessing() {
        val labels = listOf("Search settings", "Search", "Send photo", "Send file")
        assertEquals(LabelMatcher.Match.Found(1), LabelMatcher.find(labels, "search"))
        assertEquals(LabelMatcher.Match.Found(1), LabelMatcher.find(labels, "সার্চ"))
        assertEquals(LabelMatcher.Match.Ambiguous, LabelMatcher.find(labels, "send"))
        assertEquals(LabelMatcher.Match.None, LabelMatcher.find(labels, "camera"))
        assertEquals(LabelMatcher.Match.None, LabelMatcher.find(emptyList(), "x"))
    }

    @Test fun guardRefusesMoneyPasswordAndGrantScreens() {
        val plain = listOf(ScreenItem("Search"), ScreenItem("Shipping and spinning"))
        assertNull(ScreenGuard.refusal("com.google.android.youtube", plain))
        for (app in listOf("com.bKash.customerapp", "com.konasl.nagad", "com.example.mybank", "com.google.android.permissioncontroller", "com.google.android.packageinstaller")) {
            assertNotNull(app, ScreenGuard.refusal(app, plain))
        }
        assertNotNull(ScreenGuard.refusal("a.b", listOf(ScreenItem("", isPassword = true))))
        for (text in listOf("Enter OTP", "আপনার PIN দিন", "ওটিপি লিখুন", "Verification code", "Password")) {
            assertNotNull(text, ScreenGuard.refusal("a.b", listOf(ScreenItem(text))))
        }
    }

    @Test fun consequentialButtonsNeedConfirmation() {
        for (l in listOf("Send", "Delete chat", "Buy now", "Video call", "পাঠান", "মুছে ফেলুন", "Uninstall", "Allow")) {
            assertTrue(l, ScreenGuard.needsConfirmation(l))
        }
        for (l in listOf("Search", "Display", "Next", "Callum", "Postal address", "Settings")) {
            assertFalse(l, ScreenGuard.needsConfirmation(l))
        }
    }
}
