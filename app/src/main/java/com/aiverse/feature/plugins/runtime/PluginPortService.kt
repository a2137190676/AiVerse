package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.domain.container.PortForwardManager
import com.aiverse.feature.plugins.domain.PluginHostException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

/**
 * 插件「端口映射」宿主服务：把插件的 `host.ports.*` 请求落到 [PortForwardManager]。
 *
 * 兼容两套调用形状：
 * - 官方 SDK：`{ port, localPort?, host? }` → `{ id, localPort, remoteHost, remotePort, url, direct }`，
 *   `close` 传 `{ id }`，`list` 返回同结构数组；
 * - 旧版 AiVerse 文档：`{ requestedPort, targetHost?, targetPort? }` → 至少包含 `localPort`，
 *   `close` 传 `{ port }` / `{ requestedPort }`，`list` 仍带 `requestedPort` 字段。
 *
 * 映射仍由现有 [PortForwardManager]（按插件 + 整型 key 管理专用 SSH 隧道）承接；本服务只在
 * 上层维护稳定的字符串映射 id 与两套字段的互转，不改动 SSH 端口转发核心。
 */
@Singleton
class PluginPortService @Inject constructor(
    private val forwardManager: PortForwardManager
) {
    private data class PortEntry(
        val id: String,
        val managerKey: Int,
        val requestedPort: Int,
        val localPort: Int,
        val remoteHost: String,
        val remotePort: Int,
        /** 旧版 `requestedPort` 调用时到原始端口；官方调用为 null。 */
        val legacyPort: Int?
    )

    private val mutex = Mutex()
    private val entriesByPlugin = mutableMapOf<String, LinkedHashMap<String, PortEntry>>()

    suspend fun forward(pluginId: String, params: JsonObject): JsonElement = portCall {
        val legacy = params.containsKey("requestedPort") && !params.containsKey("port")
        val requestedPort = readPort(params["requestedPort"], "requestedPort")
        val port = readPort(params["port"], "port")
            ?: readPort(params["targetPort"], "targetPort")
            ?: requestedPort
            ?: throw PluginHostException("PARAM_INVALID", "port is required")
        val localPort = readPort(params["localPort"], "localPort")
        val host = (params["host"] ?: params["targetHost"])?.let { (it as? JsonPrimitive)?.contentOrNull }
            ?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_TARGET_HOST
        if (host.any { it.isWhitespace() }) {
            throw PluginHostException("PARAM_INVALID", "host is invalid: $host")
        }
        mutex.withLock {
            val entries = entriesByPlugin.getOrPut(pluginId) { LinkedHashMap() }
            val existing = if (legacy) {
                entries.values.firstOrNull { it.legacyPort == requestedPort && it.remoteHost == host && it.remotePort == port }
            } else {
                entries.values.firstOrNull { it.remoteHost == host && it.remotePort == port }
            }
            if (existing != null) return@withLock existing.toJson()
            var managerKey = if (legacy) {
                requestedPort ?: port
            } else {
                localPort ?: port
            }
            while (entries.values.any { it.managerKey == managerKey }) {
                managerKey += 1
                if (managerKey > 1_000_000) {
                    throw PluginHostException("PORT_LIMIT", "no free mapping key")
                }
            }
            val actualLocalPort = try {
                forwardManager.forward(pluginId, managerKey, host, port)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                throw PluginHostException("PORT_FORWARD_FAILED", e.message?.takeIf { it.isNotBlank() } ?: "port forward failed")
            }
            val entry = PortEntry(
                id = UUID.randomUUID().toString(),
                managerKey = managerKey,
                requestedPort = if (legacy) requestedPort ?: managerKey else (localPort ?: port),
                localPort = actualLocalPort,
                remoteHost = host,
                remotePort = port,
                legacyPort = if (legacy) requestedPort else null
            )
            entries[entry.id] = entry
            entry.toJson()
        }
    }

    suspend fun close(pluginId: String, params: JsonObject): JsonElement = portCall {
        val rawId = (params["id"] as? JsonPrimitive)?.contentOrNull?.trim()
        val id = rawId?.takeIf { it.isNotEmpty() }
        val port = readPort(params["port"], "port") ?: readPort(params["requestedPort"], "requestedPort")
        if (id == null && port == null) {
            throw PluginHostException("PARAM_INVALID", "id or port is required")
        }
        val closed = mutex.withLock {
            val entries = entriesByPlugin[pluginId] ?: return@withLock false
            val entry = if (id != null) {
                entries[id]
            } else {
                entries.values.firstOrNull { it.managerKey == port || it.legacyPort == port || it.requestedPort == port }
            } ?: return@withLock false
            val ok = forwardManager.close(pluginId, entry.managerKey)
            if (ok) {
                entries.remove(entry.id)
                if (entries.isEmpty()) entriesByPlugin.remove(pluginId)
            }
            ok
        }
        buildJsonObject { put("closed", closed) }
    }

    suspend fun list(pluginId: String): JsonElement = portCall {
        mutex.withLock {
            buildJsonArray {
                entriesByPlugin[pluginId]?.values?.forEach { add(it.toJson()) }
            }
        }
    }

    /** 旧调用方兼容：建立映射并只取本机端口。 */
    suspend fun addPortMapping(pluginId: String, params: JsonObject): Int {
        val json = forward(pluginId, params) as JsonObject
        return (json["localPort"] as? JsonPrimitive)?.intOrNull
            ?: throw PluginHostException("PORT_FORWARD_FAILED", "missing localPort")
    }

    /** 旧调用方兼容：关闭映射并返回是否关掉。 */
    suspend fun removePortMapping(pluginId: String, params: JsonObject): Boolean =
        ((close(pluginId, params) as JsonObject)["closed"] as? JsonPrimitive)?.contentOrNull?.toBoolean() ?: false

    /** 旧调用方兼容：只列出 requestedPort/localPort 两个整数字段。 */
    suspend fun listPorts(pluginId: String): List<Map<String, Int>> {
        val arr = list(pluginId) as JsonArray
        return arr.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val requested = (obj["requestedPort"] as? JsonPrimitive)?.intOrNull ?: return@mapNotNull null
            val local = (obj["localPort"] as? JsonPrimitive)?.intOrNull ?: return@mapNotNull null
            mapOf("requestedPort" to requested, "localPort" to local)
        }
    }

    /** 插件进程退出时回收该插件全部映射，防端口与 SSH transport 泄漏。 */
    suspend fun release(pluginId: String) {
        mutex.withLock {
            entriesByPlugin.remove(pluginId)
            forwardManager.closeAll(pluginId)
        }
    }

    private suspend fun <T> portCall(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: PluginHostException) {
        throw e
    } catch (e: Exception) {
        throw PluginHostException("PORT_FORWARD_FAILED", e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName)
    }

    private fun readPort(element: JsonElement?, name: String): Int? {
        val primitive = element as? JsonPrimitive ?: return null
        if (primitive.contentOrNull.isNullOrBlank()) return null
        val port = primitive.intOrNull ?: primitive.contentOrNull?.trim()?.toIntOrNull()
            ?: throw PluginHostException("PARAM_INVALID", "invalid $name: ${primitive.content}")
        if (port !in 1..65535) throw PluginHostException("PARAM_INVALID", "$name out of range: $port")
        return port
    }

    private fun PortEntry.toJson(): JsonObject = buildJsonObject {
        put("id", id)
        put("localPort", localPort)
        put("remoteHost", remoteHost)
        put("remotePort", remotePort)
        put("url", "http://127.0.0.1:$localPort")
        put("direct", false)
        // 旧版字段保留，旧插件读取 requestedPort 时仍可工作。
        put("requestedPort", requestedPort)
        put("targetHost", remoteHost)
        put("targetPort", remotePort)
    }

    private companion object {
        const val DEFAULT_TARGET_HOST = "127.0.0.1"
    }
}
