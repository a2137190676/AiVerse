package com.aiverse.feature.agent.domain.workflow

import org.junit.Test

class AttachmentPolicyNoAttachmentsUseFalseTest {
    @Test
    fun scenario() {
        val ans = PluginAttachmentPolicy.usesAttachmentWorkflow(WorkflowDescriptor("d:f", "F", "d", WorkflowCapabilities(attachments = false)))
        org.junit.Assert.assertFalse(ans)
    }
}
