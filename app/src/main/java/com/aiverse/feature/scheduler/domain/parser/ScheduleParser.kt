package com.aiverse.feature.scheduler.domain.parser

import com.aiverse.feature.scheduler.domain.model.OneTimeTrigger
import com.aiverse.feature.scheduler.domain.model.TriggerType
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * 定时表达式解析（#318 P1，纯 JVM、不依赖 Android）。
 *
 * - cron：标准 5 字段（分 时 日 月 周），支持星号、每 n 步、单值、区间与逗号列表；
 * - 一次性：`in 1s` / `in 30m` / `in 2h` / `in 1d` 延时；`at yyyy-MM-dd HH:mm` 定点；
 *   `tomorrow HH:mm` 次日定点；其它描述保留为 NATURAL_LANGUAGE，留待后续模型解析。
 */
object ScheduleParser {

    private data class CronFields(
        val minute: Set<Int>,
        val hour: Set<Int>,
        val dom: Set<Int>,
        val month: Set<Int>,
        val dow: Set<Int>
    )

    /** 校验 cron 表达式是否合法；合法返回 true。 */
    fun isValidCron(expr: String): Boolean = parseCron(expr) != null

    /** 计算 [after]（epoch 毫秒）之后下一次 cron 触发时间；无匹配返回 null。 */
    fun nextCronRun(expr: String, after: Long, zoneId: ZoneId = ZoneId.systemDefault()): Long? {
        val fields = parseCron(expr) ?: return null
        var cursor = LocalDateTime.ofEpochSecond(after / 1000, 0, zoneId.rules.getOffset(LocalDateTime.now()))
        // 最多向后扫 366 天，避免非法表达式死循环。
        repeat(60 * 24 * 366) {
            cursor = cursor.plusMinutes(1)
            if (matches(fields, cursor)) {
                return cursor.atZone(zoneId).toInstant().toEpochMilli()
            }
        }
        return null
    }

    /** 解析一次性触发描述；无法识别返回 null。[now] 为当前 epoch 毫秒。 */
    fun parseOneTime(raw: String, now: Long): OneTimeTrigger? {
        val text = raw.trim().lowercase()
        return when {
            text.startsWith("in ") -> parseDelay(text.removePrefix("in ").trim(), now)
            text.startsWith("at ") -> parseAt(text.removePrefix("at ").trim())
            text.startsWith("tomorrow ") -> parseTomorrow(text.removePrefix("tomorrow ").trim(), now)
            text.isBlank() -> null
            else -> OneTimeTrigger(TriggerType.NATURAL_LANGUAGE, naturalLanguage = raw.trim())
        }
    }

    private fun parseDelay(spec: String, now: Long): OneTimeTrigger? {
        val match = Regex("""^(\d+)\s*(s|m|h|d)$""").matchEntire(spec) ?: return null
        val amount = match.groupValues[1].toLong()
        val ms = when (match.groupValues[2]) {
            "s" -> amount * 1_000L
            "m" -> amount * 60_000L
            "h" -> amount * 3_600_000L
            "d" -> amount * 86_400_000L
            else -> return null
        }
        return OneTimeTrigger(TriggerType.DELAY, delayMs = ms, atMillis = now + ms)
    }

    private fun parseAt(spec: String): OneTimeTrigger? {
        val time = runCatching {
            LocalDateTime.parse(spec, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull() ?: return null
        return OneTimeTrigger(TriggerType.AT, atMillis = time)
    }

    private fun parseTomorrow(spec: String, now: Long): OneTimeTrigger? {
        val time = runCatching {
            LocalTime.parse(spec, java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
        }.getOrNull() ?: return null
        val tomorrow = LocalDateTime.ofEpochSecond(now / 1000, 0, ZoneId.systemDefault().rules.getOffset(LocalDateTime.now()))
            .plusDays(1).withHour(time.hour).withMinute(time.minute).withSecond(0).withNano(0)
        val millis = tomorrow.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return OneTimeTrigger(TriggerType.AT, atMillis = millis)
    }

    private fun parseCron(expr: String): CronFields? {
        val parts = expr.trim().split("\\s+".toRegex())
        if (parts.size != 5) return null
        val minute = parseField(parts[0], 0..59) ?: return null
        val hour = parseField(parts[1], 0..23) ?: return null
        val dom = parseField(parts[2], 1..31) ?: return null
        val month = parseField(parts[3], 1..12) ?: return null
        val dow = parseDow(parts[4]) ?: return null
        return CronFields(minute, hour, dom, month, dow)
    }

    private fun matches(fields: CronFields, time: LocalDateTime): Boolean {
        if (time.minute !in fields.minute) return false
        if (time.hour !in fields.hour) return false
        if (time.dayOfMonth !in fields.dom) return false
        if (time.monthValue !in fields.month) return false
        // LocalDateTime.dayOfWeek: MONDAY=1 … SUNDAY=7；cron 0/7=周日，1=周一 … 6=周六。
        val cronDow = when (time.dayOfWeek.value) {
            7 -> 0
            else -> time.dayOfWeek.value
        }
        return cronDow in fields.dow
    }

    private fun parseDow(raw: String): Set<Int>? {
        val values = parseField(raw, 0..7) ?: return null
        // 7（周日）归一到 0。
        return values.map { if (it == 7) 0 else it }.toSet()
    }

    private fun parseField(raw: String, range: IntRange): Set<Int>? {
        val result = mutableSetOf<Int>()
        for (token in raw.split(",")) {
            when {
                token == "*" -> return range.toSet()
                token.startsWith("*/") -> {
                    val step = token.removePrefix("*/").toIntOrNull()?.takeIf { it > 0 } ?: return null
                    result.addAll(range.filter { it % step == 0 })
                }
                token.contains("-") -> {
                    val (a, b) = token.split("-", limit = 2).let { it[0].toIntOrNull() to it[1].toIntOrNull() }
                    if (a == null || b == null || a > b) return null
                    result.addAll(a..b)
                }
                else -> {
                    val v = token.toIntOrNull() ?: return null
                    if (v !in range) return null
                    result.add(v)
                }
            }
        }
        return result.takeIf { it.isNotEmpty() }
    }
}
