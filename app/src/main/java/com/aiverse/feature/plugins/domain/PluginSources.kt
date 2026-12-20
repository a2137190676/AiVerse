package com.aiverse.feature.plugins.domain

import com.aiverse.feature.agent.domain.skill.Skill
import com.aiverse.feature.agent.domain.skill.SkillSource
import com.aiverse.feature.agent.domain.subagent.AgentDefinition
import com.aiverse.feature.agent.domain.subagent.AgentDefinitionSource
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton

/** 插件贡献的技能来源；内容来自插件包，不写入远程服务器技能目录，SSH 模式下同样可用。 */
@Singleton
class PluginSkillSource @Inject constructor(
    private val managerLazy: Lazy<PluginManager>
) : SkillSource {

    private val manager: PluginManager get() = managerLazy.get()

    override fun listSkills(force: Boolean): List<Skill> = manager.activeSkills()

    /** 全部插件技能，不论插件是否启用，供设置页全量展示。 */
    fun listAllSkills(): List<Skill> = manager.allSkills()

    override fun loadInstructions(name: String): String? =
        listSkills().firstOrNull { it.name.equals(name, ignoreCase = true) }?.instructions
}

/** 插件贡献的子代理来源。 */
@Singleton
class PluginAgentSource @Inject constructor(
    private val managerLazy: Lazy<PluginManager>
) : AgentDefinitionSource {

    private val manager: PluginManager get() = managerLazy.get()

    override fun listDefinitions(): List<AgentDefinition> = manager.activeAgents()

    /** 含已停用插件的定义，供还原在途子会话使用。 */
    fun listAllDefinitions(): List<AgentDefinition> = manager.allAgents()

    /** 插件集合的变更序号，并入子代理清单的缓存版本。 */
    val revision: Long get() = manager.revision
}
