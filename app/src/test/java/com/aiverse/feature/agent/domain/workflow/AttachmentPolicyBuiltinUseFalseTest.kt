package com.aiverse.feature.agent.domain.workflow

import org.junit.Test

class AttachmentPolicyBuiltinUseFalseTest {
    @Test
    fun scenario() {
        val ans = PluginAttachmentPolicy.usesAttachmentWorkflow(WorkflowDescriptor("builtin", "b"))
        org.junit.Assert.assertFalse(ans)
    }
}
