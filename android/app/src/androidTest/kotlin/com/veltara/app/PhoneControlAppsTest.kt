package com.veltara.app

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.veltara.app.control.ActionResult
import com.veltara.core.PhoneCommand
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Drives Android's own Settings app through the accessibility service. */
@RunWith(AndroidJUnit4::class)
class PhoneControlAppsTest {
    @Before fun on() {
        enableControl()
        shell("am force-stop com.android.settings") // every test starts at the top of the main list
    }

    @After fun off() = disableControl()

    private fun shows(text: String) = automation().rootInActiveWindow
        ?.findAccessibilityNodeInfosByText(text)?.any { it.isVisibleToUser } == true

    private fun front() = automation().rootInActiveWindow?.packageName?.toString()

    private fun perform(action: PhoneCommand) {
        var last = ""
        waitUntil("$action done; last answer: $last") {
            val result = command(action)
            last = result.message
            result is ActionResult.Done
        }
    }

    @Test fun repeatScrollsUntilStopIsTouched() {
        perform(PhoneCommand.Repeat("settings", intervalSeconds = 3))
        waitUntil("two swipes by itself") { (routineScrolls() ?: 0) >= 2 }
        touchStopButton()
        waitUntil("routine stopped") { routineScrolls() == null }
        // Back at the top, the list must stay there: nothing is still swiping.
        repeat(3) {
            command(PhoneCommand.Scroll(down = false))
            SystemClock.sleep(1_000)
        }
        waitUntil("top of list") { shows("Network & internet") }
        SystemClock.sleep(8_000)
        check(shows("Network & internet")) { "Still scrolling after Stop" }
    }

    @Test fun repeatOpensSectionAndStopsWhenAppIsLeft() {
        perform(PhoneCommand.Repeat("settings", section = "Network", intervalSeconds = 3))
        waitUntil("section opened") { shows("Airplane mode") }
        waitUntil("swiping inside it") { (routineScrolls() ?: 0) >= 1 }
        automation().performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
        waitUntil("routine ended after leaving the app") { routineScrolls() == null }
    }

    @Test fun openTapBackScrollHome() {
        perform(PhoneCommand.OpenApp("সেটিংস"))
        waitUntil("Settings in front") { front() == "com.android.settings" && shows("Network") }
        perform(PhoneCommand.Tap("Network"))
        waitUntil("network screen") { shows("Airplane mode") }
        perform(PhoneCommand.Back)
        waitUntil("main list") { shows("Connected devices") }
        perform(PhoneCommand.Scroll(down = true))
        waitUntil("list moved") { !shows("Network & internet") }
        perform(PhoneCommand.Home)
        waitUntil("left Settings") { front() != "com.android.settings" }
    }
}
