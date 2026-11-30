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
 * /skills —— 打开技能管理页。
 */
class SkillsHandler @Inject constructor() : ActionCommandHandler {
    override val name = "skills"
    override val descriptionRes = R.string.slash_command_skills_desc

    override fun execute(context: SlashCommandContext, args: String) {
        context.requestNavigation(SlashNavTarget.SKILLS)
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
 * /models —— 打开聊天内模型选择抽屉。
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

/**
 * /git close-issue —— 关闭指定 issue，转交 agent 回合调用仓库协作工具执行。
 */
class GitCloseIssueHandler @Inject constructor() : ActionCommandHandler {
    override val name = "close-issue"
    override val parent = "git"
    override val descriptionRes = R.string.slash_command_git_close_issue_desc
    override val acceptsArgs = true

    override fun execute(context: SlashCommandContext, args: String) {
        if (args.isBlank()) return
        context.runGitAction(
            buildString {
                appendLine("请通过仓库协作工具关闭指定的 issue。")
                appendLine("issue 编号：$args")
                appendLine("完成后回报结果；若缺少仓库权限或对应工具不可用，明确说明原因，不要臆造操作结果。")
            }
        )
    }
}

/**
 * /git merge-pr —— 合并指定 Pull Request，转交 agent 回合调用仓库协作工具执行。
 */
class GitMergePrHandler @Inject constructor() : ActionCommandHandler {
    override val name = "merge-pr"
    override val parent = "git"
    override val descriptionRes = R.string.slash_command_git_merge_pr_desc
    override val acceptsArgs = true

    override fun execute(context: SlashCommandContext, args: String) {
        if (args.isBlank()) return
        context.runGitAction(
            buildString {
                appendLine("请通过仓库协作工具合并指定的 Pull Request。")
                appendLine("Pull Request 编号：$args（若形如 #N into #M，N 为待合并 PR，M 为目标分支或 PR）")
                appendLine("完成后回报结果；若缺少仓库权限或对应工具不可用，明确说明原因，不要臆造操作结果。")
            }
        )
    }
}
