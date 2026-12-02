package com.aiverse.feature.agent.domain.command

import com.aiverse.R
import javax.inject.Inject

/**
 * /result —— 汇总最近一轮或整个会话的文件改动与失败工具调用。
 * `/result all` 查看整个会话累计，其余参数视为用法错误。
 */
class ResultCommandHandler @Inject constructor() : ActionCommandHandler {
    override val name = "result"
    override val descriptionRes = R.string.slash_command_result_desc
    override val acceptsArgs = true

    override fun execute(context: SlashCommandContext, args: String) {
        context.showTaskResult(args)
    }
}
