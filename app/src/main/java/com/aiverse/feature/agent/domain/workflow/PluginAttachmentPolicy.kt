package com.aiverse.feature.agent.domain.workflow

/** 插件工作流附件准入判断：无 attachments 能力的工作流拒绝发送附件，有能力的走插件附件读取链路。 */
internal object PluginAttachmentPolicy {
    fun usesAttachmentWorkflow(descriptor: WorkflowDescriptor?): Boolean =
        descriptor?.pluginId != null && descriptor.capabilities.attachments

    fun rejectsWorkflowAttachments(descriptor: WorkflowDescriptor?): Boolean =
        descriptor?.pluginId != null && !descriptor.capabilities.attachments
}
