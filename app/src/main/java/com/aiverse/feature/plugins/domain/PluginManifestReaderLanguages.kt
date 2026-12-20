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

// 从 PluginManifestReader 拆出的扩展函数：语言、补全、LSP 与 UI 配置

    /**
     * `contributes.languages`：每项声明一份包内 TextMate 语法。
     *
     * 只接受扩展名匹配（`extensions`），文件名匹配与词表补全留到需要时再加；
     * scope 与扩展名在单份清单内必须唯一，否则编辑器按扩展名匹配时会出现歧义。
     */
    internal fun PluginManifestReader.readLanguages(raw: JsonElement?, path: String): List<PluginLanguageRef>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.size > MAX_LANGUAGES) return null.also { invalid(path) }
        val result = mutableListOf<PluginLanguageRef>()
        var ok = true
        array.forEachIndexed { index, element ->
            val itemPath = "$path[$index]"
            val item = element as? JsonObject
            if (item == null) {
                invalid(itemPath)
                ok = false
                return@forEachIndexed
            }
            item.keys.filter { it !in LANGUAGE_KEYS }.forEach {
                err(PluginErrorCode.UNSUPPORTED_FIELD, "$itemPath.$it")
                ok = false
            }
            val id = item["id"]?.stringOrNull()?.takeIf { LOCAL_ID.matches(it) }
            val name = item["name"]?.let { parseLocalized(it, "$itemPath.name", MAX_NAME) }
            val scopeName = item["scopeName"]?.stringOrNull()?.trim()?.takeIf { SCOPE_NAME.matches(it) }
            val grammar = item["grammar"]?.stringOrNull()?.trim()?.takeIf {
                PluginManifestParser.isSafeRelativePath(it) && it.endsWith(".json", ignoreCase = true)
            }
            val extensions = readExtensions(item["extensions"], "$itemPath.extensions", allowEmpty = true)
            val filenames = readFilenames(item["filenames"], "$itemPath.filenames")
            if (id == null) { invalid("$itemPath.id"); ok = false }
            if (name == null) { invalid("$itemPath.name"); ok = false }
            if (scopeName == null) { invalid("$itemPath.scopeName"); ok = false }
            if (grammar == null) { invalid("$itemPath.grammar"); ok = false }
            if (extensions == null) ok = false
            if (filenames == null) ok = false
            if (extensions != null && filenames != null && extensions.isEmpty() && filenames.isEmpty()) {
                invalid(itemPath)
                ok = false
            }
            if (id != null && name != null && scopeName != null && grammar != null &&
                extensions != null && filenames != null
            ) {
                if (result.any { it.id == id || it.scopeName == scopeName }) {
                    err(PluginErrorCode.DUPLICATE_ID, "$path.$id")
                    ok = false
                } else {
                    result += PluginLanguageRef(id, name, scopeName, grammar, extensions, filenames)
                }
            }
        }
        return if (ok) result else null
    }

    /**
     * 扩展名列表。[allowEmpty] 为 true 时空数组合法：语法、词表、语言服务允许只用文件名匹配，
     * 「至少一个匹配条件」由调用方另行校验。
     */
    internal fun PluginManifestReader.readExtensions(raw: JsonElement?, path: String, allowEmpty: Boolean = false): List<String>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if ((array.isEmpty() && !allowEmpty) || array.size > MAX_EXTENSIONS) {
            return null.also { invalid(path) }
        }
        val result = LinkedHashSet<String>()
        for (element in array) {
            val ext = element.stringOrNull()?.trim()?.removePrefix(".")?.lowercase()
            if (ext == null || !FILE_EXTENSION.matches(ext) || !result.add(ext)) {
                return null.also { invalid(path) }
            }
        }
        return result.toList()
    }

    /** 精确文件名列表（如 `Dockerfile`）：大小写敏感，不做小写化，每项不含路径分隔符。 */
    internal fun PluginManifestReader.readFilenames(raw: JsonElement?, path: String): List<String>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.size > MAX_EXTENSIONS) return null.also { invalid(path) }
        val result = LinkedHashSet<String>()
        for (element in array) {
            val name = element.stringOrNull()?.trim()
            if (name == null || !FILE_NAME.matches(name) || !result.add(name)) {
                return null.also { invalid(path) }
            }
        }
        return result.toList()
    }

    /**
     * `contributes.completions`：每项指定一份包内 JSON 词表，按扩展名 / 文件名匹配当前文件。
     * 词表不绑定 grammar，插件也可以给内置语言补充候选。
     */
    internal fun PluginManifestReader.readCompletions(raw: JsonElement?, path: String): List<PluginCompletionRef>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.size > MAX_COMPLETIONS) return null.also { invalid(path) }
        val result = mutableListOf<PluginCompletionRef>()
        var ok = true
        array.forEachIndexed { index, element ->
            val itemPath = "$path[$index]"
            val item = element as? JsonObject
            if (item == null) {
                invalid(itemPath)
                ok = false
                return@forEachIndexed
            }
            item.keys.filter { it !in COMPLETION_KEYS }.forEach {
                err(PluginErrorCode.UNSUPPORTED_FIELD, "$itemPath.$it")
                ok = false
            }
            val id = item["id"]?.stringOrNull()?.takeIf { LOCAL_ID.matches(it) }
            val file = item["file"]?.stringOrNull()?.trim()?.takeIf {
                PluginManifestParser.isSafeRelativePath(it) && it.endsWith(".json", ignoreCase = true)
            }
            val extensions = readExtensions(item["extensions"], "$itemPath.extensions", allowEmpty = true)
            val filenames = readFilenames(item["filenames"], "$itemPath.filenames")
            if (id == null) { invalid("$itemPath.id"); ok = false }
            if (file == null) { invalid("$itemPath.file"); ok = false }
            if (extensions == null) ok = false
            if (filenames == null) ok = false
            if (extensions != null && filenames != null && extensions.isEmpty() && filenames.isEmpty()) {
                invalid(itemPath)
                ok = false
            }
            if (id != null && file != null && extensions != null && filenames != null) {
                if (result.any { it.id == id }) {
                    err(PluginErrorCode.DUPLICATE_ID, "$path.$id")
                    ok = false
                } else {
                    result += PluginCompletionRef(id, file, extensions, filenames)
                }
            }
        }
        return if (ok) result else null
    }

    /**
     * `contributes.languageServers`：纯声明式本地 LSP server，不需要 runtime。
     * 命令只接受容器 PATH 中的简单可执行名与不含路径的 argv，避免借清单启动包内文件。
     */
    internal fun PluginManifestReader.readLanguageServers(raw: JsonElement?, path: String): List<PluginLanguageServerRef>? {
        if (raw == null) return emptyList()
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.size > MAX_LANGUAGE_SERVERS) return null.also { invalid(path) }
        val result = mutableListOf<PluginLanguageServerRef>()
        var ok = true
        array.forEachIndexed { index, element ->
            val itemPath = "$path[$index]"
            val item = element as? JsonObject
            if (item == null) {
                invalid(itemPath)
                ok = false
                return@forEachIndexed
            }
            item.keys.filter { it !in LANGUAGE_SERVER_KEYS }.forEach {
                err(PluginErrorCode.UNSUPPORTED_FIELD, "$itemPath.$it")
                ok = false
            }
            var valid = true
            val id = item["id"]?.stringOrNull()?.takeIf { LOCAL_ID.matches(it) }
            val nameRaw = item["name"]
            val name = if (nameRaw != null) parseLocalized(nameRaw, "$itemPath.name", MAX_NAME) else null
            val languageId = item["languageId"]?.stringOrNull()
                ?.takeIf { LANGUAGE_SERVER_LANGUAGE_ID.matches(it) }
            val extensions = readExtensions(item["extensions"], "$itemPath.extensions", allowEmpty = true)
            val filenames = readFilenames(item["filenames"], "$itemPath.filenames")
            val command = readLanguageServerCommand(item["command"], "$itemPath.command")
            val initializationOptions = item["initializationOptions"]?.let {
                readLanguageServerJsonObject(it, "$itemPath.initializationOptions")
                    ?: run { valid = false; null }
            }
            val settingsRaw = item["settings"]
            val settings = if (settingsRaw != null) {
                readLanguageServerJsonObject(settingsRaw, "$itemPath.settings") ?: run { valid = false; null }
            } else {
                JsonObject(emptyMap())
            }
            val installRaw = item["install"]
            val install = if (installRaw != null) {
                readLanguageServerInstallCommand(installRaw, "$itemPath.install") ?: run { valid = false; null }
            } else {
                null
            }
            if (id == null) { invalid("$itemPath.id"); valid = false }
            if (name == null) { invalid("$itemPath.name"); valid = false }
            if (languageId == null) { invalid("$itemPath.languageId"); valid = false }
            if (extensions == null) valid = false
            if (filenames == null) valid = false
            if (extensions != null && filenames != null && extensions.isEmpty() && filenames.isEmpty()) {
                invalid(itemPath)
                valid = false
            }
            if (command == null) valid = false
            if (valid && id != null && name != null && languageId != null &&
                extensions != null && filenames != null && command != null && settings != null
            ) {
                if (result.any { it.id == id }) {
                    err(PluginErrorCode.DUPLICATE_ID, "$path.$id")
                    ok = false
                } else {
                    result += PluginLanguageServerRef(
                        id = id,
                        name = name,
                        languageId = languageId,
                        extensions = extensions,
                        filenames = filenames,
                        command = command,
                        initializationOptions = initializationOptions,
                        settings = settings,
                        install = install
                    )
                }
            } else {
                ok = false
            }
        }
        return if (ok) result else null
    }

    /**
     * 首个命令项必须是 PATH 中的简单命令名；其余 argv 不含控制符、路径分隔符或 `..`，
     * 因此插件不能借命令参数引用包内或宿主文件。
     */
    internal fun PluginManifestReader.readLanguageServerCommand(raw: JsonElement?, path: String): List<String>? {
        if (raw == null) {
            err(PluginErrorCode.FIELD_MISSING, path)
            return null
        }
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.isEmpty() || array.size > MAX_LANGUAGE_SERVER_COMMAND_PARTS) {
            return null.also { invalid(path) }
        }
        val parts = mutableListOf<String>()
        array.forEachIndexed { index, element ->
            val part = element.stringOrNull() ?: return null.also { invalid("$path[$index]") }
            if (index == 0) {
                if (!LANGUAGE_SERVER_COMMAND.matches(part)) return null.also { invalid("$path[$index]") }
            } else {
                val hasPath = part.isEmpty() || part.length > MAX_LANGUAGE_SERVER_COMMAND_CHARS ||
                    part.any { it == '/' || it == '\\' || it.isISOControl() } || part.contains("..")
                if (hasPath) return null.also { invalid("$path[$index]") }
            }
            parts += part
        }
        return parts
    }

    /** 可选安装命令：首项必须是受限的包管理器，参数按 argv 保存、由宿主逐项引用后执行。 */
    internal fun PluginManifestReader.readLanguageServerInstallCommand(raw: JsonElement?, path: String): List<String>? {
        val array = raw as? JsonArray ?: return null.also { invalid(path) }
        if (array.isEmpty() || array.size > MAX_LANGUAGE_SERVER_COMMAND_PARTS) {
            return null.also { invalid(path) }
        }
        val parts = mutableListOf<String>()
        array.forEachIndexed { index, element ->
            val part = element.stringOrNull() ?: return null.also { invalid("$path[$index]") }
            if (index == 0) {
                if (part !in LANGUAGE_SERVER_INSTALLERS) return null.also { invalid("$path[$index]") }
            } else {
                val invalidArg = part.isEmpty() ||
                    part.length > MAX_LANGUAGE_SERVER_COMMAND_CHARS ||
                    part.any { it.isISOControl() } ||
                    part.contains("..")
                if (invalidArg) return null.also { invalid("$path[$index]") }
            }
            parts += part
        }
        return parts
    }

    /** 初始化参数与 settings 只接受 JSON 对象，并限制序列化后的 UTF-8 字节数。 */
    internal fun PluginManifestReader.readLanguageServerJsonObject(raw: JsonElement, path: String): JsonObject? {
        val obj = raw as? JsonObject ?: return null.also { invalid(path) }
        val bytes = obj.toString().toByteArray(Charsets.UTF_8).size
        if (bytes > MAX_LANGUAGE_SERVER_JSON_BYTES) return null.also { invalid(path) }
        return obj
    }

    /** `when` 仅允许编辑器选区菜单使用；扩展名 / 文件名至少一个。 */
    internal fun PluginManifestReader.readUiEntryWhen(raw: JsonElement?, path: String): PluginUiEntryWhenRef? {
        if (raw == null) return null
        val obj = raw as? JsonObject ?: return null.also { invalid(path) }
        obj.keys.filter { it !in UI_ENTRY_WHEN_KEYS }.forEach {
            err(PluginErrorCode.UNSUPPORTED_FIELD, "$path.$it")
        }
        val extensions = readExtensions(obj["extensions"], "$path.extensions", allowEmpty = true) ?: return null
        val filenames = readFilenames(obj["filenames"], "$path.filenames") ?: return null
        if (extensions.isEmpty() && filenames.isEmpty()) return null.also { invalid(path) }
        return PluginUiEntryWhenRef(extensions, filenames)
    }

    internal fun PluginManifestReader.readConfigPage(raw: JsonElement?, path: String): String? {
        if (raw == null) return null
        val value = raw.stringOrNull() ?: return null.also { invalid(path) }
        if (value.isBlank() || !PluginManifestParser.isSafeRelativePath(value)) return null.also { invalid(path) }
        val lower = value.lowercase()
        if (!lower.endsWith(".html") && !lower.endsWith(".htm")) return null.also { invalid(path) }
        return value
    }
