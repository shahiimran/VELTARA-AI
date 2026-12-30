package com.veltara.app

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class SmokeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun screenshot(name: String) {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        val dir = File(instrumentation.targetContext.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun everyTabOpens() {
        compose.onNodeWithTag("screen-HOME").assertIsDisplayed()
        screenshot("01-home")
        listOf("CHAT", "TASKS", "PROJECTS", "BROWSER", "SETTINGS").forEachIndexed { index, name ->
            compose.onNodeWithTag("tab-$name").performClick()
            compose.onNodeWithTag("screen-$name").assertIsDisplayed()
            screenshot("0${index + 2}-${name.lowercase()}")
        }
    }

    @Test fun taskCanBeCreatedPausedByVoiceTextAndResumed() {
        compose.onNodeWithTag("tab-TASKS").performClick()
        compose.onNodeWithTag("new-task").performClick()
        compose.onNodeWithTag("task-title").performTextInput("Smoke test task")
        compose.onNodeWithTag("task-create").performClick()
        compose.onNodeWithTag("task-start").performClick()
        compose.runOnUiThread { compose.activity.appModel().onTranscript("এই কাজ pause করো") }
        compose.onNodeWithTag("task-status").assertTextContains("Paused", substring = true)
        screenshot("07-task-paused")
        compose.onNodeWithTag("task-resume").performClick()
        compose.onNodeWithTag("task-status").assertTextContains("Running", substring = true)
    }

    private fun MainActivity.appModel(): AppViewModel =
        androidx.lifecycle.ViewModelProvider(this)[AppViewModel::class.java]
}
