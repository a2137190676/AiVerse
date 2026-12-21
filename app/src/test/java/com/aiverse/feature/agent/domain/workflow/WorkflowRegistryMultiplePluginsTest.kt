package com.aiverse.feature.agent.domain.workflow

import com.aiverse.feature.plugins.runtime.RegistryStubWorkflow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowRegistryMultiplePluginsTest {
    @Test
    fun scenario() {
        val registry = AgentWorkflowRegistry(RegistryStubWorkflow())
        registry.syncPluginWorkflows("a", listOf(WorkflowDescriptor("a:one", "1", "a") to RegistryStubWorkflow()))
        registry.syncPluginWorkflows("b", listOf(WorkflowDescriptor("b:one", "2", "b") to RegistryStubWorkflow()))
        assertNotNull(registry.findDescriptor("a:one"))
        assertNotNull(registry.findDescriptor("b:one"))
    }
}
