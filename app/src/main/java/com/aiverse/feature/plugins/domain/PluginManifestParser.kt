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

/** 宿主实现的插件 API 版本；清单 `engines.pluginApi` 的范围必须包含它。 */
object PluginApi {
    val VERSION = SemVer(1, 1, 0)
}

sealed interface ManifestParseResult {
    data class Success(val manifest: PluginManifest) : ManifestParseResult
    data class Failure(val errors: List<PluginError>) : ManifestParseResult
}

/**
 * `plugin.json` 的严格解析器：未知字段、未实现的贡献类型一律拒绝，不静默忽略。
 * 只做静态结构校验，不读取包内其他文件，也不执行任何代码。
 */
object PluginManifestParser {
    const val MAX_MANIFEST_BYTES = 256 * 1024

    fun parse(text: String, hostApi: SemVer = PluginApi.VERSION): ManifestParseResult {
        val root = try {
            Json.parseToJsonElement(text)
        } catch (e: IllegalArgumentException) {
            return failure(PluginErrorCode.MANIFEST_NOT_JSON, e.message?.lineSequence()?.firstOrNull().orEmpty().take(120))
        }
        val obj = root as? JsonObject ?: return failure(PluginErrorCode.MANIFEST_NOT_JSON, "root")
        return PluginManifestReader(hostApi).read(obj)
    }

    private fun failure(code: PluginErrorCode, detail: String) =
        ManifestParseResult.Failure(listOf(PluginError(code, detail)))





    const val MAX_PATH_LENGTH = 200
    const val MAX_PATH_DEPTH = 8

    /** 开发插件在宿主内的 ID 前缀：开发环境与已安装环境相互独立，同清单 ID 的两份插件并存。 */
    const val DEVELOPMENT_ID_PREFIX = "dev-"

    /** 插件 ID 同时用作安装目录名，读取已保存记录时也要用它拦住被篡改的值。开发插件的记录带 [DEVELOPMENT_ID_PREFIX]。 */
    fun isValidPluginId(id: String): Boolean = PLUGIN_ID.matches(id) || isDevelopmentPluginId(id)

    /** 开发插件在宿主内的 ID：开发环境与已安装环境相互独立，同清单 ID 的两份插件并存。 */
    fun developmentPluginId(manifestId: String): String = DEVELOPMENT_ID_PREFIX + manifestId

    fun isDevelopmentPluginId(id: String): Boolean =
        id.startsWith(DEVELOPMENT_ID_PREFIX) && PLUGIN_ID.matches(id.removePrefix(DEVELOPMENT_ID_PREFIX))

    /** 清单 `icon` 以 `.png` / `.webp` 结尾时按包内位图路径解析，其余值按内置图标名处理。 */
    fun isIconFilePath(value: String): Boolean {
        val lower = value.lowercase()
        return lower.endsWith(".png") || lower.endsWith(".webp")
    }

    /** 包内相对路径：不含绝对路径、`.` / `..` 段、空段、反斜杠与控制字符，长度与深度有限。 */
    fun isSafeRelativePath(path: String): Boolean {
        if (path.isEmpty() || path.length > MAX_PATH_LENGTH) return false
        if (path.startsWith('/') || path.contains('\\') || path.any { it.isISOControl() }) return false
        val segments = path.split('/')
        if (segments.size > MAX_PATH_DEPTH) return false
        return segments.none { it.isEmpty() || it == "." || it == ".." }
    }

}
