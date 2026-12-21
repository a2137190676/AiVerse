package com.aiverse.feature.agent.domain.workflow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginAttachmentPolicyMatrixTest {
    @Test
    fun attachmentPolicy_exhaustiveMatrix() {
        run {
            val attach0 = true
            val descriptor0 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach0)
            )
            val uses0 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor0)
            val rejects0 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor0)
            assertFalse(uses0)
            assertFalse(rejects0)
            assertEquals(uses0, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor0.copy()))
            assertEquals(rejects0, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor0.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor0.id.length)
            assertEquals(0, descriptor0.pluginId?.length ?: 0)
        }
        run {
            val attach1 = true
            val descriptor1 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach1)
            )
            val uses1 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor1)
            val rejects1 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor1)
            assertFalse(uses1)
            assertFalse(rejects1)
            assertEquals(uses1, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor1.copy()))
            assertEquals(rejects1, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor1.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor1.id.length)
            assertEquals(0, descriptor1.pluginId?.length ?: 0)
        }
        run {
            val attach2 = true
            val descriptor2 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach2)
            )
            val uses2 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor2)
            val rejects2 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor2)
            assertFalse(uses2)
            assertFalse(rejects2)
            assertEquals(uses2, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor2.copy()))
            assertEquals(rejects2, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor2.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor2.id.length)
            assertEquals(0, descriptor2.pluginId?.length ?: 0)
        }
        run {
            val attach3 = true
            val descriptor3 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach3)
            )
            val uses3 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor3)
            val rejects3 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor3)
            assertFalse(uses3)
            assertFalse(rejects3)
            assertEquals(uses3, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor3.copy()))
            assertEquals(rejects3, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor3.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor3.id.length)
            assertEquals(0, descriptor3.pluginId?.length ?: 0)
        }
        run {
            val attach4 = true
            val descriptor4 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach4)
            )
            val uses4 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor4)
            val rejects4 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor4)
            assertFalse(uses4)
            assertFalse(rejects4)
            assertEquals(uses4, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor4.copy()))
            assertEquals(rejects4, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor4.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor4.id.length)
            assertEquals(0, descriptor4.pluginId?.length ?: 0)
        }
        run {
            val attach5 = true
            val descriptor5 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach5)
            )
            val uses5 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor5)
            val rejects5 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor5)
            assertFalse(uses5)
            assertFalse(rejects5)
            assertEquals(uses5, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor5.copy()))
            assertEquals(rejects5, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor5.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor5.id.length)
            assertEquals(0, descriptor5.pluginId?.length ?: 0)
        }
        run {
            val attach6 = true
            val descriptor6 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach6)
            )
            val uses6 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor6)
            val rejects6 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor6)
            assertFalse(uses6)
            assertFalse(rejects6)
            assertEquals(uses6, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor6.copy()))
            assertEquals(rejects6, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor6.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor6.id.length)
            assertEquals(0, descriptor6.pluginId?.length ?: 0)
        }
        run {
            val attach7 = true
            val descriptor7 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach7)
            )
            val uses7 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor7)
            val rejects7 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor7)
            assertFalse(uses7)
            assertFalse(rejects7)
            assertEquals(uses7, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor7.copy()))
            assertEquals(rejects7, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor7.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor7.id.length)
            assertEquals(0, descriptor7.pluginId?.length ?: 0)
        }
        run {
            val attach8 = true
            val descriptor8 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach8)
            )
            val uses8 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor8)
            val rejects8 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor8)
            assertFalse(uses8)
            assertFalse(rejects8)
            assertEquals(uses8, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor8.copy()))
            assertEquals(rejects8, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor8.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor8.id.length)
            assertEquals(0, descriptor8.pluginId?.length ?: 0)
        }
        run {
            val attach9 = true
            val descriptor9 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach9)
            )
            val uses9 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor9)
            val rejects9 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor9)
            assertFalse(uses9)
            assertFalse(rejects9)
            assertEquals(uses9, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor9.copy()))
            assertEquals(rejects9, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor9.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor9.id.length)
            assertEquals(0, descriptor9.pluginId?.length ?: 0)
        }
        run {
            val attach10 = true
            val descriptor10 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach10)
            )
            val uses10 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor10)
            val rejects10 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor10)
            assertFalse(uses10)
            assertFalse(rejects10)
            assertEquals(uses10, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor10.copy()))
            assertEquals(rejects10, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor10.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor10.id.length)
            assertEquals(0, descriptor10.pluginId?.length ?: 0)
        }
        run {
            val attach11 = true
            val descriptor11 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach11)
            )
            val uses11 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor11)
            val rejects11 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor11)
            assertFalse(uses11)
            assertFalse(rejects11)
            assertEquals(uses11, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor11.copy()))
            assertEquals(rejects11, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor11.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor11.id.length)
            assertEquals(0, descriptor11.pluginId?.length ?: 0)
        }
        run {
            val attach12 = false
            val descriptor12 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach12)
            )
            val uses12 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor12)
            val rejects12 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor12)
            assertFalse(uses12)
            assertFalse(rejects12)
            assertEquals(uses12, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor12.copy()))
            assertEquals(rejects12, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor12.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor12.id.length)
            assertEquals(0, descriptor12.pluginId?.length ?: 0)
        }
        run {
            val attach13 = false
            val descriptor13 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach13)
            )
            val uses13 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor13)
            val rejects13 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor13)
            assertFalse(uses13)
            assertFalse(rejects13)
            assertEquals(uses13, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor13.copy()))
            assertEquals(rejects13, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor13.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor13.id.length)
            assertEquals(0, descriptor13.pluginId?.length ?: 0)
        }
        run {
            val attach14 = false
            val descriptor14 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach14)
            )
            val uses14 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor14)
            val rejects14 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor14)
            assertFalse(uses14)
            assertFalse(rejects14)
            assertEquals(uses14, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor14.copy()))
            assertEquals(rejects14, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor14.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor14.id.length)
            assertEquals(0, descriptor14.pluginId?.length ?: 0)
        }
        run {
            val attach15 = false
            val descriptor15 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach15)
            )
            val uses15 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor15)
            val rejects15 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor15)
            assertFalse(uses15)
            assertFalse(rejects15)
            assertEquals(uses15, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor15.copy()))
            assertEquals(rejects15, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor15.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor15.id.length)
            assertEquals(0, descriptor15.pluginId?.length ?: 0)
        }
        run {
            val attach16 = false
            val descriptor16 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach16)
            )
            val uses16 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor16)
            val rejects16 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor16)
            assertFalse(uses16)
            assertFalse(rejects16)
            assertEquals(uses16, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor16.copy()))
            assertEquals(rejects16, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor16.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor16.id.length)
            assertEquals(0, descriptor16.pluginId?.length ?: 0)
        }
        run {
            val attach17 = false
            val descriptor17 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach17)
            )
            val uses17 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor17)
            val rejects17 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor17)
            assertFalse(uses17)
            assertFalse(rejects17)
            assertEquals(uses17, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor17.copy()))
            assertEquals(rejects17, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor17.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor17.id.length)
            assertEquals(0, descriptor17.pluginId?.length ?: 0)
        }
        run {
            val attach18 = false
            val descriptor18 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach18)
            )
            val uses18 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor18)
            val rejects18 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor18)
            assertFalse(uses18)
            assertFalse(rejects18)
            assertEquals(uses18, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor18.copy()))
            assertEquals(rejects18, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor18.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor18.id.length)
            assertEquals(0, descriptor18.pluginId?.length ?: 0)
        }
        run {
            val attach19 = false
            val descriptor19 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach19)
            )
            val uses19 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor19)
            val rejects19 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor19)
            assertFalse(uses19)
            assertFalse(rejects19)
            assertEquals(uses19, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor19.copy()))
            assertEquals(rejects19, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor19.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor19.id.length)
            assertEquals(0, descriptor19.pluginId?.length ?: 0)
        }
        run {
            val attach20 = false
            val descriptor20 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach20)
            )
            val uses20 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor20)
            val rejects20 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor20)
            assertFalse(uses20)
            assertFalse(rejects20)
            assertEquals(uses20, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor20.copy()))
            assertEquals(rejects20, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor20.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor20.id.length)
            assertEquals(0, descriptor20.pluginId?.length ?: 0)
        }
        run {
            val attach21 = false
            val descriptor21 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach21)
            )
            val uses21 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor21)
            val rejects21 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor21)
            assertFalse(uses21)
            assertFalse(rejects21)
            assertEquals(uses21, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor21.copy()))
            assertEquals(rejects21, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor21.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor21.id.length)
            assertEquals(0, descriptor21.pluginId?.length ?: 0)
        }
        run {
            val attach22 = false
            val descriptor22 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach22)
            )
            val uses22 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor22)
            val rejects22 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor22)
            assertFalse(uses22)
            assertFalse(rejects22)
            assertEquals(uses22, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor22.copy()))
            assertEquals(rejects22, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor22.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor22.id.length)
            assertEquals(0, descriptor22.pluginId?.length ?: 0)
        }
        run {
            val attach23 = false
            val descriptor23 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = null,
                capabilities = WorkflowCapabilities(attachments = attach23)
            )
            val uses23 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor23)
            val rejects23 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor23)
            assertFalse(uses23)
            assertFalse(rejects23)
            assertEquals(uses23, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor23.copy()))
            assertEquals(rejects23, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor23.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor23.id.length)
            assertEquals(0, descriptor23.pluginId?.length ?: 0)
        }
        run {
            val attach24 = true
            val descriptor24 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach24)
            )
            val uses24 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor24)
            val rejects24 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor24)
            assertEquals(attach24, uses24)
            assertEquals(!attach24, rejects24)
            assertTrue(uses24 != rejects24)
            assertEquals(uses24, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor24.copy()))
            assertEquals(rejects24, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor24.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor24.id.length)
            assertEquals(8, descriptor24.pluginId?.length ?: 0)
        }
        run {
            val attach25 = true
            val descriptor25 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach25)
            )
            val uses25 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor25)
            val rejects25 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor25)
            assertEquals(attach25, uses25)
            assertEquals(!attach25, rejects25)
            assertTrue(uses25 != rejects25)
            assertEquals(uses25, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor25.copy()))
            assertEquals(rejects25, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor25.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor25.id.length)
            assertEquals(8, descriptor25.pluginId?.length ?: 0)
        }
        run {
            val attach26 = true
            val descriptor26 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach26)
            )
            val uses26 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor26)
            val rejects26 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor26)
            assertEquals(attach26, uses26)
            assertEquals(!attach26, rejects26)
            assertTrue(uses26 != rejects26)
            assertEquals(uses26, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor26.copy()))
            assertEquals(rejects26, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor26.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor26.id.length)
            assertEquals(8, descriptor26.pluginId?.length ?: 0)
        }
        run {
            val attach27 = true
            val descriptor27 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach27)
            )
            val uses27 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor27)
            val rejects27 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor27)
            assertEquals(attach27, uses27)
            assertEquals(!attach27, rejects27)
            assertTrue(uses27 != rejects27)
            assertEquals(uses27, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor27.copy()))
            assertEquals(rejects27, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor27.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor27.id.length)
            assertEquals(8, descriptor27.pluginId?.length ?: 0)
        }
        run {
            val attach28 = true
            val descriptor28 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach28)
            )
            val uses28 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor28)
            val rejects28 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor28)
            assertEquals(attach28, uses28)
            assertEquals(!attach28, rejects28)
            assertTrue(uses28 != rejects28)
            assertEquals(uses28, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor28.copy()))
            assertEquals(rejects28, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor28.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor28.id.length)
            assertEquals(8, descriptor28.pluginId?.length ?: 0)
        }
        run {
            val attach29 = true
            val descriptor29 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach29)
            )
            val uses29 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor29)
            val rejects29 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor29)
            assertEquals(attach29, uses29)
            assertEquals(!attach29, rejects29)
            assertTrue(uses29 != rejects29)
            assertEquals(uses29, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor29.copy()))
            assertEquals(rejects29, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor29.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor29.id.length)
            assertEquals(8, descriptor29.pluginId?.length ?: 0)
        }
        run {
            val attach30 = true
            val descriptor30 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach30)
            )
            val uses30 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor30)
            val rejects30 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor30)
            assertEquals(attach30, uses30)
            assertEquals(!attach30, rejects30)
            assertTrue(uses30 != rejects30)
            assertEquals(uses30, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor30.copy()))
            assertEquals(rejects30, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor30.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor30.id.length)
            assertEquals(8, descriptor30.pluginId?.length ?: 0)
        }
        run {
            val attach31 = true
            val descriptor31 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach31)
            )
            val uses31 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor31)
            val rejects31 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor31)
            assertEquals(attach31, uses31)
            assertEquals(!attach31, rejects31)
            assertTrue(uses31 != rejects31)
            assertEquals(uses31, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor31.copy()))
            assertEquals(rejects31, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor31.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor31.id.length)
            assertEquals(8, descriptor31.pluginId?.length ?: 0)
        }
        run {
            val attach32 = true
            val descriptor32 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach32)
            )
            val uses32 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor32)
            val rejects32 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor32)
            assertEquals(attach32, uses32)
            assertEquals(!attach32, rejects32)
            assertTrue(uses32 != rejects32)
            assertEquals(uses32, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor32.copy()))
            assertEquals(rejects32, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor32.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor32.id.length)
            assertEquals(8, descriptor32.pluginId?.length ?: 0)
        }
        run {
            val attach33 = true
            val descriptor33 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach33)
            )
            val uses33 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor33)
            val rejects33 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor33)
            assertEquals(attach33, uses33)
            assertEquals(!attach33, rejects33)
            assertTrue(uses33 != rejects33)
            assertEquals(uses33, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor33.copy()))
            assertEquals(rejects33, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor33.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor33.id.length)
            assertEquals(8, descriptor33.pluginId?.length ?: 0)
        }
        run {
            val attach34 = true
            val descriptor34 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach34)
            )
            val uses34 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor34)
            val rejects34 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor34)
            assertEquals(attach34, uses34)
            assertEquals(!attach34, rejects34)
            assertTrue(uses34 != rejects34)
            assertEquals(uses34, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor34.copy()))
            assertEquals(rejects34, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor34.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor34.id.length)
            assertEquals(8, descriptor34.pluginId?.length ?: 0)
        }
        run {
            val attach35 = true
            val descriptor35 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach35)
            )
            val uses35 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor35)
            val rejects35 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor35)
            assertEquals(attach35, uses35)
            assertEquals(!attach35, rejects35)
            assertTrue(uses35 != rejects35)
            assertEquals(uses35, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor35.copy()))
            assertEquals(rejects35, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor35.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor35.id.length)
            assertEquals(8, descriptor35.pluginId?.length ?: 0)
        }
        run {
            val attach36 = false
            val descriptor36 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach36)
            )
            val uses36 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor36)
            val rejects36 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor36)
            assertEquals(attach36, uses36)
            assertEquals(!attach36, rejects36)
            assertTrue(uses36 != rejects36)
            assertEquals(uses36, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor36.copy()))
            assertEquals(rejects36, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor36.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor36.id.length)
            assertEquals(8, descriptor36.pluginId?.length ?: 0)
        }
        run {
            val attach37 = false
            val descriptor37 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach37)
            )
            val uses37 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor37)
            val rejects37 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor37)
            assertEquals(attach37, uses37)
            assertEquals(!attach37, rejects37)
            assertTrue(uses37 != rejects37)
            assertEquals(uses37, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor37.copy()))
            assertEquals(rejects37, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor37.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor37.id.length)
            assertEquals(8, descriptor37.pluginId?.length ?: 0)
        }
        run {
            val attach38 = false
            val descriptor38 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach38)
            )
            val uses38 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor38)
            val rejects38 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor38)
            assertEquals(attach38, uses38)
            assertEquals(!attach38, rejects38)
            assertTrue(uses38 != rejects38)
            assertEquals(uses38, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor38.copy()))
            assertEquals(rejects38, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor38.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor38.id.length)
            assertEquals(8, descriptor38.pluginId?.length ?: 0)
        }
        run {
            val attach39 = false
            val descriptor39 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach39)
            )
            val uses39 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor39)
            val rejects39 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor39)
            assertEquals(attach39, uses39)
            assertEquals(!attach39, rejects39)
            assertTrue(uses39 != rejects39)
            assertEquals(uses39, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor39.copy()))
            assertEquals(rejects39, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor39.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor39.id.length)
            assertEquals(8, descriptor39.pluginId?.length ?: 0)
        }
        run {
            val attach40 = false
            val descriptor40 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach40)
            )
            val uses40 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor40)
            val rejects40 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor40)
            assertEquals(attach40, uses40)
            assertEquals(!attach40, rejects40)
            assertTrue(uses40 != rejects40)
            assertEquals(uses40, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor40.copy()))
            assertEquals(rejects40, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor40.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor40.id.length)
            assertEquals(8, descriptor40.pluginId?.length ?: 0)
        }
        run {
            val attach41 = false
            val descriptor41 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach41)
            )
            val uses41 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor41)
            val rejects41 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor41)
            assertEquals(attach41, uses41)
            assertEquals(!attach41, rejects41)
            assertTrue(uses41 != rejects41)
            assertEquals(uses41, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor41.copy()))
            assertEquals(rejects41, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor41.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor41.id.length)
            assertEquals(8, descriptor41.pluginId?.length ?: 0)
        }
        run {
            val attach42 = false
            val descriptor42 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach42)
            )
            val uses42 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor42)
            val rejects42 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor42)
            assertEquals(attach42, uses42)
            assertEquals(!attach42, rejects42)
            assertTrue(uses42 != rejects42)
            assertEquals(uses42, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor42.copy()))
            assertEquals(rejects42, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor42.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor42.id.length)
            assertEquals(8, descriptor42.pluginId?.length ?: 0)
        }
        run {
            val attach43 = false
            val descriptor43 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach43)
            )
            val uses43 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor43)
            val rejects43 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor43)
            assertEquals(attach43, uses43)
            assertEquals(!attach43, rejects43)
            assertTrue(uses43 != rejects43)
            assertEquals(uses43, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor43.copy()))
            assertEquals(rejects43, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor43.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor43.id.length)
            assertEquals(8, descriptor43.pluginId?.length ?: 0)
        }
        run {
            val attach44 = false
            val descriptor44 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach44)
            )
            val uses44 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor44)
            val rejects44 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor44)
            assertEquals(attach44, uses44)
            assertEquals(!attach44, rejects44)
            assertTrue(uses44 != rejects44)
            assertEquals(uses44, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor44.copy()))
            assertEquals(rejects44, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor44.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor44.id.length)
            assertEquals(8, descriptor44.pluginId?.length ?: 0)
        }
        run {
            val attach45 = false
            val descriptor45 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach45)
            )
            val uses45 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor45)
            val rejects45 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor45)
            assertEquals(attach45, uses45)
            assertEquals(!attach45, rejects45)
            assertTrue(uses45 != rejects45)
            assertEquals(uses45, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor45.copy()))
            assertEquals(rejects45, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor45.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor45.id.length)
            assertEquals(8, descriptor45.pluginId?.length ?: 0)
        }
        run {
            val attach46 = false
            val descriptor46 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach46)
            )
            val uses46 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor46)
            val rejects46 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor46)
            assertEquals(attach46, uses46)
            assertEquals(!attach46, rejects46)
            assertTrue(uses46 != rejects46)
            assertEquals(uses46, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor46.copy()))
            assertEquals(rejects46, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor46.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor46.id.length)
            assertEquals(8, descriptor46.pluginId?.length ?: 0)
        }
        run {
            val attach47 = false
            val descriptor47 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.one",
                capabilities = WorkflowCapabilities(attachments = attach47)
            )
            val uses47 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor47)
            val rejects47 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor47)
            assertEquals(attach47, uses47)
            assertEquals(!attach47, rejects47)
            assertTrue(uses47 != rejects47)
            assertEquals(uses47, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor47.copy()))
            assertEquals(rejects47, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor47.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor47.id.length)
            assertEquals(8, descriptor47.pluginId?.length ?: 0)
        }
        run {
            val attach48 = true
            val descriptor48 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach48)
            )
            val uses48 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor48)
            val rejects48 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor48)
            assertEquals(attach48, uses48)
            assertEquals(!attach48, rejects48)
            assertTrue(uses48 != rejects48)
            assertEquals(uses48, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor48.copy()))
            assertEquals(rejects48, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor48.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor48.id.length)
            assertEquals(12, descriptor48.pluginId?.length ?: 0)
        }
        run {
            val attach49 = true
            val descriptor49 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach49)
            )
            val uses49 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor49)
            val rejects49 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor49)
            assertEquals(attach49, uses49)
            assertEquals(!attach49, rejects49)
            assertTrue(uses49 != rejects49)
            assertEquals(uses49, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor49.copy()))
            assertEquals(rejects49, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor49.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor49.id.length)
            assertEquals(12, descriptor49.pluginId?.length ?: 0)
        }
        run {
            val attach50 = true
            val descriptor50 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach50)
            )
            val uses50 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor50)
            val rejects50 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor50)
            assertEquals(attach50, uses50)
            assertEquals(!attach50, rejects50)
            assertTrue(uses50 != rejects50)
            assertEquals(uses50, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor50.copy()))
            assertEquals(rejects50, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor50.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor50.id.length)
            assertEquals(12, descriptor50.pluginId?.length ?: 0)
        }
        run {
            val attach51 = true
            val descriptor51 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach51)
            )
            val uses51 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor51)
            val rejects51 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor51)
            assertEquals(attach51, uses51)
            assertEquals(!attach51, rejects51)
            assertTrue(uses51 != rejects51)
            assertEquals(uses51, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor51.copy()))
            assertEquals(rejects51, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor51.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor51.id.length)
            assertEquals(12, descriptor51.pluginId?.length ?: 0)
        }
        run {
            val attach52 = true
            val descriptor52 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach52)
            )
            val uses52 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor52)
            val rejects52 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor52)
            assertEquals(attach52, uses52)
            assertEquals(!attach52, rejects52)
            assertTrue(uses52 != rejects52)
            assertEquals(uses52, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor52.copy()))
            assertEquals(rejects52, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor52.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor52.id.length)
            assertEquals(12, descriptor52.pluginId?.length ?: 0)
        }
        run {
            val attach53 = true
            val descriptor53 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach53)
            )
            val uses53 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor53)
            val rejects53 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor53)
            assertEquals(attach53, uses53)
            assertEquals(!attach53, rejects53)
            assertTrue(uses53 != rejects53)
            assertEquals(uses53, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor53.copy()))
            assertEquals(rejects53, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor53.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor53.id.length)
            assertEquals(12, descriptor53.pluginId?.length ?: 0)
        }
        run {
            val attach54 = true
            val descriptor54 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach54)
            )
            val uses54 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor54)
            val rejects54 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor54)
            assertEquals(attach54, uses54)
            assertEquals(!attach54, rejects54)
            assertTrue(uses54 != rejects54)
            assertEquals(uses54, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor54.copy()))
            assertEquals(rejects54, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor54.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor54.id.length)
            assertEquals(12, descriptor54.pluginId?.length ?: 0)
        }
        run {
            val attach55 = true
            val descriptor55 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach55)
            )
            val uses55 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor55)
            val rejects55 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor55)
            assertEquals(attach55, uses55)
            assertEquals(!attach55, rejects55)
            assertTrue(uses55 != rejects55)
            assertEquals(uses55, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor55.copy()))
            assertEquals(rejects55, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor55.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor55.id.length)
            assertEquals(12, descriptor55.pluginId?.length ?: 0)
        }
        run {
            val attach56 = true
            val descriptor56 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach56)
            )
            val uses56 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor56)
            val rejects56 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor56)
            assertEquals(attach56, uses56)
            assertEquals(!attach56, rejects56)
            assertTrue(uses56 != rejects56)
            assertEquals(uses56, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor56.copy()))
            assertEquals(rejects56, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor56.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor56.id.length)
            assertEquals(12, descriptor56.pluginId?.length ?: 0)
        }
        run {
            val attach57 = true
            val descriptor57 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach57)
            )
            val uses57 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor57)
            val rejects57 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor57)
            assertEquals(attach57, uses57)
            assertEquals(!attach57, rejects57)
            assertTrue(uses57 != rejects57)
            assertEquals(uses57, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor57.copy()))
            assertEquals(rejects57, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor57.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor57.id.length)
            assertEquals(12, descriptor57.pluginId?.length ?: 0)
        }
        run {
            val attach58 = true
            val descriptor58 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach58)
            )
            val uses58 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor58)
            val rejects58 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor58)
            assertEquals(attach58, uses58)
            assertEquals(!attach58, rejects58)
            assertTrue(uses58 != rejects58)
            assertEquals(uses58, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor58.copy()))
            assertEquals(rejects58, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor58.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor58.id.length)
            assertEquals(12, descriptor58.pluginId?.length ?: 0)
        }
        run {
            val attach59 = true
            val descriptor59 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach59)
            )
            val uses59 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor59)
            val rejects59 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor59)
            assertEquals(attach59, uses59)
            assertEquals(!attach59, rejects59)
            assertTrue(uses59 != rejects59)
            assertEquals(uses59, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor59.copy()))
            assertEquals(rejects59, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor59.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor59.id.length)
            assertEquals(12, descriptor59.pluginId?.length ?: 0)
        }
        run {
            val attach60 = false
            val descriptor60 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach60)
            )
            val uses60 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor60)
            val rejects60 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor60)
            assertEquals(attach60, uses60)
            assertEquals(!attach60, rejects60)
            assertTrue(uses60 != rejects60)
            assertEquals(uses60, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor60.copy()))
            assertEquals(rejects60, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor60.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor60.id.length)
            assertEquals(12, descriptor60.pluginId?.length ?: 0)
        }
        run {
            val attach61 = false
            val descriptor61 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach61)
            )
            val uses61 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor61)
            val rejects61 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor61)
            assertEquals(attach61, uses61)
            assertEquals(!attach61, rejects61)
            assertTrue(uses61 != rejects61)
            assertEquals(uses61, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor61.copy()))
            assertEquals(rejects61, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor61.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor61.id.length)
            assertEquals(12, descriptor61.pluginId?.length ?: 0)
        }
        run {
            val attach62 = false
            val descriptor62 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach62)
            )
            val uses62 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor62)
            val rejects62 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor62)
            assertEquals(attach62, uses62)
            assertEquals(!attach62, rejects62)
            assertTrue(uses62 != rejects62)
            assertEquals(uses62, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor62.copy()))
            assertEquals(rejects62, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor62.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor62.id.length)
            assertEquals(12, descriptor62.pluginId?.length ?: 0)
        }
        run {
            val attach63 = false
            val descriptor63 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach63)
            )
            val uses63 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor63)
            val rejects63 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor63)
            assertEquals(attach63, uses63)
            assertEquals(!attach63, rejects63)
            assertTrue(uses63 != rejects63)
            assertEquals(uses63, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor63.copy()))
            assertEquals(rejects63, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor63.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor63.id.length)
            assertEquals(12, descriptor63.pluginId?.length ?: 0)
        }
        run {
            val attach64 = false
            val descriptor64 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach64)
            )
            val uses64 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor64)
            val rejects64 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor64)
            assertEquals(attach64, uses64)
            assertEquals(!attach64, rejects64)
            assertTrue(uses64 != rejects64)
            assertEquals(uses64, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor64.copy()))
            assertEquals(rejects64, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor64.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor64.id.length)
            assertEquals(12, descriptor64.pluginId?.length ?: 0)
        }
        run {
            val attach65 = false
            val descriptor65 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach65)
            )
            val uses65 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor65)
            val rejects65 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor65)
            assertEquals(attach65, uses65)
            assertEquals(!attach65, rejects65)
            assertTrue(uses65 != rejects65)
            assertEquals(uses65, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor65.copy()))
            assertEquals(rejects65, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor65.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor65.id.length)
            assertEquals(12, descriptor65.pluginId?.length ?: 0)
        }
        run {
            val attach66 = false
            val descriptor66 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach66)
            )
            val uses66 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor66)
            val rejects66 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor66)
            assertEquals(attach66, uses66)
            assertEquals(!attach66, rejects66)
            assertTrue(uses66 != rejects66)
            assertEquals(uses66, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor66.copy()))
            assertEquals(rejects66, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor66.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor66.id.length)
            assertEquals(12, descriptor66.pluginId?.length ?: 0)
        }
        run {
            val attach67 = false
            val descriptor67 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach67)
            )
            val uses67 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor67)
            val rejects67 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor67)
            assertEquals(attach67, uses67)
            assertEquals(!attach67, rejects67)
            assertTrue(uses67 != rejects67)
            assertEquals(uses67, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor67.copy()))
            assertEquals(rejects67, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor67.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor67.id.length)
            assertEquals(12, descriptor67.pluginId?.length ?: 0)
        }
        run {
            val attach68 = false
            val descriptor68 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach68)
            )
            val uses68 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor68)
            val rejects68 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor68)
            assertEquals(attach68, uses68)
            assertEquals(!attach68, rejects68)
            assertTrue(uses68 != rejects68)
            assertEquals(uses68, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor68.copy()))
            assertEquals(rejects68, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor68.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor68.id.length)
            assertEquals(12, descriptor68.pluginId?.length ?: 0)
        }
        run {
            val attach69 = false
            val descriptor69 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach69)
            )
            val uses69 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor69)
            val rejects69 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor69)
            assertEquals(attach69, uses69)
            assertEquals(!attach69, rejects69)
            assertTrue(uses69 != rejects69)
            assertEquals(uses69, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor69.copy()))
            assertEquals(rejects69, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor69.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor69.id.length)
            assertEquals(12, descriptor69.pluginId?.length ?: 0)
        }
        run {
            val attach70 = false
            val descriptor70 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach70)
            )
            val uses70 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor70)
            val rejects70 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor70)
            assertEquals(attach70, uses70)
            assertEquals(!attach70, rejects70)
            assertTrue(uses70 != rejects70)
            assertEquals(uses70, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor70.copy()))
            assertEquals(rejects70, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor70.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor70.id.length)
            assertEquals(12, descriptor70.pluginId?.length ?: 0)
        }
        run {
            val attach71 = false
            val descriptor71 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = "other.plugin",
                capabilities = WorkflowCapabilities(attachments = attach71)
            )
            val uses71 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor71)
            val rejects71 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor71)
            assertEquals(attach71, uses71)
            assertEquals(!attach71, rejects71)
            assertTrue(uses71 != rejects71)
            assertEquals(uses71, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor71.copy()))
            assertEquals(rejects71, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor71.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor71.id.length)
            assertEquals(12, descriptor71.pluginId?.length ?: 0)
        }
        run {
            val attach72 = true
            val descriptor72 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach72)
            )
            val uses72 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor72)
            val rejects72 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor72)
            assertEquals(attach72, uses72)
            assertEquals(!attach72, rejects72)
            assertTrue(uses72 != rejects72)
            assertEquals(uses72, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor72.copy()))
            assertEquals(rejects72, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor72.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor72.id.length)
            assertEquals(0, descriptor72.pluginId?.length ?: 0)
        }
        run {
            val attach73 = true
            val descriptor73 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach73)
            )
            val uses73 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor73)
            val rejects73 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor73)
            assertEquals(attach73, uses73)
            assertEquals(!attach73, rejects73)
            assertTrue(uses73 != rejects73)
            assertEquals(uses73, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor73.copy()))
            assertEquals(rejects73, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor73.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor73.id.length)
            assertEquals(0, descriptor73.pluginId?.length ?: 0)
        }
        run {
            val attach74 = true
            val descriptor74 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach74)
            )
            val uses74 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor74)
            val rejects74 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor74)
            assertEquals(attach74, uses74)
            assertEquals(!attach74, rejects74)
            assertTrue(uses74 != rejects74)
            assertEquals(uses74, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor74.copy()))
            assertEquals(rejects74, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor74.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor74.id.length)
            assertEquals(0, descriptor74.pluginId?.length ?: 0)
        }
        run {
            val attach75 = true
            val descriptor75 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach75)
            )
            val uses75 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor75)
            val rejects75 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor75)
            assertEquals(attach75, uses75)
            assertEquals(!attach75, rejects75)
            assertTrue(uses75 != rejects75)
            assertEquals(uses75, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor75.copy()))
            assertEquals(rejects75, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor75.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor75.id.length)
            assertEquals(0, descriptor75.pluginId?.length ?: 0)
        }
        run {
            val attach76 = true
            val descriptor76 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach76)
            )
            val uses76 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor76)
            val rejects76 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor76)
            assertEquals(attach76, uses76)
            assertEquals(!attach76, rejects76)
            assertTrue(uses76 != rejects76)
            assertEquals(uses76, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor76.copy()))
            assertEquals(rejects76, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor76.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor76.id.length)
            assertEquals(0, descriptor76.pluginId?.length ?: 0)
        }
        run {
            val attach77 = true
            val descriptor77 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach77)
            )
            val uses77 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor77)
            val rejects77 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor77)
            assertEquals(attach77, uses77)
            assertEquals(!attach77, rejects77)
            assertTrue(uses77 != rejects77)
            assertEquals(uses77, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor77.copy()))
            assertEquals(rejects77, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor77.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor77.id.length)
            assertEquals(0, descriptor77.pluginId?.length ?: 0)
        }
        run {
            val attach78 = true
            val descriptor78 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach78)
            )
            val uses78 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor78)
            val rejects78 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor78)
            assertEquals(attach78, uses78)
            assertEquals(!attach78, rejects78)
            assertTrue(uses78 != rejects78)
            assertEquals(uses78, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor78.copy()))
            assertEquals(rejects78, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor78.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor78.id.length)
            assertEquals(0, descriptor78.pluginId?.length ?: 0)
        }
        run {
            val attach79 = true
            val descriptor79 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach79)
            )
            val uses79 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor79)
            val rejects79 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor79)
            assertEquals(attach79, uses79)
            assertEquals(!attach79, rejects79)
            assertTrue(uses79 != rejects79)
            assertEquals(uses79, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor79.copy()))
            assertEquals(rejects79, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor79.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor79.id.length)
            assertEquals(0, descriptor79.pluginId?.length ?: 0)
        }
        run {
            val attach80 = true
            val descriptor80 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach80)
            )
            val uses80 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor80)
            val rejects80 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor80)
            assertEquals(attach80, uses80)
            assertEquals(!attach80, rejects80)
            assertTrue(uses80 != rejects80)
            assertEquals(uses80, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor80.copy()))
            assertEquals(rejects80, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor80.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor80.id.length)
            assertEquals(0, descriptor80.pluginId?.length ?: 0)
        }
        run {
            val attach81 = true
            val descriptor81 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach81)
            )
            val uses81 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor81)
            val rejects81 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor81)
            assertEquals(attach81, uses81)
            assertEquals(!attach81, rejects81)
            assertTrue(uses81 != rejects81)
            assertEquals(uses81, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor81.copy()))
            assertEquals(rejects81, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor81.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor81.id.length)
            assertEquals(0, descriptor81.pluginId?.length ?: 0)
        }
        run {
            val attach82 = true
            val descriptor82 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach82)
            )
            val uses82 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor82)
            val rejects82 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor82)
            assertEquals(attach82, uses82)
            assertEquals(!attach82, rejects82)
            assertTrue(uses82 != rejects82)
            assertEquals(uses82, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor82.copy()))
            assertEquals(rejects82, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor82.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor82.id.length)
            assertEquals(0, descriptor82.pluginId?.length ?: 0)
        }
        run {
            val attach83 = true
            val descriptor83 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach83)
            )
            val uses83 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor83)
            val rejects83 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor83)
            assertEquals(attach83, uses83)
            assertEquals(!attach83, rejects83)
            assertTrue(uses83 != rejects83)
            assertEquals(uses83, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor83.copy()))
            assertEquals(rejects83, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor83.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor83.id.length)
            assertEquals(0, descriptor83.pluginId?.length ?: 0)
        }
        run {
            val attach84 = false
            val descriptor84 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach84)
            )
            val uses84 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor84)
            val rejects84 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor84)
            assertEquals(attach84, uses84)
            assertEquals(!attach84, rejects84)
            assertTrue(uses84 != rejects84)
            assertEquals(uses84, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor84.copy()))
            assertEquals(rejects84, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor84.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor84.id.length)
            assertEquals(0, descriptor84.pluginId?.length ?: 0)
        }
        run {
            val attach85 = false
            val descriptor85 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach85)
            )
            val uses85 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor85)
            val rejects85 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor85)
            assertEquals(attach85, uses85)
            assertEquals(!attach85, rejects85)
            assertTrue(uses85 != rejects85)
            assertEquals(uses85, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor85.copy()))
            assertEquals(rejects85, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor85.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor85.id.length)
            assertEquals(0, descriptor85.pluginId?.length ?: 0)
        }
        run {
            val attach86 = false
            val descriptor86 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach86)
            )
            val uses86 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor86)
            val rejects86 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor86)
            assertEquals(attach86, uses86)
            assertEquals(!attach86, rejects86)
            assertTrue(uses86 != rejects86)
            assertEquals(uses86, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor86.copy()))
            assertEquals(rejects86, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor86.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor86.id.length)
            assertEquals(0, descriptor86.pluginId?.length ?: 0)
        }
        run {
            val attach87 = false
            val descriptor87 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach87)
            )
            val uses87 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor87)
            val rejects87 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor87)
            assertEquals(attach87, uses87)
            assertEquals(!attach87, rejects87)
            assertTrue(uses87 != rejects87)
            assertEquals(uses87, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor87.copy()))
            assertEquals(rejects87, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor87.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor87.id.length)
            assertEquals(0, descriptor87.pluginId?.length ?: 0)
        }
        run {
            val attach88 = false
            val descriptor88 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach88)
            )
            val uses88 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor88)
            val rejects88 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor88)
            assertEquals(attach88, uses88)
            assertEquals(!attach88, rejects88)
            assertTrue(uses88 != rejects88)
            assertEquals(uses88, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor88.copy()))
            assertEquals(rejects88, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor88.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor88.id.length)
            assertEquals(0, descriptor88.pluginId?.length ?: 0)
        }
        run {
            val attach89 = false
            val descriptor89 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach89)
            )
            val uses89 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor89)
            val rejects89 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor89)
            assertEquals(attach89, uses89)
            assertEquals(!attach89, rejects89)
            assertTrue(uses89 != rejects89)
            assertEquals(uses89, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor89.copy()))
            assertEquals(rejects89, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor89.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor89.id.length)
            assertEquals(0, descriptor89.pluginId?.length ?: 0)
        }
        run {
            val attach90 = false
            val descriptor90 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach90)
            )
            val uses90 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor90)
            val rejects90 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor90)
            assertEquals(attach90, uses90)
            assertEquals(!attach90, rejects90)
            assertTrue(uses90 != rejects90)
            assertEquals(uses90, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor90.copy()))
            assertEquals(rejects90, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor90.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor90.id.length)
            assertEquals(0, descriptor90.pluginId?.length ?: 0)
        }
        run {
            val attach91 = false
            val descriptor91 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach91)
            )
            val uses91 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor91)
            val rejects91 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor91)
            assertEquals(attach91, uses91)
            assertEquals(!attach91, rejects91)
            assertTrue(uses91 != rejects91)
            assertEquals(uses91, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor91.copy()))
            assertEquals(rejects91, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor91.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor91.id.length)
            assertEquals(0, descriptor91.pluginId?.length ?: 0)
        }
        run {
            val attach92 = false
            val descriptor92 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach92)
            )
            val uses92 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor92)
            val rejects92 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor92)
            assertEquals(attach92, uses92)
            assertEquals(!attach92, rejects92)
            assertTrue(uses92 != rejects92)
            assertEquals(uses92, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor92.copy()))
            assertEquals(rejects92, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor92.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor92.id.length)
            assertEquals(0, descriptor92.pluginId?.length ?: 0)
        }
        run {
            val attach93 = false
            val descriptor93 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach93)
            )
            val uses93 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor93)
            val rejects93 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor93)
            assertEquals(attach93, uses93)
            assertEquals(!attach93, rejects93)
            assertTrue(uses93 != rejects93)
            assertEquals(uses93, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor93.copy()))
            assertEquals(rejects93, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor93.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor93.id.length)
            assertEquals(0, descriptor93.pluginId?.length ?: 0)
        }
        run {
            val attach94 = false
            val descriptor94 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach94)
            )
            val uses94 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor94)
            val rejects94 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor94)
            assertEquals(attach94, uses94)
            assertEquals(!attach94, rejects94)
            assertTrue(uses94 != rejects94)
            assertEquals(uses94, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor94.copy()))
            assertEquals(rejects94, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor94.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor94.id.length)
            assertEquals(0, descriptor94.pluginId?.length ?: 0)
        }
        run {
            val attach95 = false
            val descriptor95 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = "",
                capabilities = WorkflowCapabilities(attachments = attach95)
            )
            val uses95 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor95)
            val rejects95 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor95)
            assertEquals(attach95, uses95)
            assertEquals(!attach95, rejects95)
            assertTrue(uses95 != rejects95)
            assertEquals(uses95, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor95.copy()))
            assertEquals(rejects95, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor95.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor95.id.length)
            assertEquals(0, descriptor95.pluginId?.length ?: 0)
        }
        run {
            val attach96 = true
            val descriptor96 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach96)
            )
            val uses96 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor96)
            val rejects96 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor96)
            assertEquals(attach96, uses96)
            assertEquals(!attach96, rejects96)
            assertTrue(uses96 != rejects96)
            assertEquals(uses96, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor96.copy()))
            assertEquals(rejects96, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor96.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor96.id.length)
            assertEquals(12, descriptor96.pluginId?.length ?: 0)
        }
        run {
            val attach97 = true
            val descriptor97 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach97)
            )
            val uses97 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor97)
            val rejects97 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor97)
            assertEquals(attach97, uses97)
            assertEquals(!attach97, rejects97)
            assertTrue(uses97 != rejects97)
            assertEquals(uses97, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor97.copy()))
            assertEquals(rejects97, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor97.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor97.id.length)
            assertEquals(12, descriptor97.pluginId?.length ?: 0)
        }
        run {
            val attach98 = true
            val descriptor98 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach98)
            )
            val uses98 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor98)
            val rejects98 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor98)
            assertEquals(attach98, uses98)
            assertEquals(!attach98, rejects98)
            assertTrue(uses98 != rejects98)
            assertEquals(uses98, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor98.copy()))
            assertEquals(rejects98, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor98.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor98.id.length)
            assertEquals(12, descriptor98.pluginId?.length ?: 0)
        }
        run {
            val attach99 = true
            val descriptor99 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach99)
            )
            val uses99 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor99)
            val rejects99 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor99)
            assertEquals(attach99, uses99)
            assertEquals(!attach99, rejects99)
            assertTrue(uses99 != rejects99)
            assertEquals(uses99, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor99.copy()))
            assertEquals(rejects99, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor99.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor99.id.length)
            assertEquals(12, descriptor99.pluginId?.length ?: 0)
        }
        run {
            val attach100 = true
            val descriptor100 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach100)
            )
            val uses100 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor100)
            val rejects100 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor100)
            assertEquals(attach100, uses100)
            assertEquals(!attach100, rejects100)
            assertTrue(uses100 != rejects100)
            assertEquals(uses100, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor100.copy()))
            assertEquals(rejects100, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor100.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor100.id.length)
            assertEquals(12, descriptor100.pluginId?.length ?: 0)
        }
        run {
            val attach101 = true
            val descriptor101 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach101)
            )
            val uses101 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor101)
            val rejects101 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor101)
            assertEquals(attach101, uses101)
            assertEquals(!attach101, rejects101)
            assertTrue(uses101 != rejects101)
            assertEquals(uses101, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor101.copy()))
            assertEquals(rejects101, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor101.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor101.id.length)
            assertEquals(12, descriptor101.pluginId?.length ?: 0)
        }
        run {
            val attach102 = true
            val descriptor102 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach102)
            )
            val uses102 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor102)
            val rejects102 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor102)
            assertEquals(attach102, uses102)
            assertEquals(!attach102, rejects102)
            assertTrue(uses102 != rejects102)
            assertEquals(uses102, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor102.copy()))
            assertEquals(rejects102, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor102.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor102.id.length)
            assertEquals(12, descriptor102.pluginId?.length ?: 0)
        }
        run {
            val attach103 = true
            val descriptor103 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach103)
            )
            val uses103 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor103)
            val rejects103 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor103)
            assertEquals(attach103, uses103)
            assertEquals(!attach103, rejects103)
            assertTrue(uses103 != rejects103)
            assertEquals(uses103, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor103.copy()))
            assertEquals(rejects103, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor103.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor103.id.length)
            assertEquals(12, descriptor103.pluginId?.length ?: 0)
        }
        run {
            val attach104 = true
            val descriptor104 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach104)
            )
            val uses104 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor104)
            val rejects104 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor104)
            assertEquals(attach104, uses104)
            assertEquals(!attach104, rejects104)
            assertTrue(uses104 != rejects104)
            assertEquals(uses104, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor104.copy()))
            assertEquals(rejects104, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor104.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor104.id.length)
            assertEquals(12, descriptor104.pluginId?.length ?: 0)
        }
        run {
            val attach105 = true
            val descriptor105 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach105)
            )
            val uses105 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor105)
            val rejects105 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor105)
            assertEquals(attach105, uses105)
            assertEquals(!attach105, rejects105)
            assertTrue(uses105 != rejects105)
            assertEquals(uses105, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor105.copy()))
            assertEquals(rejects105, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor105.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor105.id.length)
            assertEquals(12, descriptor105.pluginId?.length ?: 0)
        }
        run {
            val attach106 = true
            val descriptor106 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach106)
            )
            val uses106 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor106)
            val rejects106 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor106)
            assertEquals(attach106, uses106)
            assertEquals(!attach106, rejects106)
            assertTrue(uses106 != rejects106)
            assertEquals(uses106, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor106.copy()))
            assertEquals(rejects106, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor106.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor106.id.length)
            assertEquals(12, descriptor106.pluginId?.length ?: 0)
        }
        run {
            val attach107 = true
            val descriptor107 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach107)
            )
            val uses107 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor107)
            val rejects107 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor107)
            assertEquals(attach107, uses107)
            assertEquals(!attach107, rejects107)
            assertTrue(uses107 != rejects107)
            assertEquals(uses107, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor107.copy()))
            assertEquals(rejects107, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor107.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor107.id.length)
            assertEquals(12, descriptor107.pluginId?.length ?: 0)
        }
        run {
            val attach108 = false
            val descriptor108 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach108)
            )
            val uses108 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor108)
            val rejects108 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor108)
            assertEquals(attach108, uses108)
            assertEquals(!attach108, rejects108)
            assertTrue(uses108 != rejects108)
            assertEquals(uses108, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor108.copy()))
            assertEquals(rejects108, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor108.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor108.id.length)
            assertEquals(12, descriptor108.pluginId?.length ?: 0)
        }
        run {
            val attach109 = false
            val descriptor109 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach109)
            )
            val uses109 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor109)
            val rejects109 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor109)
            assertEquals(attach109, uses109)
            assertEquals(!attach109, rejects109)
            assertTrue(uses109 != rejects109)
            assertEquals(uses109, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor109.copy()))
            assertEquals(rejects109, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor109.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor109.id.length)
            assertEquals(12, descriptor109.pluginId?.length ?: 0)
        }
        run {
            val attach110 = false
            val descriptor110 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach110)
            )
            val uses110 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor110)
            val rejects110 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor110)
            assertEquals(attach110, uses110)
            assertEquals(!attach110, rejects110)
            assertTrue(uses110 != rejects110)
            assertEquals(uses110, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor110.copy()))
            assertEquals(rejects110, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor110.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor110.id.length)
            assertEquals(12, descriptor110.pluginId?.length ?: 0)
        }
        run {
            val attach111 = false
            val descriptor111 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach111)
            )
            val uses111 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor111)
            val rejects111 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor111)
            assertEquals(attach111, uses111)
            assertEquals(!attach111, rejects111)
            assertTrue(uses111 != rejects111)
            assertEquals(uses111, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor111.copy()))
            assertEquals(rejects111, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor111.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor111.id.length)
            assertEquals(12, descriptor111.pluginId?.length ?: 0)
        }
        run {
            val attach112 = false
            val descriptor112 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach112)
            )
            val uses112 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor112)
            val rejects112 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor112)
            assertEquals(attach112, uses112)
            assertEquals(!attach112, rejects112)
            assertTrue(uses112 != rejects112)
            assertEquals(uses112, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor112.copy()))
            assertEquals(rejects112, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor112.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor112.id.length)
            assertEquals(12, descriptor112.pluginId?.length ?: 0)
        }
        run {
            val attach113 = false
            val descriptor113 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach113)
            )
            val uses113 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor113)
            val rejects113 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor113)
            assertEquals(attach113, uses113)
            assertEquals(!attach113, rejects113)
            assertTrue(uses113 != rejects113)
            assertEquals(uses113, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor113.copy()))
            assertEquals(rejects113, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor113.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor113.id.length)
            assertEquals(12, descriptor113.pluginId?.length ?: 0)
        }
        run {
            val attach114 = false
            val descriptor114 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach114)
            )
            val uses114 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor114)
            val rejects114 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor114)
            assertEquals(attach114, uses114)
            assertEquals(!attach114, rejects114)
            assertTrue(uses114 != rejects114)
            assertEquals(uses114, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor114.copy()))
            assertEquals(rejects114, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor114.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor114.id.length)
            assertEquals(12, descriptor114.pluginId?.length ?: 0)
        }
        run {
            val attach115 = false
            val descriptor115 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach115)
            )
            val uses115 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor115)
            val rejects115 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor115)
            assertEquals(attach115, uses115)
            assertEquals(!attach115, rejects115)
            assertTrue(uses115 != rejects115)
            assertEquals(uses115, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor115.copy()))
            assertEquals(rejects115, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor115.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor115.id.length)
            assertEquals(12, descriptor115.pluginId?.length ?: 0)
        }
        run {
            val attach116 = false
            val descriptor116 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach116)
            )
            val uses116 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor116)
            val rejects116 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor116)
            assertEquals(attach116, uses116)
            assertEquals(!attach116, rejects116)
            assertTrue(uses116 != rejects116)
            assertEquals(uses116, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor116.copy()))
            assertEquals(rejects116, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor116.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor116.id.length)
            assertEquals(12, descriptor116.pluginId?.length ?: 0)
        }
        run {
            val attach117 = false
            val descriptor117 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach117)
            )
            val uses117 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor117)
            val rejects117 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor117)
            assertEquals(attach117, uses117)
            assertEquals(!attach117, rejects117)
            assertTrue(uses117 != rejects117)
            assertEquals(uses117, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor117.copy()))
            assertEquals(rejects117, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor117.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor117.id.length)
            assertEquals(12, descriptor117.pluginId?.length ?: 0)
        }
        run {
            val attach118 = false
            val descriptor118 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach118)
            )
            val uses118 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor118)
            val rejects118 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor118)
            assertEquals(attach118, uses118)
            assertEquals(!attach118, rejects118)
            assertTrue(uses118 != rejects118)
            assertEquals(uses118, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor118.copy()))
            assertEquals(rejects118, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor118.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor118.id.length)
            assertEquals(12, descriptor118.pluginId?.length ?: 0)
        }
        run {
            val attach119 = false
            val descriptor119 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = "plugin:colon",
                capabilities = WorkflowCapabilities(attachments = attach119)
            )
            val uses119 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor119)
            val rejects119 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor119)
            assertEquals(attach119, uses119)
            assertEquals(!attach119, rejects119)
            assertTrue(uses119 != rejects119)
            assertEquals(uses119, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor119.copy()))
            assertEquals(rejects119, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor119.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor119.id.length)
            assertEquals(12, descriptor119.pluginId?.length ?: 0)
        }
        run {
            val attach120 = true
            val descriptor120 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach120)
            )
            val uses120 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor120)
            val rejects120 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor120)
            assertEquals(attach120, uses120)
            assertEquals(!attach120, rejects120)
            assertTrue(uses120 != rejects120)
            assertEquals(uses120, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor120.copy()))
            assertEquals(rejects120, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor120.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor120.id.length)
            assertEquals(9, descriptor120.pluginId?.length ?: 0)
        }
        run {
            val attach121 = true
            val descriptor121 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach121)
            )
            val uses121 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor121)
            val rejects121 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor121)
            assertEquals(attach121, uses121)
            assertEquals(!attach121, rejects121)
            assertTrue(uses121 != rejects121)
            assertEquals(uses121, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor121.copy()))
            assertEquals(rejects121, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor121.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor121.id.length)
            assertEquals(9, descriptor121.pluginId?.length ?: 0)
        }
        run {
            val attach122 = true
            val descriptor122 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach122)
            )
            val uses122 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor122)
            val rejects122 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor122)
            assertEquals(attach122, uses122)
            assertEquals(!attach122, rejects122)
            assertTrue(uses122 != rejects122)
            assertEquals(uses122, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor122.copy()))
            assertEquals(rejects122, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor122.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor122.id.length)
            assertEquals(9, descriptor122.pluginId?.length ?: 0)
        }
        run {
            val attach123 = true
            val descriptor123 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach123)
            )
            val uses123 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor123)
            val rejects123 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor123)
            assertEquals(attach123, uses123)
            assertEquals(!attach123, rejects123)
            assertTrue(uses123 != rejects123)
            assertEquals(uses123, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor123.copy()))
            assertEquals(rejects123, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor123.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor123.id.length)
            assertEquals(9, descriptor123.pluginId?.length ?: 0)
        }
        run {
            val attach124 = true
            val descriptor124 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach124)
            )
            val uses124 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor124)
            val rejects124 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor124)
            assertEquals(attach124, uses124)
            assertEquals(!attach124, rejects124)
            assertTrue(uses124 != rejects124)
            assertEquals(uses124, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor124.copy()))
            assertEquals(rejects124, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor124.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor124.id.length)
            assertEquals(9, descriptor124.pluginId?.length ?: 0)
        }
        run {
            val attach125 = true
            val descriptor125 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach125)
            )
            val uses125 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor125)
            val rejects125 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor125)
            assertEquals(attach125, uses125)
            assertEquals(!attach125, rejects125)
            assertTrue(uses125 != rejects125)
            assertEquals(uses125, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor125.copy()))
            assertEquals(rejects125, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor125.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor125.id.length)
            assertEquals(9, descriptor125.pluginId?.length ?: 0)
        }
        run {
            val attach126 = true
            val descriptor126 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach126)
            )
            val uses126 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor126)
            val rejects126 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor126)
            assertEquals(attach126, uses126)
            assertEquals(!attach126, rejects126)
            assertTrue(uses126 != rejects126)
            assertEquals(uses126, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor126.copy()))
            assertEquals(rejects126, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor126.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor126.id.length)
            assertEquals(9, descriptor126.pluginId?.length ?: 0)
        }
        run {
            val attach127 = true
            val descriptor127 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach127)
            )
            val uses127 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor127)
            val rejects127 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor127)
            assertEquals(attach127, uses127)
            assertEquals(!attach127, rejects127)
            assertTrue(uses127 != rejects127)
            assertEquals(uses127, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor127.copy()))
            assertEquals(rejects127, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor127.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor127.id.length)
            assertEquals(9, descriptor127.pluginId?.length ?: 0)
        }
        run {
            val attach128 = true
            val descriptor128 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach128)
            )
            val uses128 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor128)
            val rejects128 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor128)
            assertEquals(attach128, uses128)
            assertEquals(!attach128, rejects128)
            assertTrue(uses128 != rejects128)
            assertEquals(uses128, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor128.copy()))
            assertEquals(rejects128, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor128.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor128.id.length)
            assertEquals(9, descriptor128.pluginId?.length ?: 0)
        }
        run {
            val attach129 = true
            val descriptor129 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach129)
            )
            val uses129 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor129)
            val rejects129 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor129)
            assertEquals(attach129, uses129)
            assertEquals(!attach129, rejects129)
            assertTrue(uses129 != rejects129)
            assertEquals(uses129, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor129.copy()))
            assertEquals(rejects129, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor129.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor129.id.length)
            assertEquals(9, descriptor129.pluginId?.length ?: 0)
        }
        run {
            val attach130 = true
            val descriptor130 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach130)
            )
            val uses130 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor130)
            val rejects130 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor130)
            assertEquals(attach130, uses130)
            assertEquals(!attach130, rejects130)
            assertTrue(uses130 != rejects130)
            assertEquals(uses130, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor130.copy()))
            assertEquals(rejects130, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor130.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor130.id.length)
            assertEquals(9, descriptor130.pluginId?.length ?: 0)
        }
        run {
            val attach131 = true
            val descriptor131 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach131)
            )
            val uses131 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor131)
            val rejects131 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor131)
            assertEquals(attach131, uses131)
            assertEquals(!attach131, rejects131)
            assertTrue(uses131 != rejects131)
            assertEquals(uses131, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor131.copy()))
            assertEquals(rejects131, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor131.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor131.id.length)
            assertEquals(9, descriptor131.pluginId?.length ?: 0)
        }
        run {
            val attach132 = false
            val descriptor132 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach132)
            )
            val uses132 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor132)
            val rejects132 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor132)
            assertEquals(attach132, uses132)
            assertEquals(!attach132, rejects132)
            assertTrue(uses132 != rejects132)
            assertEquals(uses132, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor132.copy()))
            assertEquals(rejects132, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor132.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor132.id.length)
            assertEquals(9, descriptor132.pluginId?.length ?: 0)
        }
        run {
            val attach133 = false
            val descriptor133 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach133)
            )
            val uses133 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor133)
            val rejects133 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor133)
            assertEquals(attach133, uses133)
            assertEquals(!attach133, rejects133)
            assertTrue(uses133 != rejects133)
            assertEquals(uses133, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor133.copy()))
            assertEquals(rejects133, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor133.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor133.id.length)
            assertEquals(9, descriptor133.pluginId?.length ?: 0)
        }
        run {
            val attach134 = false
            val descriptor134 = WorkflowDescriptor(
                id = "demo.one:flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach134)
            )
            val uses134 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor134)
            val rejects134 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor134)
            assertEquals(attach134, uses134)
            assertEquals(!attach134, rejects134)
            assertTrue(uses134 != rejects134)
            assertEquals(uses134, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor134.copy()))
            assertEquals(rejects134, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor134.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(13, descriptor134.id.length)
            assertEquals(9, descriptor134.pluginId?.length ?: 0)
        }
        run {
            val attach135 = false
            val descriptor135 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach135)
            )
            val uses135 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor135)
            val rejects135 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor135)
            assertEquals(attach135, uses135)
            assertEquals(!attach135, rejects135)
            assertTrue(uses135 != rejects135)
            assertEquals(uses135, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor135.copy()))
            assertEquals(rejects135, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor135.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor135.id.length)
            assertEquals(9, descriptor135.pluginId?.length ?: 0)
        }
        run {
            val attach136 = false
            val descriptor136 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach136)
            )
            val uses136 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor136)
            val rejects136 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor136)
            assertEquals(attach136, uses136)
            assertEquals(!attach136, rejects136)
            assertTrue(uses136 != rejects136)
            assertEquals(uses136, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor136.copy()))
            assertEquals(rejects136, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor136.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor136.id.length)
            assertEquals(9, descriptor136.pluginId?.length ?: 0)
        }
        run {
            val attach137 = false
            val descriptor137 = WorkflowDescriptor(
                id = "flow" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach137)
            )
            val uses137 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor137)
            val rejects137 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor137)
            assertEquals(attach137, uses137)
            assertEquals(!attach137, rejects137)
            assertTrue(uses137 != rejects137)
            assertEquals(uses137, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor137.copy()))
            assertEquals(rejects137, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor137.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(4, descriptor137.id.length)
            assertEquals(9, descriptor137.pluginId?.length ?: 0)
        }
        run {
            val attach138 = false
            val descriptor138 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach138)
            )
            val uses138 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor138)
            val rejects138 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor138)
            assertEquals(attach138, uses138)
            assertEquals(!attach138, rejects138)
            assertTrue(uses138 != rejects138)
            assertEquals(uses138, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor138.copy()))
            assertEquals(rejects138, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor138.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor138.id.length)
            assertEquals(9, descriptor138.pluginId?.length ?: 0)
        }
        run {
            val attach139 = false
            val descriptor139 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach139)
            )
            val uses139 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor139)
            val rejects139 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor139)
            assertEquals(attach139, uses139)
            assertEquals(!attach139, rejects139)
            assertTrue(uses139 != rejects139)
            assertEquals(uses139, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor139.copy()))
            assertEquals(rejects139, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor139.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor139.id.length)
            assertEquals(9, descriptor139.pluginId?.length ?: 0)
        }
        run {
            val attach140 = false
            val descriptor140 = WorkflowDescriptor(
                id = "" ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach140)
            )
            val uses140 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor140)
            val rejects140 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor140)
            assertEquals(attach140, uses140)
            assertEquals(!attach140, rejects140)
            assertTrue(uses140 != rejects140)
            assertEquals(uses140, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor140.copy()))
            assertEquals(rejects140, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor140.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(0, descriptor140.id.length)
            assertEquals(9, descriptor140.pluginId?.length ?: 0)
        }
        run {
            val attach141 = false
            val descriptor141 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "Flow",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach141)
            )
            val uses141 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor141)
            val rejects141 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor141)
            assertEquals(attach141, uses141)
            assertEquals(!attach141, rejects141)
            assertTrue(uses141 != rejects141)
            assertEquals(uses141, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor141.copy()))
            assertEquals(rejects141, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor141.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor141.id.length)
            assertEquals(9, descriptor141.pluginId?.length ?: 0)
        }
        run {
            val attach142 = false
            val descriptor142 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "显示名",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach142)
            )
            val uses142 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor142)
            val rejects142 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor142)
            assertEquals(attach142, uses142)
            assertEquals(!attach142, rejects142)
            assertTrue(uses142 != rejects142)
            assertEquals(uses142, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor142.copy()))
            assertEquals(rejects142, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor142.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor142.id.length)
            assertEquals(9, descriptor142.pluginId?.length ?: 0)
        }
        run {
            val attach143 = false
            val descriptor143 = WorkflowDescriptor(
                id = null ?: "missing-id",
                displayName = "A B",
                pluginId = "demo.flow",
                capabilities = WorkflowCapabilities(attachments = attach143)
            )
            val uses143 = PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor143)
            val rejects143 = PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor143)
            assertEquals(attach143, uses143)
            assertEquals(!attach143, rejects143)
            assertTrue(uses143 != rejects143)
            assertEquals(uses143, PluginAttachmentPolicy.usesAttachmentWorkflow(descriptor143.copy()))
            assertEquals(rejects143, PluginAttachmentPolicy.rejectsWorkflowAttachments(descriptor143.copy()))
            assertFalse(PluginAttachmentPolicy.rejectsWorkflowAttachments(null))
            assertFalse(PluginAttachmentPolicy.usesAttachmentWorkflow(null))
            assertEquals(10, descriptor143.id.length)
            assertEquals(9, descriptor143.pluginId?.length ?: 0)
        }
    }
}
