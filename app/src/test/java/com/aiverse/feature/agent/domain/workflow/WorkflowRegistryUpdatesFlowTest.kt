package com.aiverse.feature.agent.domain.workflow

import com.aiverse.feature.plugins.runtime.RegistryStubWorkflow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowRegistryUpdatesFlowTest {
    @Test
    fun scenario() {
        val registry = AgentWorkflowRegistry(RegistryStubWorkflow())
        registry.syncPluginWorkflows("demo", listOf(WorkflowDescriptor("demo:flow", "Flow", "demo") to RegistryStubWorkflow()))
        assertTrue(registry.workflows.value.any { it.id == "demo:flow" })
    }
}
