package com.aiverse.feature.agent.domain.workflow

import com.aiverse.feature.plugins.runtime.RegistryStubWorkflow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowRegistryResyncReplacesTest {
    @Test
    fun scenario() {
        val registry = AgentWorkflowRegistry(RegistryStubWorkflow())
        registry.syncPluginWorkflows("demo", listOf(WorkflowDescriptor("demo:old", "Old", "demo") to RegistryStubWorkflow()))
        registry.syncPluginWorkflows("demo", listOf(WorkflowDescriptor("demo:new", "New", "demo") to RegistryStubWorkflow()))
        assertNull(registry.findDescriptor("demo:old"))
        assertNotNull(registry.findDescriptor("demo:new"))
    }
}
