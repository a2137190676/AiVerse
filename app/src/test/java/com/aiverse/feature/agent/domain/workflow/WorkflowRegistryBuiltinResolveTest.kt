package com.aiverse.feature.agent.domain.workflow

import com.aiverse.feature.plugins.runtime.RegistryStubWorkflow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowRegistryBuiltinResolveTest {
    @Test
    fun scenario() {
        val wf = RegistryStubWorkflow()
        val registry = AgentWorkflowRegistry(wf)
        assertTrue(registry.resolve(null) === wf)
        assertTrue(registry.resolve(AgentWorkflowRegistry.BUILTIN_WORKFLOW_ID) === wf)
    }
}
