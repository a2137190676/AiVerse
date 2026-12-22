package com.aiverse.feature.plugins.domain

import com.aiverse.feature.agent.domain.dashboard.DashboardRefreshReason
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** 缺省视为空列表；每项必须有局部 ID、标题与 handler；refreshOn 可选、去重。 */
internal fun PluginManifestReader.readDashboards(
    raw: JsonElement?,
    path: String
): List<PluginDashboardRef>? {
    if (raw == null) return emptyList()
    val array = raw as? JsonArray ?: return null.also { invalid(path) }
    if (array.size > MAX_DASHBOARDS) return null.also { invalid(path) }
    val result = mutableListOf<PluginDashboardRef>()
    var ok = true
    array.forEachIndexed { index, element ->
        val itemPath = "$path[$index]"
        val item = element as? JsonObject
        if (item == null) {
            invalid(itemPath)
            ok = false
            return@forEachIndexed
        }
        item.keys.filter { it !in DASHBOARD_KEYS }.forEach {
            err(PluginErrorCode.UNSUPPORTED_FIELD, "$itemPath.$it")
            ok = false
        }
        val id = item["id"]?.stringOrNull()?.takeIf { LOCAL_ID.matches(it) }
        val titleRaw = item["title"]
        val title = if (titleRaw != null) parseLocalized(titleRaw, "$itemPath.title", MAX_NAME) else null
        val handler = item["handler"]?.stringOrNull()?.trim()?.takeIf { HANDLER_NAME.matches(it) }
        val refreshOn = readRefreshOn(item["refreshOn"], "$itemPath.refreshOn")
        if (id == null) { invalid("$itemPath.id"); ok = false }
        if (title == null) { invalid("$itemPath.title"); ok = false }
        if (handler == null) { invalid("$itemPath.handler"); ok = false }
        if (refreshOn == null) ok = false
        if (id != null && title != null && handler != null && refreshOn != null) {
            if (result.any { it.id == id }) {
                err(PluginErrorCode.DUPLICATE_ID, "$path.$id")
                ok = false
            } else {
                result += PluginDashboardRef(
                    id = id,
                    title = title,
                    handler = handler,
                    refreshOn = refreshOn
                )
            }
        }
    }
    return if (ok) result else null
}

/** 缺省或空数组都沿用默认时机；出现未知值、非字符串或重复值即无效。 */
private fun PluginManifestReader.readRefreshOn(
    raw: JsonElement?,
    path: String
): Set<DashboardRefreshReason>? {
    if (raw == null) return DashboardRefreshReason.DEFAULT
    val array = raw as? JsonArray ?: return null.also { invalid(path) }
    if (array.isEmpty()) return DashboardRefreshReason.DEFAULT
    val result = linkedSetOf<DashboardRefreshReason>()
    for ((index, element) in array.withIndex()) {
        val text = (element as? JsonPrimitive)?.takeIf { it.isString }?.content
        val reason = text?.let { DashboardRefreshReason.fromWire(it) }
        if (reason == null || reason in result) {
            invalid("$path[$index]")
            return null
        }
        result += reason
    }
    return result
}