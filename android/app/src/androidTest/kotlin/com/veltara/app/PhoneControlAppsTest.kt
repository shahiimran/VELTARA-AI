package com.veltara.app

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
    @Before fun on() = enableControl()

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
