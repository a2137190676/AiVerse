package com.aiverse.feature.agent.domain.workflow

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginAttachmentPolicyTest {
    @Test
    fun pluginWorkflowWithoutAttachmentsRejectsFiles() {
        val descriptor = WorkflowDescriptor(
            id = "demo.plugin:flow",
            displayName = "Flow",
            pluginId = "demo.plugin",
            capabilities = WorkflowCapabilities(attachments = false)
        )
        assertTrue(PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor))
        assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor))
    }

    @Test
    fun pluginWorkflowWithAttachmentsAllowsFiles() {
        val descriptor = WorkflowDescriptor(
            id = "demo.plugin:flow",
            displayName = "Flow",
            pluginId = "demo.plugin",
            capabilities = WorkflowCapabilities(attachments = true)
        )
        assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor))
        assertTrue(PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor))
    }

    @Test
    fun builtinWorkflowIsNotRejectedByPluginPolicy() {
        assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
        assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
    }
}
