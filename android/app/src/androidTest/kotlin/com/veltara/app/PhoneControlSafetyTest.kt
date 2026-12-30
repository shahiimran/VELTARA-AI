package com.veltara.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.veltara.app.control.ActionResult
import com.veltara.core.PhoneCommand
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The limits, checked on a real screen (VELTARA's own). */
@RunWith(AndroidJUnit4::class)
class PhoneControlSafetyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Before fun on() = enableControl()

    @After fun off() = disableControl()

    @Test fun typingWorksButSendingAsksFirst() {
        compose.onNodeWithTag("tab-CHAT").performClick()
        compose.onNodeWithTag("screen-CHAT").assertIsDisplayed()
        compose.waitForIdle()
        var result = command(PhoneCommand.Type("voice text"))
        assertTrue(result.message, result is ActionResult.Done)
        compose.onNodeWithTag("composer").assertTextContains("voice text")
        compose.waitForIdle()
        result = command(PhoneCommand.Tap("পাঠান"))
        assertTrue(result.message, result is ActionResult.Confirm)
        // Nothing was pressed: the draft is still there.
        compose.onNodeWithTag("composer").assertTextContains("voice text")
    }

    @Test fun passwordScreenIsRefused() {
        compose.onNodeWithTag("tab-SETTINGS").performClick()
        compose.onNodeWithTag("screen-SETTINGS").assertIsDisplayed()
        compose.onNodeWithText("API key").performScrollTo()
        compose.waitForIdle()
        val result = command(PhoneCommand.Tap("Save"))
        assertTrue(result.message, result is ActionResult.Refused)
    }
}
