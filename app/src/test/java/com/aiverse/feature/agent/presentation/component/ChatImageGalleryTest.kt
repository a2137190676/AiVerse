package com.aiverse.feature.agent.presentation.component

import com.aiverse.feature.agent.presentation.AgentAttachment
import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatImageGalleryTest {

    private fun image(name: String, path: String = "~/workspace/$name") = AgentAttachment(
        fileName = name,
        containerPath = path,
        localPath = "",
        mimeType = "image/png",
        sizeBytes = 1,
        isImage = true
    )

    private fun file(name: String) = AgentAttachment(
        fileName = name,
        containerPath = "~/workspace/$name",
        localPath = "",
        mimeType = "text/plain",
        sizeBytes = 1,
        isImage = false
    )

    private fun message(id: String, role: MessageRole, vararg attachments: AgentAttachment) =
        AgentUIMessage(id = id, role = role, content = "", attachments = attachments.toList())

    @Test
    fun build_groupsUserAssistantAndToolImagesInMessageOrder() {
        val gallery = buildChatImageGallery(
            listOf(
                message("u1", MessageRole.USER, file("notes.txt"), image("u-1.png")),
                message("a1", MessageRole.ASSISTANT, image("a-1.png")),
                message("t1", MessageRole.TOOL, image("t-1.png")),
                message("u2", MessageRole.USER, file("readme.md"), image("u-2.png"))
            )
        )

        assertEquals(listOf("u-1.png", "a-1.png", "t-1.png", "u-2.png"), gallery.items.map { it.fileName })
        assertEquals(0, gallery.indexOf("u1", 1, listOf(file("notes.txt"), image("u-1.png"))))
        assertEquals(1, gallery.indexOf("a1", 0, listOf(image("a-1.png"))))
        assertEquals(2, gallery.indexOf("t1", 0, listOf(image("t-1.png"))))
        assertEquals(3, gallery.indexOf("u2", 1, listOf(file("readme.md"), image("u-2.png"))))
    }

    @Test
    fun missingImage_stillOccupiesSlot() {
        val missing = image("missing.png", path = "")
        val gallery = buildChatImageGallery(
            listOf(
                message("u1", MessageRole.USER, image("ok.png")),
                message("a1", MessageRole.ASSISTANT, missing)
            )
        )

        assertEquals(2, gallery.items.size)
        assertEquals(missing, gallery.items[1])
        val request = gallery.requestFor("a1", 0, listOf(missing))
        assertEquals(1, request?.initialIndex)
        assertEquals(2, request?.items?.size)
        assertTrue(request?.items?.get(1)?.sources?.isEmpty() == true)
    }

    @Test
    fun externalPluginImage_isExcludedFromGallery() {
        val external = image("external.png").copy(
            externalSourceKey = "plugin:session:message:attachment",
            externalPluginId = "demo",
            externalSessionId = "s1",
            externalMessageId = "m1",
            externalAttachmentId = "att1"
        )
        val local = image("local.png")
        val gallery = buildChatImageGallery(
            listOf(message("m", MessageRole.ASSISTANT, external, local))
        )

        assertEquals(listOf("local.png"), gallery.items.map { it.fileName })
        assertNull(gallery.indexOf("m", 0, listOf(external, local)))
        val request = gallery.requestFor("m", 1, listOf(external, local))
        assertEquals(0, request?.initialIndex)
        assertEquals(1, request?.items?.size)
        assertEquals("local.png", request?.title)
    }

    @Test
    fun duplicateEqualImages_mapByAttachmentOrdinal() {
        val same = image("same.png")
        val gallery = buildChatImageGallery(
            listOf(
                message("u1", MessageRole.USER, same, same),
                message("a1", MessageRole.ASSISTANT, image("after.png"))
            )
        )

        // 同一消息里两个完全相等的附件也要按出现顺序落位，不能因为 indexOf 命中第一个而错位。
        assertEquals(0, gallery.indexOf("u1", 0, listOf(same, same)))
        assertEquals(1, gallery.indexOf("u1", 1, listOf(same, same)))
        assertEquals(2, gallery.indexOf("a1", 0, listOf(image("after.png"))))
    }

    @Test
    fun unknownMessageAndNonImageReturnNull() {
        val gallery = buildChatImageGallery(listOf(message("u1", MessageRole.USER, file("a.txt"))))

        assertTrue(gallery.items.isEmpty())
        assertNull(gallery.indexOf("missing", 0, listOf(image("x.png"))))
        assertNull(gallery.requestAt(0))
    }
}
