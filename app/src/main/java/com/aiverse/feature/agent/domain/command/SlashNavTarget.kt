package com.aiverse.feature.agent.domain.command

/**
 * 斜杠命令触发的 UI 导航目标。
 *
 * 命令处理器在 domain 层不直接持有 UI；需要打开某面板/页面时通过
 * [SlashCommandContext.requestNavigation] 上报目标，由 ViewModel 转成一次性导航事件，
 * 面板/主页收集后调用现有的 `onOpen*` 回调。
 */
enum class SlashNavTarget {
    /** 打开终端页。 */
    TERMINAL,

    /** 打开 Git 视图。 */
    GIT,

    /** 打开 MCP 服务器页。 */
    MCP,

    /** 打开技能管理页。 */
    SKILLS,

    /** 打开思考强度设置。 */
    THINKING,

    /** 打开聊天内模型选择抽屉。 */
    MODELS,

    /** 打开搜索提供商设置页。 */
    WEB_SEARCH_PROVIDERS,

    /** 打开工作区选择抽屉。 */
    WORKSPACE
}
