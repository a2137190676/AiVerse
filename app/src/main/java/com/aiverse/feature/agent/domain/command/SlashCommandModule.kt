package com.aiverse.feature.agent.domain.command

import dagger.Module
import dagger.Binds
import dagger.multibindings.IntoSet
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * 斜杠命令 multibinding：将每个内置 [ActionCommandHandler] 实现汇集为 Set，
 * 供 [SlashCommandRegistry] 构造注入（技能由注册表另行从 SkillRepository 读取）。
 *
 * 新增内置命令时在此追加一行 `@Binds @IntoSet` 绑定即可。
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class SlashCommandModule {

    @Binds
    @IntoSet
    abstract fun bindCompressCommandHandler(handler: CompressCommandHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindInitCommandHandler(handler: InitCommandHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindUsageCommandHandler(handler: UsageCommandHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindGoalCommandHandler(handler: GoalCommandHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindHelpCommandHandler(handler: HelpCommandHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindScheduleCommandHandler(handler: ScheduleCommandHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindNewSessionHandler(handler: NewSessionHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindToggleWebSearchHandler(handler: ToggleWebSearchHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindExportSessionHandler(handler: ExportSessionHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindResultCommandHandler(handler: ResultCommandHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindTerminalHandler(handler: TerminalHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindGitHandler(handler: GitHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindMcpHandler(handler: McpHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindSkillsHandler(handler: SkillsHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindThinkingHandler(handler: ThinkingHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindModelsHandler(handler: ModelsHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindWebSearchProvidersHandler(handler: WebSearchProvidersHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindWorkspaceHandler(handler: WorkspaceHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindGitCloseIssueHandler(handler: GitCloseIssueHandler): ActionCommandHandler

    @Binds
    @IntoSet
    abstract fun bindGitMergePrHandler(handler: GitMergePrHandler): ActionCommandHandler
}
