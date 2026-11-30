package com.aiverse.feature.agent.domain.command

import com.aiverse.R
import javax.inject.Inject

/**
 * /terminal —— 打开终端页。
 */
class TerminalHandler @Inject constructor() : ActionCommandHandler {
    override val name = "terminal"
    override val descriptionRes = R.string.slash_command_terminal_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.requestNavigation(SlashNavTarget.TERMINAL)
    }
}

/**
 * /git —— 打开 Git 操作视图。
 */
class GitHandler @Inject constructor() : ActionCommandHandler {
    override val name = "git"
    override val descriptionRes = R.string.slash_command_git_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.requestNavigation(SlashNavTarget.GIT)
    }
}

/**
 * /mcp —— 打开 MCP 服务器页。
 */
class McpHandler @Inject constructor() : ActionCommandHandler {
    override val name = "mcp"
    override val descriptionRes = R.string.slash_command_mcp_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.requestNavigation(SlashNavTarget.MCP)
    }
}

/**
 * /thinking —— 打开思考强度设置。
 */
class ThinkingHandler @Inject constructor() : ActionCommandHandler {
    override val name = "thinking"
    override val descriptionRes = R.string.slash_command_thinking_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.requestNavigation(SlashNavTarget.THINKING)
    }
}

/**
 * /models —— 切换模型。
 */
class ModelsHandler @Inject constructor() : ActionCommandHandler {
    override val name = "models"
    override val descriptionRes = R.string.slash_command_models_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.requestNavigation(SlashNavTarget.MODELS)
    }
}

/**
 * /web-search-list —— 打开搜索提供商设置页。
 */
class WebSearchProvidersHandler @Inject constructor() : ActionCommandHandler {
    override val name = "web-search-list"
    override val descriptionRes = R.string.slash_command_web_search_list_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.requestNavigation(SlashNavTarget.WEB_SEARCH_PROVIDERS)
    }
}

/**
 * /workspace —— 切换工作区。
 */
class WorkspaceHandler @Inject constructor() : ActionCommandHandler {
    override val name = "workspace"
    override val descriptionRes = R.string.slash_command_workspace_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.requestNavigation(SlashNavTarget.WORKSPACE)
    }
}
