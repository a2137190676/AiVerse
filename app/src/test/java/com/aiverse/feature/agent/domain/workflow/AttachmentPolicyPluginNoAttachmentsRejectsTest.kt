package com.aiverse.feature.agent.domain.workflow

import org.junit.Test

class AttachmentPolicyPluginNoAttachmentsRejectsTest {
    @Test
    fun scenario() {
        val ans = PluginAttachmentPolicy.rejectsWorkflowAttachments(WorkflowDescriptor("d:f", "F", "d", WorkflowCapabilities(attachments = false)))
        org.junit.Assert.assertTrue(ans)
    }
}
