package com.aiverse.feature.agent.domain.mcp

import com.aiverse.core.util.FileLogger
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** MCP tools/list 分页：follow nextCursor 并合并所有页，避免后续页工具静默丢失。 */
class McpClientTest {

    @Before
    fun setUp() {
        mockkObject(FileLogger)
        every { FileLogger.i(any(), any()) } returns Unit
        every { FileLogger.w(any(), any(), any()) } returns Unit
    }

    @After
    fun tearDown() {
        unmockkObject(FileLogger)
    }

    @Test
    fun refreshTools_followsNextCursorUntilExhausted() = runBlocking {
        val transport = FakeTransport(
            mapOf(
                null to page(listOf("a", "b"), nextCursor = "p2"),
                "p2" to page(listOf("c"), nextCursor = "p3"),
                "p3" to page(listOf("d"))
            )
        )
        val client = McpClient("test", transport)

        val count = client.refreshTools()

        assertEquals(4, count)
        assertEquals(listOf("a", "b", "c", "d"), client.tools.map { it.name })
        assertEquals(listOf(null, "p2", "p3"), transport.listRequests.map { it.cursor() })
    }

    @Test
    fun refreshTools_stopsOnBlankNextCursor() = runBlocking {
        val transport = FakeTransport(mapOf(null to page(listOf("a"), nextCursor = "")))
        val client = McpClient("test", transport)

        val count = client.refreshTools()

        assertEquals(1, count)
        assertEquals(listOf("a"), client.tools.map { it.name })
        assertEquals(listOf<JsonObject?>(null), transport.listRequests)
    }

    @Test
    fun refreshTools_stopsOnRepeatedCursorWithoutLooping() = runBlocking {
        val transport = FakeTransport(
            mapOf(
                null to page(listOf("a"), nextCursor = "same"),
                "same" to page(listOf("b"), nextCursor = "same")
            )
        )
        val client = McpClient("test", transport)

        val count = client.refreshTools()

        assertEquals(2, count)
        assertEquals(listOf("a", "b"), client.tools.map { it.name })
        assertEquals(listOf(null, "same"), transport.listRequests.map { it.cursor() })
    }

    @Test
    fun connect_initializesThenFetchesAllPages() = runBlocking {
        val transport = FakeTransport(
            mapOf(
                null to page(listOf("a"), nextCursor = "next"),
                "next" to page(listOf("b"))
            )
        )
        val client = McpClient("test", transport)

        val count = client.connect()

        assertEquals(2, count)
        assertEquals(listOf("a", "b"), client.tools.map { it.name })
        assertEquals(listOf("notifications/initialized"), transport.notifications)
    }

    private fun page(toolNames: List<String>, nextCursor: String? = null): JsonObject =
        buildJsonObject {
            putJsonArray("tools") {
                toolNames.forEach { name -> addJsonObject { put("name", name) } }
            }
            nextCursor?.let { put("nextCursor", it) }
        }

    private class FakeTransport(
        private val pages: Map<String?, JsonObject>
    ) : McpTransport {
        val listRequests = mutableListOf<JsonObject?>()
        val notifications = mutableListOf<String>()

        override suspend fun request(method: String, params: JsonObject?): JsonRpcResponse = when (method) {
            "initialize" -> JsonRpcResponse(result = JsonObject(emptyMap()))
            "tools/list" -> {
                listRequests += params
                val cursor = params.cursor()
                val page = pages[cursor] ?: error("unexpected cursor: $cursor")
                JsonRpcResponse(result = page)
            }
            else -> error("unexpected method: $method")
        }

        override suspend fun notify(method: String, params: JsonObject?) {
            notifications += method
        }

        override fun close() = Unit
    }
}

private fun JsonObject?.cursor(): String? =
    (this?.get("cursor") as? JsonPrimitive)?.contentOrNull
