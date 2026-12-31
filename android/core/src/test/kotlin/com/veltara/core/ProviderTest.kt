package com.veltara.core

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import java.net.InetSocketAddress

/** Runs the real client against a local server; no real AI provider is contacted. */
class ProviderTest {
    private var server: HttpServer? = null
    private var authorization: String? = null
    private var body = ""

    @After fun stop() { server?.stop(0) }

    private fun serve(status: Int, reply: String, hold: Boolean = false, location: String? = null): String {
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/v1/chat/completions") { exchange ->
            authorization = exchange.requestHeaders.getFirst("Authorization")
            body = exchange.requestBody.readBytes().decodeToString()
            location?.let { exchange.responseHeaders.add("Location", it) }
            exchange.sendResponseHeaders(status, 0)
            exchange.responseBody.write(reply.toByteArray())
            exchange.responseBody.flush()
            if (hold) Thread.sleep(5_000)
            exchange.close()
        }
        s.start()
        server = s
        return "http://127.0.0.1:${s.address.port}/v1"
    }

    private fun delta(text: String) = "data: {\"choices\":[{\"delta\":{\"content\":\"$text\"}}]}\n\n"
    private val request = ChatRequest(listOf(PromptMessage("user", "হ্যালো")), "test-model", ResponseMode.FAST)

    @Test fun streamsPiecesAndSendsKey() = runBlocking {
        val url = serve(200, ": ping\n\n" + delta("স্বা") + delta("গতম") + "data: [DONE]\n\n")
        assertEquals("স্বাগতম", OpenAiCompatibleProvider(url, "test-key").stream(request).toList().joinToString(""))
        assertEquals("Bearer test-key", authorization)
        assertTrue(body.contains("\"stream\":true") && body.contains("হ্যালো"))
    }

    @Test fun httpErrorsAndRedirectsFail() {
        for ((status, location) in listOf(401 to null, 302 to "https://example.com/")) {
            val url = serve(status, "", location = location)
            val error = assertThrows(ProviderException::class.java) {
                runBlocking { OpenAiCompatibleProvider(url, "k").stream(request).toList() }
            }
            assertTrue(error.message!!.contains("$status"))
            stop()
        }
    }

    @Test fun emptyReplyIsAnErrorNotASuccess() {
        val url = serve(200, "data: [DONE]\n\n")
        assertThrows(ProviderException::class.java) { runBlocking { OpenAiCompatibleProvider(url, "").stream(request).toList() } }
    }

    @Test fun stoppingDoesNotWaitForTheServer() = runBlocking {
        val url = serve(200, delta("one"), hold = true)
        val first = withTimeout(3_000) { OpenAiCompatibleProvider(url, "").stream(request).first() }
        assertEquals("one", first)
    }

    @Test fun onlyHttpsOrThisPhone() {
        assertThrows(ProviderException::class.java) { Endpoint.validate("http://example.com/v1") }
        assertThrows(ProviderException::class.java) { Endpoint.validate("https://user@example.com") }
        assertEquals("https://example.com/v1", Endpoint.validate(" https://example.com/v1/ "))
        assertEquals("https://example.com", Endpoint.origin("https://example.com/v1"))
    }

    @Test fun stepParsingStripsNumbering() {
        assertEquals(listOf("নকশা করো", "Build", "Test"), Prompts.parseSteps("1. নকশা করো\n\n- Build\n৩) Test\n```"))
    }

    @Test fun geminiPresetLeavesRoomForThinking() {
        val gemini = OpenAiCompatibleProvider(ProviderPreset.GEMINI.baseUrl, "k").body(request)
        assertTrue(gemini, gemini.contains("\"max_tokens\":4696") && gemini.contains("\"reasoning_effort\":\"low\""))
        val balanced = OpenAiCompatibleProvider(ProviderPreset.GEMINI.baseUrl, "k").body(request.copy(mode = ResponseMode.BALANCED))
        assertFalse(balanced.contains("reasoning_effort"))
        val other = OpenAiCompatibleProvider(ProviderPreset.PHONE_SERVER.baseUrl, "").body(request)
        assertTrue(other, other.contains("\"max_tokens\":600") && !other.contains("reasoning_effort"))
        ProviderPreset.entries.forEach { assertEquals(it.baseUrl, Endpoint.validate(it.baseUrl)) }
    }
}
