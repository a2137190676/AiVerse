package com.aiverse.feature.agent.domain.workflow

import com.aiverse.feature.plugins.runtime.RegistryStubWorkflow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowRegistryUnknownThrowsTest {
    @Test
    fun scenario() {
        val registry = AgentWorkflowRegistry(RegistryStubWorkflow())
        try {
            registry.resolve("missing:flow")
            org.junit.Assert.fail("expected exception")
        } catch (e: WorkflowNotFoundException) {
            org.junit.Assert.assertTrue(e.message.orEmpty().contains("missing:flow"))
        }
    }
}
