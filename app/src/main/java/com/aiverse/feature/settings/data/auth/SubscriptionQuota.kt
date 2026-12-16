package com.aiverse.feature.settings.data.auth

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import java.time.Instant

/** 账号订阅型提供商的用量窗口（0~100，窗口长度未知时为 null）。 */
data class SubscriptionQuotaWindow(
    val usedPercent: Double,
    val windowMinutes: Int?
)

data class SubscriptionQuota(
    val windows: List<SubscriptionQuotaWindow>,
    val limitReached: Boolean
)

internal fun parseCodexSubscriptionUsage(body: String, json: kotlinx.serialization.json.Json): SubscriptionQuota? {
    val root = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull() ?: return null
    val rateLimit = root["rate_limit"] as? JsonObject ?: return null
    val windows = listOf("primary_window", "secondary_window").mapNotNull { key ->
        val window = rateLimit[key] as? JsonObject ?: return@mapNotNull null
        val usedPercent = window["used_percent"].numberOrNull() ?: return@mapNotNull null
        val seconds = window["limit_window_seconds"].longOrNull()
        SubscriptionQuotaWindow(
            usedPercent = usedPercent.coerceIn(0.0, 100.0),
            windowMinutes = seconds?.takeIf { it > 0 }?.let { ((it + 59) / 60).toInt() }
        )
    }
    return SubscriptionQuota(
        windows = windows,
        limitReached = rateLimit["limit_reached"]?.primitiveOrNull?.booleanOrNull == true
    )
}

internal fun parseGrokWeeklyUsage(body: JsonObject, now: Instant = Instant.now()): SubscriptionQuota? {
    val config = body["config"] as? JsonObject ?: return null
    val period = config["currentPeriod"] as? JsonObject ?: return null
    val start = period["start"].stringOrNull()?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return null
    val end = period["end"].stringOrNull()?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return null
    if (!end.isAfter(start)) return null
    val type = period["type"].stringOrNull()?.uppercase().orEmpty()
    if (!type.contains("WEEK")) return null
    // 新一周还没有用量时不返回 creditUsagePercent
    val percent = config["creditUsagePercent"].numberOrNull() ?: if (end.isAfter(now)) 0.0 else return null
    return SubscriptionQuota(
        windows = listOf(SubscriptionQuotaWindow(percent.coerceIn(0.0, 100.0), 7 * 24 * 60)),
        limitReached = percent >= 100.0
    )
}

internal fun parseGrokMonthlyUsage(body: JsonObject): SubscriptionQuota? {
    val config = body["config"] as? JsonObject ?: return null
    val start = config["billingPeriodStart"].stringOrNull()?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return null
    val end = config["billingPeriodEnd"].stringOrNull()?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return null
    if (!end.isAfter(start)) return null
    val limit = (config["monthlyLimit"] as? JsonObject)?.get("val").numberOrNull()
    val used = (config["used"] as? JsonObject)?.get("val").numberOrNull()
    if (limit == null || limit <= 0.0 || used == null) return null
    return SubscriptionQuota(
        windows = listOf(
            SubscriptionQuotaWindow(
                usedPercent = (used / limit * 100.0).coerceIn(0.0, 100.0),
                windowMinutes = (java.time.Duration.between(start, end).toMinutes().toInt().coerceAtLeast(1))
            )
        ),
        limitReached = used >= limit
    )
}

internal fun JsonObject.isUnifiedBilling(): Boolean =
    ((this["config"] as? JsonObject)?.get("isUnifiedBillingUser") as? JsonPrimitive)?.booleanOrNull == true

private val kotlinx.serialization.json.JsonElement?.primitiveOrNull: JsonPrimitive?
    get() = this as? JsonPrimitive

private fun kotlinx.serialization.json.JsonElement?.numberOrNull(): Double? =
    primitiveOrNull?.contentOrNull?.toDoubleOrNull()

private fun kotlinx.serialization.json.JsonElement?.longOrNull(): Long? =
    primitiveOrNull?.contentOrNull?.toLongOrNull()

private fun kotlinx.serialization.json.JsonElement?.stringOrNull(): String? =
    primitiveOrNull?.contentOrNull?.takeIf { it.isNotBlank() }
