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

// 从 PluginManifestReader 拆出的扩展函数：基础字段、引擎与运行时

    internal fun PluginManifestReader.missing(path: String) = err(PluginErrorCode.FIELD_MISSING, path)

    internal fun PluginManifestReader.invalid(path: String) = err(PluginErrorCode.FIELD_INVALID, path)

    internal fun PluginManifestReader.hasControlChars(text: String, allowNewlines: Boolean = false) =
        text.any { it.isISOControl() && !(allowNewlines && it == '\n') }

    internal fun PluginManifestReader.readManifestVersion(obj: JsonObject): Int? {
        val raw = obj["manifestVersion"] ?: return null.also { missing("manifestVersion") }
        val value = (raw as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull
            ?: return null.also { invalid("manifestVersion") }
        if (value != 1) {
            err(PluginErrorCode.UNSUPPORTED_MANIFEST_VERSION, value.toString())
            return null
        }
        return value
    }

    internal fun PluginManifestReader.readPluginId(obj: JsonObject): String? {
        val raw = obj["id"] ?: return null.also { missing("id") }
        val id = raw.stringOrNull()
        if (id == null || !PLUGIN_ID.matches(id) || id.startsWith(PluginManifestParser.DEVELOPMENT_ID_PREFIX)) {
            return null.also { invalid("id") }
        }
        return id
    }

    internal fun PluginManifestReader.readPublisher(obj: JsonObject, id: String?): String? {
        val raw = obj["publisher"] ?: return null.also { missing("publisher") }
        val publisher = raw.stringOrNull()
        if (publisher == null || !PUBLISHER.matches(publisher)) return null.also { invalid("publisher") }
        // 发布者必须与插件 ID 的第一段一致，避免展示的发布者与 ID 命名空间不符
        if (id != null && id.substringBefore('.') != publisher) return null.also { invalid("publisher") }
        return publisher
    }

    internal fun PluginManifestReader.readVersion(obj: JsonObject): SemVer? {
        val raw = obj["version"] ?: return null.also { missing("version") }
        return raw.stringOrNull()?.let { SemVer.parse(it) } ?: null.also { invalid("version") }
    }

    /** 可选插件图标：内置标识符，或以 `.png` / `.webp` 结尾的包内相对路径。 */
    internal fun PluginManifestReader.readIcon(obj: JsonObject): String? {
        val raw = obj["icon"] ?: return null
        val text = raw.stringOrNull()?.trim()
        if (text.isNullOrEmpty()) return null.also { invalid("icon") }
        if (PluginManifestParser.isIconFilePath(text)) {
            return if (PluginManifestParser.isSafeRelativePath(text)) text else null.also { invalid("icon") }
        }
        // 不支持的图片后缀（如 .svg / .jpg）在这里明确拒绝，不静默当作内置图标名
        return if (BUILTIN_ICON.matches(text)) text else null.also { invalid("icon") }
    }

    internal fun PluginManifestReader.readText(obj: JsonObject, key: String, maxLength: Int): String? {
        val raw = obj[key] ?: return null.also { missing(key) }
        val text = raw.stringOrNull()?.trim()
        if (text.isNullOrEmpty() || text.length > maxLength || hasControlChars(text)) {
            return null.also { invalid(key) }
        }
        return text
    }

    internal fun PluginManifestReader.readRepository(obj: JsonObject): String? {
        val text = readText(obj, "repository", MAX_REPOSITORY) ?: return null
        val uri = try {
            URI(text)
        } catch (e: URISyntaxException) {
            return null.also { invalid("repository") }
        }
        val valid = uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.userInfo == null &&
            uri.rawQuery == null && uri.rawFragment == null && uri.path.trim('/').isNotEmpty()
        return if (valid) text else null.also { invalid("repository") }
    }

    internal fun PluginManifestReader.readLocalized(
        obj: JsonObject,
        key: String,
        maxLength: Int,
        allowNewlines: Boolean = false
    ): LocalizedText? {
        val raw = obj[key] ?: return null.also { missing(key) }
        return parseLocalized(raw, key, maxLength, allowNewlines)
    }

    internal fun PluginManifestReader.parseLocalized(
        raw: JsonElement,
        path: String,
        maxLength: Int,
        allowNewlines: Boolean = false
    ): LocalizedText? {
        fun validText(text: String?): String? = text?.trim()?.takeIf {
            it.isNotEmpty() && it.length <= maxLength && !hasControlChars(it, allowNewlines)
        }

        raw.stringOrNull()?.let { single ->
            val text = validText(single) ?: return null.also { invalid(path) }
            return LocalizedText.single(text)
        }
        val map = raw as? JsonObject ?: return null.also { invalid(path) }
        if (map.isEmpty() || map.size > MAX_LOCALES) return null.also { invalid(path) }
        val values = LinkedHashMap<String, String>()
        for ((tag, element) in map) {
            val normalized = LocalizedText.normalize(tag)
            val tagOk = normalized == LocalizedText.DEFAULT_KEY || LANGUAGE_TAG.matches(normalized)
            val text = validText(element.stringOrNull())
            if (!tagOk || text == null || values.put(normalized, text) != null) {
                return null.also { invalid("$path.$tag") }
            }
        }
        return LocalizedText(values)
    }

    /** 返回 pluginApi 范围原文。 */
    internal fun PluginManifestReader.readEngines(obj: JsonObject): String? {
        val raw = obj["engines"] ?: return null.also { missing("engines") }
        val engines = raw as? JsonObject ?: return null.also { invalid("engines") }
        engines.keys.filter { it !in ENGINE_KEYS }.forEach { err(PluginErrorCode.UNSUPPORTED_FIELD, "engines.$it") }

        val apiText = engines["pluginApi"]?.stringOrNull()?.trim()
        if (apiText == null) {
            if (engines["pluginApi"] == null) missing("engines.pluginApi") else invalid("engines.pluginApi")
            return null
        }
        val apiRange = SemVerRange.parse(apiText) ?: return null.also { invalid("engines.pluginApi") }
        if (!apiRange.matches(hostApi)) {
            err(PluginErrorCode.API_INCOMPATIBLE, apiText)
            return null
        }
        return apiText
    }

    /** 缺省视为纯声明式包；存在时必须指定运行时类型、包内入口与可选命令/依赖。 */
    internal fun PluginManifestReader.readRuntime(obj: JsonObject): PluginRuntimeRef? {
        val raw = obj["runtime"] ?: return null
        val runtime = raw as? JsonObject ?: return null.also { invalid("runtime") }
        runtime.keys.filter { it !in RUNTIME_KEYS }.forEach {
            err(PluginErrorCode.UNSUPPORTED_FIELD, "runtime.$it")
        }
        val type = runtime["type"]?.stringOrNull()?.trim()
        if (type == null) {
            if (runtime["type"] == null) missing("runtime.type") else invalid("runtime.type")
            return null
        }
        if (type !in PluginRuntimeTypes.ALL) {
            err(PluginErrorCode.UNSUPPORTED_CONTRIBUTION, "runtime.type")
            return null
        }
        val entry = runtime["entry"]?.stringOrNull()?.trim()
        if (entry == null) {
            if (runtime["entry"] == null) missing("runtime.entry") else invalid("runtime.entry")
            return null
        }
        if (!PluginManifestParser.isSafeRelativePath(entry) || !entryMatchesType(entry, type)) {
            invalid("runtime.entry")
            return null
        }
        val command = readCommand(runtime["command"])
        val dependencies = readDependencies(runtime["dependencies"])
        if (command == null && runtime["command"] != null) return null
        if (dependencies == null && runtime["dependencies"] != null) return null
        val resident = when (val raw = runtime["resident"]) {
            null -> false
            else -> (raw as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull
                ?: return null.also { invalid("runtime.resident") }
        }
        return PluginRuntimeRef(type, entry, command, dependencies, resident)
    }

    internal fun PluginManifestReader.entryMatchesType(entry: String, type: String): Boolean = when (type) {
        PluginRuntimeTypes.JAVASCRIPT ->
            entry.endsWith(".js", true) || entry.endsWith(".mjs", true) || entry.endsWith(".cjs", true)
        PluginRuntimeTypes.PYTHON -> entry.endsWith(".py", true)
        else -> false
    }

    /** 命令数组直接交给 execve，不经 shell；限制长度并禁止绝对路径与控制字符。 */
    internal fun PluginManifestReader.readCommand(raw: JsonElement?): List<String>? {
        if (raw == null) return null
        val array = raw as? JsonArray ?: return null.also { invalid("runtime.command") }
        if (array.isEmpty() || array.size > MAX_COMMAND_PARTS) {
            return null.also { invalid("runtime.command") }
        }
        val parts = array.map { item ->
            (item as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull?.trim()
        }
        if (parts.any { part ->
                part == null || part.isEmpty() || part.length > MAX_COMMAND_PART_CHARS ||
                    part.any { it.isISOControl() } || part.startsWith('/') || part.contains("..")
            }
        ) {
            invalid("runtime.command")
            return null
        }
        return parts.filterNotNull()
    }

    internal fun PluginManifestReader.readDependencies(raw: JsonElement?): PluginDependencyRef? {
        if (raw == null) return null
        val obj = raw as? JsonObject ?: return null.also { invalid("runtime.dependencies") }
        obj.keys.filter { it !in RUNTIME_DEPENDENCY_KEYS }.forEach {
            err(PluginErrorCode.UNSUPPORTED_FIELD, "runtime.dependencies.$it")
        }
        val tool = obj["tool"]?.stringOrNull()?.trim()
        val file = obj["file"]?.stringOrNull()?.trim()
        if (tool != "npm" && tool != "pip") {
            err(PluginErrorCode.UNSUPPORTED_CONTRIBUTION, "runtime.dependencies.tool")
            return null
        }
        if (file == null || !PluginManifestParser.isSafeRelativePath(file) || !file.endsWith(
                if (tool == "npm") ".json" else ".txt",
                ignoreCase = true
            )
        ) {
            invalid("runtime.dependencies.file")
            return null
        }
        return PluginDependencyRef(tool, file)
    }

    /** 绝对 http(s) 且不含账号信息；端口与路径交给插件自行安排。 */
    internal fun PluginManifestReader.isHttpUrl(text: String): Boolean {
        val uri = try {
            URI(text)
        } catch (e: URISyntaxException) {
            return false
        }
        return (uri.scheme == "http" || uri.scheme == "https") &&
            !uri.host.isNullOrBlank() && uri.userInfo == null
    }
