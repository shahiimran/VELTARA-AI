package com.veltara.core

import com.veltara.core.AgentElement.Kind.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.*
import org.junit.Test

class AgentTest {
    private class Model(vararg replies: String) : ModelProvider {
        val replies = ArrayDeque(replies.toList())
        val requests = ArrayList<ChatRequest>()
        override fun stream(request: ChatRequest): Flow<String> {
            requests += request
            return flowOf(replies.removeFirstOrNull() ?: """{"action":"scroll","direction":"down"}""")
        }
    }

    private class Device(var screen: AgentScreen, var answer: Boolean = false) : AgentDevice {
        val done = ArrayList<String>()
        val asked = ArrayList<String>()
        var waiting: CompletableDeferred<Boolean>? = null
        private fun act(what: String) = Outcome(true, what).also { done += what }
        override fun observe() = screen
        override fun open(app: String) = act("open $app")
        override fun tap(element: Int) = act("tap $element")
        override fun type(text: String) = act("type $text")
        override fun enter() = act("enter")
        override fun scroll(down: Boolean) = act("scroll $down")
        override fun back() = act("back")
        override fun home() = act("home")
        override suspend fun confirm(question: String): Boolean {
            asked += question
            return waiting?.await() ?: answer
        }
        override fun report(status: String) = Unit
    }

    private val youtube = AgentScreen(
        "youtube",
        listOf(AgentElement("Search", BUTTON), AgentElement("Search YouTube", FIELD), AgentElement("Subscribe", BUTTON), AgentElement("Views", TEXT), AgentElement("Wi-Fi", SWITCH)),
    )

    private fun run(model: Model, device: Device, steps: Int = 15) =
        runBlocking { Agent(model, "m", device, steps, settleMillis = 0).run("lofi গান খোঁজো") }

    @Test fun followsStepsUntilDone() {
        val model = Model(
            """{"action":"open","app":"YouTube"}""",
            "```json\n{\"action\":\"tap\",\"element\":0}\n```",
            """{"action":"type","text":"lofi"}""",
            """{"action":"enter"}""",
            """{"action":"done","message":"হয়ে গেছে"}""",
        )
        val device = Device(youtube)
        assertEquals("হয়ে গেছে", run(model, device))
        assertEquals(listOf("open YouTube", "tap 0", "type lofi", "enter"), device.done)
        assertTrue("searching needs no question", device.asked.isEmpty())
        val last = model.requests.last().messages.last().content
        assertTrue(last, "1. open YouTube: ok" in last && "[2] button Subscribe" in last && "GOAL: lofi" in last)
    }

    @Test fun asksBeforeChangingAccountsOrSettingsAndStopsOnNo() {
        for (element in listOf(2, 4)) {
            val device = Device(youtube, answer = false)
            run(Model("""{"action":"tap","element":$element}"""), device)
            assertEquals(1, device.asked.size)
            assertTrue(device.done.isEmpty())
        }
        val yes = Device(youtube, answer = true)
        run(Model("""{"action":"tap","element":2}""", """{"action":"done"}"""), yes)
        assertEquals(listOf("tap 2"), yes.done)
        for (label in listOf("Send", "Add friend", "Accept", "OK", "Delete", "পাঠান", "লাইক")) {
            assertTrue(label, AgentGuard.needsConfirmation(AgentElement(label, BUTTON)))
        }
        for (label in listOf("Search", "Network & internet", "Next video", "Library")) {
            assertFalse(label, AgentGuard.needsConfirmation(AgentElement(label, BUTTON)))
        }
    }

    @Test fun enterInAChatBoxNeedsAYes() {
        val chat = AgentScreen("chat", listOf(AgentElement("Message", FIELD)))
        val device = Device(chat, answer = false)
        run(Model("""{"action":"enter"}"""), device)
        assertEquals(1, device.asked.size)
        assertTrue(device.done.isEmpty())
    }

    @Test fun neverSendsARefusedScreenToTheModel() {
        val model = Model()
        val result = run(model, Device(AgentScreen("com.bkash", emptyList(), refusal = "টাকার app")))
        assertTrue(result, "টাকার app" in result)
        assertTrue(model.requests.isEmpty())
    }

    @Test fun isBounded() {
        val loop = Device(youtube)
        assertTrue("বারবার" in run(Model(), loop))
        assertEquals(2, loop.done.size)
        val steps = Device(youtube)
        run(Model("""{"action":"back"}""", """{"action":"home"}""", """{"action":"back"}"""), steps, steps = 3)
        assertEquals(3, steps.done.size)
        val garbage = Device(youtube)
        assertTrue("বোঝা" in run(Model("sure!", "{\"action\":\"format\"}"), garbage))
        assertTrue(garbage.done.isEmpty())
    }

    @Test fun cancelWhileAskingDoesNothing() = runBlocking {
        val device = Device(youtube).apply { waiting = CompletableDeferred() }
        val job = launch { Agent(Model("""{"action":"tap","element":2}"""), "m", device, settleMillis = 0).run("x") }
        while (device.asked.isEmpty()) yield()
        job.cancel()
        device.waiting!!.complete(true)
        job.join()
        assertTrue(device.done.isEmpty())
    }
}
