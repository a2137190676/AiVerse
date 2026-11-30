package com.aiverse.feature.scheduler.domain.parser

/**
 * 可视化周期规则 → 标准 5 字段 cron 表达式（#318）。
 *
 * 字段口径与 [ScheduleParser] 一致：分 时 日 月 周；周字段 0=周日，1=周一 … 6=周六。
 * 入参不合法时返回 null，由页面层提示「无法计算下次时间」。纯 JVM，不依赖 Android。
 */
object CronBuilder {

    /** 每 [interval] 分钟：`*/n * * * *`，interval 取值 1–59。 */
    fun everyMinutes(interval: Int): String? =
        if (interval in 1..59) "*/$interval * * * *" else null

    /** 每 [interval] 小时（整点触发）：`0 */n * * *`，interval 取值 1–23。 */
    fun everyHours(interval: Int): String? =
        if (interval in 1..23) "0 */$interval * * *" else null

    /** 每天 [hour]:[minute] 触发。 */
    fun daily(hour: Int, minute: Int): String? =
        if (isTime(hour, minute)) "${minute.pad()} ${hour.pad()} * * *" else null

    /** 每周 [dow]（0=周日 … 6=周六）的 [hour]:[minute] 触发。 */
    fun weekly(dow: Int, hour: Int, minute: Int): String? =
        if (dow in 0..6 && isTime(hour, minute)) {
            "${minute.pad()} ${hour.pad()} * * $dow"
        } else null

    /** 每月 [dayOfMonth] 号 [hour]:[minute] 触发。 */
    fun monthly(dayOfMonth: Int, hour: Int, minute: Int): String? =
        if (dayOfMonth in 1..31 && isTime(hour, minute)) {
            "${minute.pad()} ${hour.pad()} $dayOfMonth * *"
        } else null

    /** 解析 `HH:mm` 文本；非法返回 null。 */
    fun parseTime(text: String): Pair<Int, Int>? {
        val parts = text.trim().split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        return if (isTime(hour, minute)) hour to minute else null
    }

    private fun isTime(hour: Int, minute: Int) = hour in 0..23 && minute in 0..59

    private fun Int.pad(): String = toString().padStart(2, '0')
}
