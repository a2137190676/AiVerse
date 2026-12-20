package com.aiverse.feature.agent.domain.subagent

import com.aiverse.feature.plugins.domain.PluginAgentSource
import com.aiverse.feature.workspace.domain.FileAccessProvider
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentDefinitionRepositoryPluginTest {

    private val globalSource = mockk<GlobalDirectoryAgentSource> { every { listDefinitions() } returns emptyList() }.apply {
        every { listDefinitions() } returns emptyList()
        every { agentsRoot } returns "/global/agents"
    }
    private val projectSource = mockk<ProjectDirectoryAgentSource> { every { listDefinitions() } returns emptyList() }.apply {
        every { listDefinitions() } returns emptyList()
        every { agentsRoot } returns "/project/agents"
    }
    private val config = mockk<AgentDefinitionConfigRepository>().apply {
        every { disabledNames() } returns emptySet()
    }
    private val pluginSource = mockk<PluginAgentSource>().apply {
        every { listDefinitions() } returns emptyList()
        every { listAllDefinitions() } returns emptyList()
        every { revision } returns 0L
    }
    private val repository = AgentDefinitionRepository(
        globalSource = globalSource,
        projectSource = projectSource,
        configRepository = config,
        fileAccess = mockk<FileAccessProvider>(relaxed = true),
        pluginSource = pluginSource
    )

    private fun agent(name: String) = AgentDefinition(
        name = name,
        description = "desc",
        prompt = "body"
    )

    @Test
    fun listAll_includesPluginDefinitionsWithPluginScope() {
        every { pluginSource.listAllDefinitions() } returns listOf(agent("demo:reviewer"))

        val all = repository.listAll()

        assertEquals(1, all.size)
        assertEquals(AgentDefinitionScope.PLUGIN, all.single().scope)
        assertEquals("demo:reviewer", all.single().definition.name)
    }

    @Test
    fun listEnabled_injectsPluginDefinitionsAndRespectsDisabled() {
        every { pluginSource.listDefinitions() } returns listOf(agent("demo:reviewer"), agent("demo:disabled"))
        every { config.disabledNames() } returns setOf("demo:disabled")

        val names = repository.listEnabled().map { it.definition.name }

        assertEquals(listOf("demo:reviewer"), names)
    }

    @Test
    fun find_fallsBackToPluginDefinition() {
        val reviewer = agent("demo:reviewer")
        every { pluginSource.listDefinitions() } returns listOf(reviewer)

        assertEquals(reviewer, repository.find("demo:reviewer"))
    }

    @Test
    fun find_returnsNullWhenPluginDefinitionDisabled() {
        every { config.disabledNames() } returns setOf("demo:reviewer")

        assertNull(repository.find("demo:reviewer"))
    }

    @Test
    fun definitionsVersion_includesPluginRevision() {
        every { pluginSource.revision } returns 42L

        assertEquals(42L, repository.definitionsVersion)
    }

    @Test
    fun save_pluginScopeIsReadOnly() {
        val error = repository.save(
            AgentDefinitionForm(
                name = "x",
                description = "",
                providerId = null,
                model = null,
                reasoningEffort = null,
                mode = null,
                allowedTools = emptyList(),
                disallowedTools = emptyList(),
                inject = emptySet(),
                prompt = "body"
            ),
            AgentDefinitionScope.PLUGIN
        )

        assertEquals(AgentSaveError.IO_FAILED, error)
    }

    @Test
    fun delete_pluginScopeReturnsFalse() {
        assertTrue(!repository.delete("demo:reviewer", AgentDefinitionScope.PLUGIN))
    }
}
