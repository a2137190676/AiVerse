package com.aiverse.feature.agent.domain.workflow

import org.junit.Test

class AttachmentPolicyUsesMatchesRejectsInverseTest {
    @Test
    fun scenario() {
        val ans = PluginAttachmentPolicy.usesAttachmentWorkflow(WorkflowDescriptor("d:f", "F", "d", WorkflowCapabilities(attachments = true)))
        org.junit.Assert.assertTrue(ans)
    }
}
