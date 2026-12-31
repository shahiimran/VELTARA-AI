package com.veltara.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.veltara.app.control.ActionResult
import com.veltara.app.control.ControlService
import com.veltara.core.AppData
import com.veltara.core.AppStore
import com.veltara.core.Settings
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.InputStream
import java.net.InetAddress
import java.net.ServerSocket
import kotlin.concurrent.thread

/** Stands in for the AI provider: answers each request with the next step, chosen from the screen it was sent. */
private class FakeModel(private val reply: (String) -> String) {
    private val server = ServerSocket(0, 10, InetAddress.getByName("127.0.0.1"))
    val url = "http://127.0.0.1:${server.localPort}/v1"
    val requests = java.util.Collections.synchronizedList(ArrayList<String>())

    init {
        thread(isDaemon = true) {
            while (!server.isClosed) {
                runCatching {
                    server.accept().use { socket ->
                        val input = socket.getInputStream()
                        var length = 0
                        while (true) {
                            val line = input.line()
                            if (line.isEmpty()) break
                            if (line.startsWith("Content-Length:", ignoreCase = true)) length = line.substringAfter(':').trim().toInt()
                        }
                        val bytes = ByteArray(length)
                        var read = 0
                        while (read < length) read += input.read(bytes, read, length - read).also { check(it > 0) }
                        val body = bytes.decodeToString()
                        requests += body
                        val content = reply(body).replace("\\", "\\\\").replace("\"", "\\\"")
                        socket.getOutputStream().write(
                            ("HTTP/1.1 200 OK\r\nContent-Type: text/event-stream\r\nConnection: close\r\n\r\n" +
                                "data: {\"choices\":[{\"delta\":{\"content\":\"$content\"}}]}\n\ndata: [DONE]\n\n").toByteArray()
                        )
                    }
                }
            }
        }
    }

    private fun InputStream.line(): String {
        val text = StringBuilder()
        while (true) {
            val c = read()
            if (c < 0 || c == '\n'.code) return text.toString().trimEnd('\r')
            text.append(c.toChar())
        }
    }

    fun close() = server.close()
}

/** The number the prompt gave the first element whose line contains [label]. */
private fun numberOf(body: String, label: String): String? =
    Regex("\\[(\\d+)] [a-z]+ [^\\[]*?" + Regex.escape(label)).find(body)?.groupValues?.get(1)

@RunWith(AndroidJUnit4::class)
class AgentTest {
    private val data = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "veltara.json")
    private var model: FakeModel? = null

    @Before fun on() {
        enableControl()
        shell("am force-stop com.android.settings")
    }

    @After fun off() {
        model?.close()
        data.delete()
        disableControl()
        shell("am force-stop com.android.settings")
    }

    private fun shows(text: String) = automation().rootInActiveWindow
        ?.findAccessibilityNodeInfosByText(text)?.any { it.isVisibleToUser } == true

    private fun start(reply: (String) -> String): FakeModel {
        val fake = FakeModel(reply).also { model = it }
        AppStore(data).save(AppData(settings = Settings(baseUrl = fake.url, balancedModel = "fake", agentEnabled = true)))
        lateinit var result: ActionResult
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            result = ControlService.instance!!.startAgent("open the network settings")
        }
        assertTrue(result.message, result is ActionResult.Done)
        return fake
    }

    private fun finished(): String? {
        var message: String? = null
        InstrumentationRegistry.getInstrumentation().runOnMainSync { message = ControlService.instance?.lastAgentMessage }
        return message
    }

    @Test fun carriesOutSeveralStepsFromOneRequest() {
        val fake = start { body ->
            val network = numberOf(body, "Network & internet")
            when {
                "Airplane mode" in body -> """{"action":"done","message":"network screen open"}"""
                network != null -> """{"action":"tap","element":$network}"""
                else -> """{"action":"open","app":"settings"}"""
            }
        }
        waitUntil("agent finished") { finished() != null }
        assertTrue("${finished()} after ${fake.requests.size} requests", finished() == "network screen open")
        assertTrue(shows("Airplane mode"))
    }

    @Test fun asksBeforeFlippingASwitchAndRespectsNo() {
        start { body ->
            val airplane = numberOf(body, "Airplane mode")
            val network = numberOf(body, "Network & internet")
            when {
                airplane != null -> """{"action":"tap","element":$airplane}"""
                network != null -> """{"action":"tap","element":$network}"""
                else -> """{"action":"open","app":"settings"}"""
            }
        }
        waitUntil("asked before the switch") { overlayButton("না") != null }
        touch(overlayButton("না")!!)
        waitUntil("agent stopped") { finished() != null }
        assertTrue(finished(), finished()!!.startsWith("আপনি না বলেছেন"))
        assertTrue(shows("Airplane mode"))
    }
}
