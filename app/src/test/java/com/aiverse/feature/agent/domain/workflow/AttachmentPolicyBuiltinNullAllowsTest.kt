package com.aiverse.feature.agent.domain.workflow

import org.junit.Test

class AttachmentPolicyBuiltinNullAllowsTest {
    @Test
    fun scenario() {
        val ans = PluginAttachmentPolicy.rejectsWorkflowAttachments(null)
        assertn
    }
}
