package com.aiverse.feature.plugins.domain

import com.aiverse.core.theme.PluginStyleColorTokens
import com.aiverse.feature.plugins.domain.newmodel.PluginPage
import com.aiverse.feature.plugins.domain.newmodel.PluginSheetHeight
import java.net.URI
import java.net.URISyntaxException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

// 从 PluginManifestReader 拆出的扩展函数：工具、后端、工作流、会话与 Hook

    /** 缺省视为空列表；每项必须有合法局部 ID、标题、JSON Schema 文件与 handler 名。 */
    internal fun PluginManifestReader.readTools(raw: JsonElement?, path: String): List<PluginToolRef>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.size > MAX_IDS_PER_TYPE) return null.also { invalid(path) }
        val result = mutableListOf<PluginToolRef>()
        array.forEachIndexed { index, element ->
            val itemPath = "$path[$index]"
            val item = element as? JsonObject
            if (item == null) {
                invalid(itemPath)
                return@forEachIndexed
            }
            item.keys.filter { it !in TOOL_KEYS }.forEach {
                err(PluginErrorCode.UNSUPPORTED_FIELD, "$itemPath.$it")
            }
            val id = item["id"]?.stringOrNull()?.takeIf { LOCAL_ID.matches(it) }
            val titleRaw = item["title"]
            val title = if (titleRaw != null) parseLocalized(titleRaw, "$itemPath.title", MAX_NAME) else null
            val descRaw = item["description"]
            val description = if (descRaw != null) {
                parseLocalized(descRaw, "$itemPath.description", MAX_DESCRIPTION)
            } else {
                LocalizedText.single("")
            }
            val inputSchema = item["inputSchema"]?.stringOrNull()
            val handler = item["handler"]?.stringOrNull()?.trim()
            var valid = true
            if (id == null) { invalid("$itemPath.id"); valid = false }
            if (title == null) { invalid("$itemPath.title"); valid = false }
            if (inputSchema == null || !PluginManifestParser.isSafeRelativePath(inputSchema) || !inputSchema.endsWith(".json", ignoreCase = true)) {
                invalid("$itemPath.inputSchema")
                valid = false
            }
            if (handler == null || !HANDLER_NAME.matches(handler)) {
                invalid("$itemPath.handler")
                valid = false
            }
            if (description == null) {
                invalid("$itemPath.description")
                valid = false
            }
            if (valid && id != null && title != null && inputSchema != null && handler != null && description != null) {
                if (result.any { it.id == id }) {
                    err(PluginErrorCode.DUPLICATE_ID, "$path.$id")
                } else {
                    result += PluginToolRef(
                        id = id,
                        title = title,
                        description = description,
                        inputSchema = inputSchema,
                        handler = handler
                    )
                }
            }
        }
        return result
    }

    internal fun PluginManifestReader.readExecutionBackends(raw: JsonElement?, path: String): List<PluginExecutionBackendRef>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.size > MAX_EXECUTION_BACKENDS) return null.also { invalid(path) }
        val result = mutableListOf<PluginExecutionBackendRef>()
        var ok = true
        array.forEachIndexed { index, element ->
            val itemPath = "$path[$index]"
            val item = element as? JsonObject
            if (item == null) { invalid(itemPath); ok = false; return@forEachIndexed }
            val id = item["id"]?.stringOrNull()?.takeIf { LOCAL_ID.matches(it) }
            val titleRaw = item["title"] ?: item["name"]
            val title = titleRaw?.let { parseLocalized(it, "$itemPath.title", MAX_NAME) }
            val description = item["description"]?.let {
                parseLocalized(it, "$itemPath.description", MAX_DESCRIPTION) ?: run { ok = false; null }
            } ?: LocalizedText.single("")
            if (id == null) { invalid("$itemPath.id"); ok = false }
            if (title == null) { missing("$itemPath.title"); ok = false }
            val caps = readExecutionBackendCapabilities(item["capabilities"], "$itemPath.capabilities")
            if (caps == null) ok = false
            val handlers = readExecutionBackendHandlers(item["handlers"], "$itemPath.handlers")
            if (handlers == null) ok = false
            if (caps != null && handlers != null) {
                if (caps.filesystem && handlers.fs == null) { missing("$itemPath.handlers.fs"); ok = false }
                if (caps.command && handlers.exec == null) { missing("$itemPath.handlers.exec"); ok = false }
                if (caps.terminal && handlers.terminal == null) { missing("$itemPath.handlers.terminal"); ok = false }
            }
            if (ok && id != null && title != null && caps != null && handlers != null) {
                if (result.any { it.id == id }) {
                    err(PluginErrorCode.DUPLICATE_ID, "$path.$id"); ok = false
                } else result += PluginExecutionBackendRef(id, title, description, caps, handlers)
            }
        }
        return if (ok) result else null
    }

    internal fun PluginManifestReader.readExecutionBackendCapabilities(raw: JsonElement?, path: String): PluginExecutionBackendCapabilitiesRef? {
        if (raw == null) return PluginExecutionBackendCapabilitiesRef()
        val obj = raw as? JsonObject ?: return null.also { invalid(path) }
        var ok = true
        fun readBool(key: String, default: Boolean): Boolean {
            val elem = obj[key] ?: return default
            val value = (elem as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull
            if (value == null) { invalid("$path.$key"); ok = false; return false }
            return value
        }
        val filesystem = readBool("filesystem", true)
        val command = readBool("command", true)
        val terminal = readBool("terminal", false)
        val fileWatch = readBool("fileWatch", false)
        val portForward = readBool("portForward", false)
        val isRemoteEnvironment = readBool("isRemoteEnvironment", true)
        val discovery = when (val elem = obj["workspaceDiscovery"]) {
            null -> PluginBackendDiscoveryModes.SCAN
            else -> elem.stringOrNull()?.takeIf { it in PluginBackendDiscoveryModes.ALL }
                ?: run { invalid("$path.workspaceDiscovery"); ok = false; PluginBackendDiscoveryModes.SCAN }
        }
        val configLocation = when (val elem = obj["projectConfigLocation"]) {
            null -> PluginBackendConfigLocations.APP_PRIVATE_DIR
            else -> elem.stringOrNull()?.takeIf { it in PluginBackendConfigLocations.ALL }
                ?: run { invalid("$path.projectConfigLocation"); ok = false; PluginBackendConfigLocations.APP_PRIVATE_DIR }
        }
        if (isRemoteEnvironment && configLocation == PluginBackendConfigLocations.WORKSPACE_DIR) {
            invalid("$path.projectConfigLocation"); ok = false
        }
        return if (ok) PluginExecutionBackendCapabilitiesRef(
            filesystem, command, terminal, fileWatch, portForward, isRemoteEnvironment, discovery, configLocation
        ) else null
    }

    internal fun PluginManifestReader.readExecutionBackendHandlers(raw: JsonElement?, path: String): PluginExecutionBackendHandlersRef? {
        if (raw == null) { missing(path); return null }
        val obj = raw as? JsonObject ?: return null.also { invalid(path) }
        var ok = true
        fun readHandler(key: String): String? {
            val elem = obj[key] ?: return null
            val value = elem.stringOrNull()?.trim()?.takeIf { HANDLER_NAME.matches(it) }
            if (value == null) { invalid("$path.$key"); ok = false }
            return value
        }
        val fs = readHandler("fs")
        val exec = readHandler("exec")
        val execStream = readHandler("execStream")
        val execHealth = readHandler("execHealth")
        val terminal = readHandler("terminal")
        val workspaceList = readHandler("workspaceList")
        val workspaceCreate = readHandler("workspaceCreate")
        val workspaceDelete = readHandler("workspaceDelete")
        val workspaceSelect = readHandler("workspaceSelect")
        return if (ok) PluginExecutionBackendHandlersRef(
            fs, exec, execStream, execHealth, terminal, workspaceList, workspaceCreate, workspaceDelete, workspaceSelect
        ) else null
    }

    internal fun PluginManifestReader.readWorkflows(raw: JsonElement?, path: String): List<PluginWorkflowRef>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.size > MAX_WORKFLOWS) return null.also { invalid(path) }
        val result = mutableListOf<PluginWorkflowRef>()
        var ok = true
        array.forEachIndexed { index, element ->
            val itemPath = "$path[$index]"
            val item = element as? JsonObject
            if (item == null) { invalid(itemPath); ok = false; return@forEachIndexed }
            val id = item["id"]?.stringOrNull()?.takeIf { LOCAL_ID.matches(it) }
            if (item["id"] == null) missing("$itemPath.id") else if (id == null) invalid("$itemPath.id")
            if (id == null) ok = false
            val titleRaw = item["title"]
            val title = if (titleRaw == null) { missing("$itemPath.title"); ok = false; null }
                else parseLocalized(titleRaw, "$itemPath.title", MAX_NAME) ?: run { ok = false; null }
            val description = item["description"]?.let {
                parseLocalized(it, "$itemPath.description", MAX_DESCRIPTION) ?: run { ok = false; null }
            } ?: LocalizedText.single("")
            val caps = readWorkflowCapabilities(item["capabilities"], "$itemPath.capabilities")
            if (caps == null) ok = false
            val handlers = readWorkflowHandlers(item["handlers"], "$itemPath.handlers")
            if (handlers == null) ok = false
            if (ok && id != null && title != null && caps != null && handlers != null) {
                if (result.any { it.id == id }) {
                    err(PluginErrorCode.DUPLICATE_ID, "$path.$id"); ok = false
                } else result += PluginWorkflowRef(id, title, description, caps, handlers)
            }
        }
        return if (ok) result else null
    }

    internal fun PluginManifestReader.readWorkflowCapabilities(raw: JsonElement?, path: String): PluginWorkflowCapabilitiesRef? {
        if (raw == null) return PluginWorkflowCapabilitiesRef()
        val obj = raw as? JsonObject ?: return null.also { invalid(path) }
        var ok = true
        fun readBool(key: String, default: Boolean): Boolean {
            val elem = obj[key] ?: return default
            val value = (elem as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull
            if (value == null) { invalid("$path.$key"); ok = false; return default }
            return value
        }
        val streaming = readBool("streaming", true)
        val tools = readBool("tools", true)
        val compaction = readBool("compaction", false)
        val titleGeneration = readBool("titleGeneration", false)
        val attachments = readBool("attachments", false)
        return if (ok) PluginWorkflowCapabilitiesRef(streaming, tools, compaction, titleGeneration, attachments) else null
    }

    internal fun PluginManifestReader.readWorkflowHandlers(raw: JsonElement?, path: String): PluginWorkflowHandlersRef? {
        if (raw == null) { missing(path); return null }
        val obj = raw as? JsonObject ?: return null.also { invalid(path) }
        var ok = true
        fun readRequired(key: String): String? {
            val elem = obj[key]
            if (elem == null) { missing("$path.$key"); ok = false; return null }
            val value = elem.stringOrNull()?.trim()?.takeIf { HANDLER_NAME.matches(it) }
            if (value == null) { invalid("$path.$key"); ok = false }
            return value
        }
        fun readOptional(key: String): String? {
            val elem = obj[key] ?: return null
            val value = elem.stringOrNull()?.trim()?.takeIf { HANDLER_NAME.matches(it) }
            if (value == null) { invalid("$path.$key"); ok = false }
            return value
        }
        val startTurn = readRequired("startTurn")
        val cancelTurn = readRequired("cancelTurn")
        val compact = readOptional("compact")
        val generateTitle = readOptional("generateTitle")
        return if (ok && startTurn != null && cancelTurn != null) PluginWorkflowHandlersRef(startTurn, cancelTurn, compact, generateTitle) else null
    }

    /** 缺省视为空列表；每项声明一个新版外部会话源（`contributes.sessions`）。 */
    internal fun PluginManifestReader.readExternalSessions(raw: JsonElement?, path: String): List<PluginExternalSessionRef>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.size > MAX_WORKFLOWS) return null.also { invalid(path) }
        val result = mutableListOf<PluginExternalSessionRef>()
        var ok = true
        array.forEachIndexed { index, element ->
            val itemPath = "$path[$index]"
            val item = element as? JsonObject
            if (item == null) {
                invalid(itemPath)
                ok = false
                return@forEachIndexed
            }
            item.keys.filter { it !in EXTERNAL_SESSION_KEYS }.forEach {
                err(PluginErrorCode.UNSUPPORTED_FIELD, "$itemPath.$it")
                ok = false
            }
            val id = item["id"]?.stringOrNull()?.takeIf { LOCAL_ID.matches(it) }
            val title = item["title"]?.let { parseLocalized(it, "$itemPath.title", MAX_NAME) }
            val description = item["description"]?.let {
                parseLocalized(it, "$itemPath.description", MAX_DESCRIPTION)
            } ?: LocalizedText.single("")
            val handlersObj = item["handlers"] as? JsonObject
            if (handlersObj == null) {
                invalid("$itemPath.handlers")
                ok = false
            } else {
                handlersObj.keys.filter { it !in EXTERNAL_SESSION_HANDLER_KEYS }.forEach {
                    err(PluginErrorCode.UNSUPPORTED_FIELD, "$itemPath.handlers.$it")
                    ok = false
                }
            }
            fun handle(key: String, required: Boolean = false): String? {
                val rawHandler = handlersObj?.get(key) ?: run {
                    if (required) invalid("$itemPath.handlers.$key")
                    return null
                }
                val value = rawHandler.stringOrNull()
                if (value == null || !HANDLER_NAME.matches(value)) {
                    invalid("$itemPath.handlers.$key")
                    return null
                }
                return value
            }
            val readMessages = handle("readMessages", required = true)
            val refresh = handle("refresh")
            val createSession = handle("createSession")
            val deleteSession = handle("deleteSession")
            val renameSession = handle("renameSession")
            val pinSession = handle("pinSession")
            val watchMessages = handle("watchMessages")
            val readAttachment = handle("readAttachment")
            if (id == null) { invalid("$itemPath.id"); ok = false }
            if (title == null) { invalid("$itemPath.title"); ok = false }
            if (id != null && title != null && readMessages != null) {
                if (result.any { it.id == id }) {
                    err(PluginErrorCode.DUPLICATE_ID, "$path.$id")
                    ok = false
                } else {
                    result += PluginExternalSessionRef(
                        id = id,
                        title = title,
                        description = description,
                        handlers = PluginExternalSessionHandlersRef(
                            refresh = refresh,
                            readMessages = readMessages,
                            createSession = createSession,
                            deleteSession = deleteSession,
                            renameSession = renameSession,
                            pinSession = pinSession,
                            watchMessages = watchMessages,
                            readAttachment = readAttachment
                        )
                    )
                }
            }
        }
        return if (ok) result else null
    }

    /** 缺省视为空列表；每项声明一个外部会话源与五个可选 handler。 */
    internal fun PluginManifestReader.readSessionSources(raw: JsonElement?, path: String): List<PluginSessionSourceRef>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.size > MAX_IDS_PER_TYPE) return null.also { invalid(path) }
        val result = mutableListOf<PluginSessionSourceRef>()
        var ok = true
        array.forEachIndexed { index, element ->
            val itemPath = "$path[$index]"
            val item = element as? JsonObject
            if (item == null) {
                invalid(itemPath)
                ok = false
                return@forEachIndexed
            }
            item.keys.filter { it !in SESSION_SOURCE_KEYS }.forEach {
                err(PluginErrorCode.UNSUPPORTED_FIELD, "$itemPath.$it")
                ok = false
            }
            val id = item["id"]?.stringOrNull()?.takeIf { LOCAL_ID.matches(it) }
            val title = item["title"]?.let { parseLocalized(it, "$itemPath.title", MAX_NAME) }
            val handlersObj = item["handlers"] as? JsonObject
            if (handlersObj == null) {
                invalid("$itemPath.handlers")
                ok = false
            } else {
                handlersObj.keys.filter { it !in SESSION_SOURCE_HANDLER_KEYS }.forEach {
                    err(PluginErrorCode.UNSUPPORTED_FIELD, "$itemPath.handlers.$it")
                    ok = false
                }
            }
            val listSessions = handlersObj?.get("listSessions")?.stringOrNull()
                ?.takeIf { HANDLER_NAME.matches(it) }
            val readSession = handlersObj?.get("readSession")?.stringOrNull()
                ?.takeIf { HANDLER_NAME.matches(it) }
            val sendMessage = handlersObj?.get("sendMessage")?.stringOrNull()
                ?.takeIf { HANDLER_NAME.matches(it) }
            val interruptSession = handlersObj?.get("interruptSession")?.stringOrNull()
                ?.takeIf { HANDLER_NAME.matches(it) }
            val createSession = handlersObj?.get("createSession")?.stringOrNull()
                ?.takeIf { HANDLER_NAME.matches(it) }
            val refresh = handlersObj?.get("refresh")?.stringOrNull()
                ?.takeIf { HANDLER_NAME.matches(it) }
            if (id == null) { invalid("$itemPath.id"); ok = false }
            if (title == null) { invalid("$itemPath.title"); ok = false }
            if (listSessions == null) { invalid("$itemPath.handlers.listSessions"); ok = false }
            if (readSession == null) { invalid("$itemPath.handlers.readSession"); ok = false }
            if (id != null && title != null && listSessions != null && readSession != null) {
                if (result.any { it.id == id }) {
                    err(PluginErrorCode.DUPLICATE_ID, "$path.$id")
                    ok = false
                } else {
                    result += PluginSessionSourceRef(
                        id = id,
                        title = title,
                        handlers = PluginSessionSourceHandlersRef(
                            listSessions = listSessions,
                            readSession = readSession,
                            sendMessage = sendMessage,
                            interruptSession = interruptSession,
                            createSession = createSession,
                            refresh = refresh
                        )
                    )
                }
            }
        }
        return if (ok) result else null
    }

    /** 缺省视为空列表；每项只允许 id/event/handler，event 必须在宿主支持的事件表内。 */
    internal fun PluginManifestReader.readHooks(raw: JsonElement?, path: String): List<PluginHookRef>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.size > MAX_IDS_PER_TYPE) return null.also { invalid(path) }
        val result = mutableListOf<PluginHookRef>()
        var ok = true
        array.forEachIndexed { index, element ->
            val itemPath = "$path[$index]"
            val item = element as? JsonObject
            if (item == null) {
                invalid(itemPath)
                ok = false
                return@forEachIndexed
            }
            item.keys.filter { it !in HOOK_KEYS }.forEach {
                err(PluginErrorCode.UNSUPPORTED_FIELD, "$itemPath.$it")
                ok = false
            }
            val id = item["id"]?.stringOrNull()?.takeIf { LOCAL_ID.matches(it) }
            val event = item["event"]?.stringOrNull()?.takeIf { it in PluginHookEvents.ALL }
            val handler = item["handler"]?.stringOrNull()?.trim()?.takeIf { HANDLER_NAME.matches(it) }
            val mode = when (val raw = item["mode"]) {
                null -> PluginHookModes.OBSERVE
                else -> raw.stringOrNull()?.takeIf { it in PluginHookModes.ALL } ?: run {
                    invalid("$itemPath.mode")
                    ok = false
                    null
                }
            }
            if (id == null) { invalid("$itemPath.id"); ok = false }
            if (event == null) { invalid("$itemPath.event"); ok = false }
            if (handler == null) { invalid("$itemPath.handler"); ok = false }
            if (event != null && mode != null) {
                val expectedMode = when (event) {
                    in PluginHookEvents.TRANSFORM -> PluginHookModes.TRANSFORM
                    in PluginHookEvents.REVIEW -> PluginHookModes.REVIEW
                    else -> PluginHookModes.OBSERVE
                }
                if (mode != expectedMode) {
                    invalid("$itemPath.mode")
                    ok = false
                }
            }
            if (id != null && event != null && handler != null && mode != null) {
                if (result.any { it.id == id }) {
                    err(PluginErrorCode.DUPLICATE_ID, "$path.$id")
                    ok = false
                } else {
                    result += PluginHookRef(id, event, handler, mode)
                }
            }
        }
        return if (ok) result else null
    }
