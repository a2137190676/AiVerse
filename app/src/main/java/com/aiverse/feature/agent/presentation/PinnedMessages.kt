package com.aiverse.feature.agent.presentation

/** 单会话最多粘住的消息条数（#807）。 */
internal const val MAX_PINNED_MESSAGES = 8

private val MARKDOWN_IMAGE_ONLY = Regex("^!\\[[^\\]]*]\\([^)]*\\)$")
private val HTML_IMAGE_ONLY = Regex("^<img\\b[^>]*>$", RegexOption.IGNORE_CASE)
private val MARKDOWN_QUOTE = Regex("^>+\\s*")
private val MARKDOWN_HEADING = Regex("^(#{1,6}\\s+|#{1,6}$)")
private val MARKDOWN_BULLET = Regex("^[-*+]\\s+")
private val MARKDOWN_ORDERED = Regex("^\\d+[.)]\\s+")
private val MARKDOWN_INLINE = Regex("^[*_~`]+")
private val MARKDOWN_HR = Regex("^(?:-{3,}|\\*{3,}|_{3,})$")

/**
 * 左缘粘住标签的文字（#807）：取正文前 2 个字，先剥掉行首 markdown 记号；
 * 纯图片显示「图片」，纯附件显示「附件」。
 */
internal fun pinnedTagLabel(
    content: String,
    attachments: List<AgentAttachment> = emptyList(),
    imageLabel: String = "图片",
    attachmentLabel: String = "附件",
    fallbackLabel: String = "消息"
): String {
    val nonEmptyLines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val imageOnlyLines = nonEmptyLines.isNotEmpty() && nonEmptyLines.all {
        MARKDOWN_IMAGE_ONLY.matches(it) || HTML_IMAGE_ONLY.matches(it)
    }
    if (imageOnlyLines) return imageLabel

    val text = nonEmptyLines.asSequence()
        .filterNot { MARKDOWN_IMAGE_ONLY.matches(it) || HTML_IMAGE_ONLY.matches(it) || MARKDOWN_HR.matches(it) }
        .map { stripLeadingMarkdown(it) }
        .firstOrNull { it.isNotEmpty() }
    if (text != null) return takeFirstGlyphs(text, 2)

    if (attachments.isNotEmpty()) {
        return if (attachments.all { it.isImage }) imageLabel else attachmentLabel
    }
    return fallbackLabel
}

private fun stripLeadingMarkdown(line: String): String {
    var text = line.trimStart()
    while (text.isNotEmpty()) {
        val next = when {
            text.startsWith("```") || text.startsWith("~~~") -> ""
            MARKDOWN_QUOTE.containsMatchIn(text) -> text.replaceFirst(MARKDOWN_QUOTE, "")
            MARKDOWN_HEADING.containsMatchIn(text) -> text.replaceFirst(MARKDOWN_HEADING, "")
            MARKDOWN_BULLET.containsMatchIn(text) -> text.replaceFirst(MARKDOWN_BULLET, "")
            MARKDOWN_ORDERED.containsMatchIn(text) -> text.replaceFirst(MARKDOWN_ORDERED, "")
            MARKDOWN_INLINE.containsMatchIn(text) -> text.replaceFirst(MARKDOWN_INLINE, "")
            else -> break
        }
        text = next.trimStart()
    }
    return text.trim()
}

private fun takeFirstGlyphs(text: String, count: Int): String {
    if (text.isEmpty()) return text
    val glyphCount = text.codePointCount(0, text.length)
    val end = text.offsetByCodePoints(0, minOf(count, glyphCount))
    return text.substring(0, end).trim()
}

/**
 * 可粘住的消息 id 口径：用户消息（非系统通知/压缩分隔线/结果卡片）+ 每轮的最终回复
 * （由聊天页的 resultMessageIds 传入，排除生成中的最新一轮）。插件 / 外部会话不提供粘住，
 * 由调用方清空该集合。
 */
internal fun pinnableMessageIds(
    messages: List<AgentUIMessage>,
    resultMessageIds: Set<String>
): Set<String> {
    val ids = resultMessageIds.toMutableSet()
    messages.forEach { message ->
        if (message.role == MessageRole.USER &&
            !message.isBackgroundNotification &&
            !message.content.startsWith(BACKGROUND_NOTIFICATION_PREFIX) &&
            !message.isCompactionMarker &&
            !message.isContextSummary &&
            message.resultCard == null &&
            (message.content.hasVisibleContent() || message.attachments.isNotEmpty())
        ) {
            ids += message.id
        }
    }
    return ids
}
