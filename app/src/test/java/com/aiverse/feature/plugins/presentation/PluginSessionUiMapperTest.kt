package com.aiverse.feature.plugins.presentation

import com.aiverse.feature.plugins.domain.session.PluginMessageBlock
import com.aiverse.feature.plugins.domain.session.PluginSessionMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginSessionUiMapperTest {

    private val message = PluginSessionMessage(
        id = "message-1",
        role = "user",
        createdAt = 1_000L,
        status = "done",
        blocks = listOf(
            PluginMessageBlock.Attachment(
                kind = "image",
                name = "shot.png",
                mimeType = "image/png",
                path = "/remote/shot.png",
                id = "attachment-1",
                size = 2_048L
            )
        )
    )

    private val context = PluginSessionUiMapper.AttachmentContext(
        sourceKey = "demo:source",
        pluginId = "demo",
        sessionId = "demo:source|s1",
        selectionToken = "token-1",
        readSupported = true
    )

    @Test
    fun supportedSource_mapsAttachmentBlockToRealAttachment() {
        val ui = PluginSessionUiMapper.toUiMessages(message, context).single()

        assertEquals("", ui.content)
        assertEquals(1, ui.attachments.size)
        val attachment = ui.attachments.single()
        assertTrue(attachment.hasExternalSource)
        assertEquals("shot.png", attachment.fileName)
        assertEquals("image/png", attachment.mimeType)
        assertTrue(attachment.isImage)
        assertEquals("attachment-1", attachment.externalAttachmentId)
        assertEquals("message-1", attachment.externalMessageId)
        assertEquals("token-1", attachment.externalSelectionToken)
    }

    @Test
    fun unsupportedSource_keepsTextFallback() {
        val ui = PluginSessionUiMapper.toUiMessages(
            message,
            context.copy(readSupported = false)
        ).single()

        assertEquals("[附件：shot.png]", ui.content)
        assertTrue(ui.attachments.isEmpty())
    }

    @Test
    fun attachmentWithoutId_keepsTextFallbackEvenWhenReadSupported() {
        val noId = message.copy(
            blocks = listOf(
                PluginMessageBlock.Attachment(
                    kind = "file",
                    name = "notes.pdf",
                    mimeType = "application/pdf",
                    path = "/remote/notes.pdf",
                    id = null,
                    size = 10L
                )
            )
        )

        val ui = PluginSessionUiMapper.toUiMessages(noId, context).single()
        assertEquals("[附件：notes.pdf]", ui.content)
        assertTrue(ui.attachments.isEmpty())
    }
}
