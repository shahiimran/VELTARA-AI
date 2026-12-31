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

    @Test fun parsesRepeatUntilStopped() {
        val reels = PhoneCommand.Repeat("instagram", "Reels")
        assertEquals(reels, parse("Instagram খুলে Reels scroll করতে থাকো"))
        assertEquals(reels, parse("instagram khule reels scroll korte thako"))
        assertEquals(reels, parse("open Instagram and keep scrolling reels"))
        assertEquals(PhoneCommand.Repeat(section = "Reels"), parse("থামাও বলা পর্যন্ত Reels scroll করো"))
        assertEquals(PhoneCommand.Repeat("youtube", "Shorts"), parse("YouTube Shorts scroll until I stop"))
        assertEquals(PhoneCommand.Repeat("ইউটিউব", "Shorts"), parse("ইউটিউব খুলে শর্টস স্ক্রল করতে থাকো"))
        assertEquals(PhoneCommand.Repeat(), parse("auto scroll"))
        assertEquals(PhoneCommand.Repeat(), parse("scroll করতে থাকো"))
        assertEquals(PhoneCommand.Repeat(intervalSeconds = 5, maxMinutes = 3), parse("৫ সেকেন্ড পর পর ৩ মিনিট scroll করতে থাকো"))
        assertEquals(PhoneCommand.Repeat(intervalSeconds = 3, maxMinutes = 30), parse("every 1 second keep scrolling for 500 minutes"))
    }

    @Test fun repeatNeedsAClearRequest() {
        assertEquals(PhoneCommand.Scroll(true), parse("scroll down"))
        assertEquals(PhoneCommand.Stop, parse("auto scroll বন্ধ করো"))
        assertEquals(PhoneCommand.Stop, parse("stop auto scroll"))
        for (t in listOf("don't keep scrolling", "কেন আমি scroll করতে থাকি", "how do I keep scrolling", "আজকে সারাদিন আমি শুধু বসে বসে scroll করতে থাক")) {
            assertNull(t, parse(t))
        }
        assertEquals(PhoneCommand.Type("keep scrolling"), parse("type keep scrolling"))
    }

    @Test fun routineStopsOnAnythingUnexpected() {
        fun reason(
            elapsed: Long = 1_000, front: String? = "a.b", screen: List<ScreenItem> = emptyList(),
            on: Boolean = true, failures: Int = 0,
        ) = RoutineGuard.stopReason(elapsed, 10, "a.b", front, screen, on, failures)
        assertNull(reason())
        assertNotNull(reason(elapsed = 600_000))
        assertNotNull(reason(front = "other.app"))
        assertNotNull(reason(front = null))
        assertNotNull(reason(on = false))
        assertNotNull(reason(failures = 3))
        assertNotNull(reason(screen = listOf(ScreenItem("I'm not a robot"))))
        assertNotNull(reason(screen = listOf(ScreenItem("", isPassword = true))))
    }
}
