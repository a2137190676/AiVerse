package com.aiverse.feature.agent.domain.command

import com.aiverse.R
import javax.inject.Inject

/**
 * /new —— 新建当前会话。
 */
class NewSessionHandler @Inject constructor() : ActionCommandHandler {
    override val name = "new"
    override val descriptionRes = R.string.slash_command_new_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.openNewSession()
    }
}

/**
 * /web-search —— 切换联网搜索开关。
 */
class ToggleWebSearchHandler @Inject constructor() : ActionCommandHandler {
    override val name = "web-search"
    override val descriptionRes = R.string.slash_command_web_search_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.toggleWebSearchCommand()
    }
}

/**
 * /export —— 导出当前会话全量消息为 Markdown 文件。
 */
class ExportSessionHandler @Inject constructor() : ActionCommandHandler {
    override val name = "export"
    override val descriptionRes = R.string.slash_command_export_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.exportCurrentSession()
    }
}
