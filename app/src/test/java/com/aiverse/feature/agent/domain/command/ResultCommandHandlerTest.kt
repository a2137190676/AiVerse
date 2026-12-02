package com.aiverse.feature.agent.domain.command

import com.aiverse.R
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * /result 命令：菜单元数据与参数透传。
 */
class ResultCommandHandlerTest {

    private val handler = ResultCommandHandler()

    @Test
    fun metadata_valuesAreCorrect() {
        assertEquals("result", handler.name)
        assertEquals(R.string.slash_command_result_desc, handler.descriptionRes)
        assertTrue("需要接受 all 参数", handler.acceptsArgs)
    }

    @Test
    fun execute_passesRawArgumentsToContext() {
        val context = mockk<SlashCommandContext>(relaxed = true)

        handler.execute(context, "all")

        verify { context.showTaskResult("all") }
    }
}
