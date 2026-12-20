package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.terminal.domain.TabFinishedEvent
import com.aiverse.feature.terminal.domain.TabInfo
import com.aiverse.feature.terminal.domain.TerminalSessionProvider
import java.util.Base64
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** 基于插件 `terminal` handler 的终端会话实现。 */
internal class PluginTerminalSessionProvider(
    private val support: PluginBackendSupport
) : TerminalSessionProvider {
    private val _tabFinishedEvents = MutableSharedFlow<TabFinishedEvent>(extraBufferCapacity = 16)
    override val tabFinishedEvents: SharedFlow<TabFinishedEvent> = _tabFinishedEvents.asSharedFlow()
    private val closed = AtomicBoolean(false)

    private fun terminalHandler(): String =
        support.definition.handlers.terminal
            ?: throw IllegalStateException("执行后端缺少 terminal handler: ${support.id}")

    private fun call(op: String, extra: kotlinx.serialization.json.JsonObject.() -> kotlinx.serialization.json.JsonObject) =
        runBlocking(Dispatchers.IO) {
            support.callJson(
                handler = terminalHandler(),
                args = buildJsonObject {
                    put("backendId", support.id)
                    put("op", op)
                    extra()
                }
            )
        }

    override suspend fun startBackgroundCommand(
        command: String,
        title: String?,
        notify: Boolean,
        sourceSessionId: String?
    ): String {
        val meta = support.callJson(
            handler = terminalHandler(),
            args = buildJsonObject {
                put("backendId", support.id)
                put("op", "start")
                put("command", command)
                if (title != null) put("title", title)
                put("notify", notify)
                if (sourceSessionId != null) put("sourceSessionId", sourceSessionId)
            }
        )
        return meta["tabId"]?.stringVal()?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("插件 terminal.start 未返回有效的 tabId")
    }

    override fun sendInput(id: String, input: String, appendNewline: Boolean): Boolean = runCatching {
        support.callJson(
            handler = terminalHandler(),
            args = buildJsonObject {
                put("backendId", support.id)
                put("op", "send")
                put("tabId", id)
                put("input", input)
                put("appendNewline", appendNewline)
            }
        )["ok"]?.booleanVal() ?: true
    }.getOrDefault(false)

    override fun writeToTab(id: String, text: String): Boolean = runCatching {
        support.callJson(
            handler = terminalHandler(),
            args = buildJsonObject {
                put("backendId", support.id)
                put("op", "write")
                put("tabId", id)
                put("text", text)
            }
        )["ok"]?.booleanVal() ?: true
    }.getOrDefault(false)

    override fun writeBytesToTab(id: String, vararg bytes: Int): Boolean = runCatching {
        val raw = ByteArray(bytes.size) { bytes[it].toByte() }
        support.callJson(
            handler = terminalHandler(),
            args = buildJsonObject {
                put("backendId", support.id)
                put("op", "writeBytes")
                put("tabId", id)
                put("payloadBase64", Base64.getEncoder().encodeToString(raw))
            }
        )["ok"]?.booleanVal() ?: true
    }.getOrDefault(false)

    override fun getTabOutput(id: String): String? = runCatching {
        val meta = support.callJson(
            handler = terminalHandler(),
            args = buildJsonObject {
                put("backendId", support.id)
                put("op", "read")
                put("tabId", id)
            }
        )
        if (meta["exists"]?.booleanVal() == false) return@runCatching null
        meta["output"]?.stringVal() ?: meta["text"]?.stringVal() ?: meta["content"]?.stringVal()
    }.getOrNull()

    override fun listTabs(): List<TabInfo> = runCatching {
        val meta = support.callJson(
            handler = terminalHandler(),
            args = buildJsonObject {
                put("backendId", support.id)
                put("op", "list")
            }
        )
        val arr = meta["tabs"] as? JsonArray ?: return@runCatching emptyList()
        arr.mapNotNull { el ->
            val item = el as? JsonObject ?: return@mapNotNull null
            if (item["ownerPluginId"]?.stringVal() != null) return@mapNotNull null
            val tabId = item["id"]?.stringVal() ?: return@mapNotNull null
            TabInfo(
                id = tabId,
                title = item["title"]?.stringVal() ?: tabId,
                isBackground = item["isBackground"]?.booleanVal() ?: true,
                running = item["running"]?.booleanVal() ?: false,
                command = item["command"]?.stringVal()
            )
        }
    }.getOrDefault(emptyList())

    override fun closeTab(id: String): Boolean = runCatching {
        support.callJson(
            handler = terminalHandler(),
            args = buildJsonObject {
                put("backendId", support.id)
                put("op", "close")
                put("tabId", id)
            }
        )["ok"]?.booleanVal() ?: true
    }.getOrDefault(false)
}
