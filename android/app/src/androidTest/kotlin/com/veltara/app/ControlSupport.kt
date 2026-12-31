package com.veltara.app

import android.app.UiAutomation
import android.graphics.Rect
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import com.veltara.app.control.ActionResult
import com.veltara.app.control.ControlService
import com.veltara.core.PhoneCommand

/** The default UiAutomation switches other accessibility services off; this one leaves them running. */
fun automation(): UiAutomation = InstrumentationRegistry.getInstrumentation()
    .getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)

fun shell(command: String) {
    ParcelFileDescriptor.AutoCloseInputStream(automation().executeShellCommand(command)).use { it.readBytes() }
}

fun waitUntil(what: String, condition: () -> Boolean) {
    val end = SystemClock.uptimeMillis() + 20_000
    while (!condition()) {
        check(SystemClock.uptimeMillis() < end) { "Timed out: $what" }
        SystemClock.sleep(250)
    }
}

fun enableControl() {
    automation()
    shell("settings put secure enabled_accessibility_services com.veltara.app/com.veltara.app.control.ControlService")
    shell("settings put secure accessibility_enabled 1")
    waitUntil("control service connected") { ControlService.instance != null }
}

fun disableControl() {
    shell("settings delete secure enabled_accessibility_services")
    waitUntil("control service stopped") { ControlService.instance == null }
}

fun command(command: PhoneCommand): ActionResult {
    lateinit var result: ActionResult
    InstrumentationRegistry.getInstrumentation().runOnMainSync { result = ControlService.instance!!.run(command) }
    return result
}

/** Swipes finished by the running routine, or null when none is running. */
fun routineScrolls(): Int? {
    var count: Int? = null
    InstrumentationRegistry.getInstrumentation().runOnMainSync { count = ControlService.instance?.routineScrolls }
    return count
}

/** Puts a real finger on the floating ■ button. */
fun touchStopButton() {
    val bounds = Rect()
    InstrumentationRegistry.getInstrumentation().runOnMainSync {
        ControlService.instance!!.windows.mapNotNull { it.root }
            .flatMap { it.findAccessibilityNodeInfosByText("Stop") }
            // The status text mentions ■ too, so match the button by its exact description.
            .first { it.contentDescription?.toString() == "Stop" }.getBoundsInScreen(bounds)
    }
    shell("input tap ${bounds.centerX()} ${bounds.centerY()}")
}
