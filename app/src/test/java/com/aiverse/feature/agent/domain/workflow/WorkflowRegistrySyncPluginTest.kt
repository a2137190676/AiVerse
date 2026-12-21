package com.aiverse.feature.agent.domain.workflow

import com.aiverse.feature.plugins.runtime.RegistryStubWorkflow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowRegistrySyncPluginTest {
    @Test
    fun scenario() {
        val registry = AgentWorkflowRegistry(RegistryStubWorkflow())
        val d = WorkflowDescriptor("demo:flow", "Flow", "demo")
        registry.syncPluginWorkflows("demo", listOf(d to RegistryStubWorkflow()))
        assertEquals(d, registry.findDescriptor("demo:flow"))
    }
}
