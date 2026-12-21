package com.aiverse.feature.agent.domain.workflow

import com.aiverse.feature.plugins.runtime.RegistryStubWorkflow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowRegistryNormalizeTrimsTest {
    @Test
    fun scenario() {
        val registry = AgentWorkflowRegistry(RegistryStubWorkflow())
        assertEquals("demo:flow", registry.normalizeWorkflowId(" demo:flow "))
    }
}
