package com.aiverse.feature.agent.domain.workflow

import org.junit.Test

class AttachmentPolicyPluginAttachmentsAllowsTest {
    @Test
    fun scenario() {
        val ans = PluginAttachmentPolicy.rejectsWorkflowAttachments(WorkflowDescriptor("d:f", "F", "d", WorkflowCapabilities(attachments = true)))
        org.junit.Assert.assertFalse(ans)
    }
}
