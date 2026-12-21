package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginSessionWorkflowStoreEdgeCaseTest {
    @Test
    fun roundTripFieldMatrix_preservesEveryStoredField(): Unit = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-0", role = MessageRole.USER, content = "content-0-中文-🙂", timestamp = 1000L,
            toolName = null, toolArgs = null, isError = true, reasoning = "think-0"
        ))
        val loaded0 = store.load("demo.one:remote", "session-0").first { it.id == "msg-0" }
        assertEquals("msg-0", loaded0.id)
        assertEquals(MessageRole.USER, loaded0.role)
        assertEquals("content-0-中文-🙂", loaded0.content)
        assertEquals(1000L, loaded0.timestamp)
        assertEquals(null, loaded0.toolName)
        assertEquals(null, loaded0.toolArgs)
        assertEquals(true, loaded0.isError)
        assertEquals("think-0", loaded0.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-1", role = MessageRole.USER, content = "content-1", timestamp = 1001L,
            toolName = null, toolArgs = null, isError = false, reasoning = null
        ))
        val loaded1 = store.load("demo.one:remote", "session-1").first { it.id == "msg-1" }
        assertEquals("msg-1", loaded1.id)
        assertEquals(MessageRole.USER, loaded1.role)
        assertEquals("content-1", loaded1.content)
        assertEquals(1001L, loaded1.timestamp)
        assertEquals(null, loaded1.toolName)
        assertEquals(null, loaded1.toolArgs)
        assertEquals(false, loaded1.isError)
        assertEquals(null, loaded1.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-2", role = MessageRole.USER, content = "content-2", timestamp = 1002L,
            toolName = null, toolArgs = null, isError = false, reasoning = null
        ))
        val loaded2 = store.load("demo.one:remote", "session-0").first { it.id == "msg-2" }
        assertEquals("msg-2", loaded2.id)
        assertEquals(MessageRole.USER, loaded2.role)
        assertEquals("content-2", loaded2.content)
        assertEquals(1002L, loaded2.timestamp)
        assertEquals(null, loaded2.toolName)
        assertEquals(null, loaded2.toolArgs)
        assertEquals(false, loaded2.isError)
        assertEquals(null, loaded2.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-3", role = MessageRole.USER, content = "content-3-中文-🙂", timestamp = 1003L,
            toolName = null, toolArgs = null, isError = false, reasoning = null
        ))
        val loaded3 = store.load("demo.one:remote", "session-1").first { it.id == "msg-3" }
        assertEquals("msg-3", loaded3.id)
        assertEquals(MessageRole.USER, loaded3.role)
        assertEquals("content-3-中文-🙂", loaded3.content)
        assertEquals(1003L, loaded3.timestamp)
        assertEquals(null, loaded3.toolName)
        assertEquals(null, loaded3.toolArgs)
        assertEquals(false, loaded3.isError)
        assertEquals(null, loaded3.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-4", role = MessageRole.USER, content = "content-4", timestamp = 1004L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-4"
        ))
        val loaded4 = store.load("demo.one:remote", "session-0").first { it.id == "msg-4" }
        assertEquals("msg-4", loaded4.id)
        assertEquals(MessageRole.USER, loaded4.role)
        assertEquals("content-4", loaded4.content)
        assertEquals(1004L, loaded4.timestamp)
        assertEquals(null, loaded4.toolName)
        assertEquals(null, loaded4.toolArgs)
        assertEquals(false, loaded4.isError)
        assertEquals("think-4", loaded4.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-5", role = MessageRole.USER, content = "content-5", timestamp = 1005L,
            toolName = null, toolArgs = null, isError = true, reasoning = null
        ))
        val loaded5 = store.load("demo.one:remote", "session-1").first { it.id == "msg-5" }
        assertEquals("msg-5", loaded5.id)
        assertEquals(MessageRole.USER, loaded5.role)
        assertEquals("content-5", loaded5.content)
        assertEquals(1005L, loaded5.timestamp)
        assertEquals(null, loaded5.toolName)
        assertEquals(null, loaded5.toolArgs)
        assertEquals(true, loaded5.isError)
        assertEquals(null, loaded5.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-6", role = MessageRole.USER, content = "content-6-中文-🙂", timestamp = 1006L,
            toolName = null, toolArgs = null, isError = false, reasoning = null
        ))
        val loaded6 = store.load("demo.one:remote", "session-0").first { it.id == "msg-6" }
        assertEquals("msg-6", loaded6.id)
        assertEquals(MessageRole.USER, loaded6.role)
        assertEquals("content-6-中文-🙂", loaded6.content)
        assertEquals(1006L, loaded6.timestamp)
        assertEquals(null, loaded6.toolName)
        assertEquals(null, loaded6.toolArgs)
        assertEquals(false, loaded6.isError)
        assertEquals(null, loaded6.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-7", role = MessageRole.USER, content = "content-7", timestamp = 1007L,
            toolName = null, toolArgs = null, isError = false, reasoning = null
        ))
        val loaded7 = store.load("demo.one:remote", "session-1").first { it.id == "msg-7" }
        assertEquals("msg-7", loaded7.id)
        assertEquals(MessageRole.USER, loaded7.role)
        assertEquals("content-7", loaded7.content)
        assertEquals(1007L, loaded7.timestamp)
        assertEquals(null, loaded7.toolName)
        assertEquals(null, loaded7.toolArgs)
        assertEquals(false, loaded7.isError)
        assertEquals(null, loaded7.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-8", role = MessageRole.USER, content = "content-8", timestamp = 1008L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-8"
        ))
        val loaded8 = store.load("demo.one:remote", "session-0").first { it.id == "msg-8" }
        assertEquals("msg-8", loaded8.id)
        assertEquals(MessageRole.USER, loaded8.role)
        assertEquals("content-8", loaded8.content)
        assertEquals(1008L, loaded8.timestamp)
        assertEquals(null, loaded8.toolName)
        assertEquals(null, loaded8.toolArgs)
        assertEquals(false, loaded8.isError)
        assertEquals("think-8", loaded8.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-9", role = MessageRole.USER, content = "content-9-中文-🙂", timestamp = 1009L,
            toolName = null, toolArgs = null, isError = false, reasoning = null
        ))
        val loaded9 = store.load("demo.one:remote", "session-1").first { it.id == "msg-9" }
        assertEquals("msg-9", loaded9.id)
        assertEquals(MessageRole.USER, loaded9.role)
        assertEquals("content-9-中文-🙂", loaded9.content)
        assertEquals(1009L, loaded9.timestamp)
        assertEquals(null, loaded9.toolName)
        assertEquals(null, loaded9.toolArgs)
        assertEquals(false, loaded9.isError)
        assertEquals(null, loaded9.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-10", role = MessageRole.USER, content = "content-10", timestamp = 1010L,
            toolName = null, toolArgs = null, isError = true, reasoning = null
        ))
        val loaded10 = store.load("demo.one:remote", "session-0").first { it.id == "msg-10" }
        assertEquals("msg-10", loaded10.id)
        assertEquals(MessageRole.USER, loaded10.role)
        assertEquals("content-10", loaded10.content)
        assertEquals(1010L, loaded10.timestamp)
        assertEquals(null, loaded10.toolName)
        assertEquals(null, loaded10.toolArgs)
        assertEquals(true, loaded10.isError)
        assertEquals(null, loaded10.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-11", role = MessageRole.USER, content = "content-11", timestamp = 1011L,
            toolName = null, toolArgs = null, isError = false, reasoning = null
        ))
        val loaded11 = store.load("demo.one:remote", "session-1").first { it.id == "msg-11" }
        assertEquals("msg-11", loaded11.id)
        assertEquals(MessageRole.USER, loaded11.role)
        assertEquals("content-11", loaded11.content)
        assertEquals(1011L, loaded11.timestamp)
        assertEquals(null, loaded11.toolName)
        assertEquals(null, loaded11.toolArgs)
        assertEquals(false, loaded11.isError)
        assertEquals(null, loaded11.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-12", role = MessageRole.ASSISTANT, content = "content-12-中文-🙂", timestamp = 1012L,
            toolName = null, toolArgs = null, isError = true, reasoning = "think-12"
        ))
        val loaded12 = store.load("demo.one:remote", "session-0").first { it.id == "msg-12" }
        assertEquals("msg-12", loaded12.id)
        assertEquals(MessageRole.ASSISTANT, loaded12.role)
        assertEquals("content-12-中文-🙂", loaded12.content)
        assertEquals(1012L, loaded12.timestamp)
        assertEquals(null, loaded12.toolName)
        assertEquals(null, loaded12.toolArgs)
        assertEquals(true, loaded12.isError)
        assertEquals("think-12", loaded12.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-13", role = MessageRole.ASSISTANT, content = "content-13", timestamp = 1013L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-13"
        ))
        val loaded13 = store.load("demo.one:remote", "session-1").first { it.id == "msg-13" }
        assertEquals("msg-13", loaded13.id)
        assertEquals(MessageRole.ASSISTANT, loaded13.role)
        assertEquals("content-13", loaded13.content)
        assertEquals(1013L, loaded13.timestamp)
        assertEquals(null, loaded13.toolName)
        assertEquals(null, loaded13.toolArgs)
        assertEquals(false, loaded13.isError)
        assertEquals("think-13", loaded13.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-14", role = MessageRole.ASSISTANT, content = "content-14", timestamp = 1014L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-14"
        ))
        val loaded14 = store.load("demo.one:remote", "session-0").first { it.id == "msg-14" }
        assertEquals("msg-14", loaded14.id)
        assertEquals(MessageRole.ASSISTANT, loaded14.role)
        assertEquals("content-14", loaded14.content)
        assertEquals(1014L, loaded14.timestamp)
        assertEquals(null, loaded14.toolName)
        assertEquals(null, loaded14.toolArgs)
        assertEquals(false, loaded14.isError)
        assertEquals("think-14", loaded14.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-15", role = MessageRole.ASSISTANT, content = "content-15-中文-🙂", timestamp = 1015L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-15"
        ))
        val loaded15 = store.load("demo.one:remote", "session-1").first { it.id == "msg-15" }
        assertEquals("msg-15", loaded15.id)
        assertEquals(MessageRole.ASSISTANT, loaded15.role)
        assertEquals("content-15-中文-🙂", loaded15.content)
        assertEquals(1015L, loaded15.timestamp)
        assertEquals(null, loaded15.toolName)
        assertEquals(null, loaded15.toolArgs)
        assertEquals(false, loaded15.isError)
        assertEquals("think-15", loaded15.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-16", role = MessageRole.ASSISTANT, content = "content-16", timestamp = 1016L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-16"
        ))
        val loaded16 = store.load("demo.one:remote", "session-0").first { it.id == "msg-16" }
        assertEquals("msg-16", loaded16.id)
        assertEquals(MessageRole.ASSISTANT, loaded16.role)
        assertEquals("content-16", loaded16.content)
        assertEquals(1016L, loaded16.timestamp)
        assertEquals(null, loaded16.toolName)
        assertEquals(null, loaded16.toolArgs)
        assertEquals(false, loaded16.isError)
        assertEquals("think-16", loaded16.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-17", role = MessageRole.ASSISTANT, content = "content-17", timestamp = 1017L,
            toolName = null, toolArgs = null, isError = true, reasoning = "think-17"
        ))
        val loaded17 = store.load("demo.one:remote", "session-1").first { it.id == "msg-17" }
        assertEquals("msg-17", loaded17.id)
        assertEquals(MessageRole.ASSISTANT, loaded17.role)
        assertEquals("content-17", loaded17.content)
        assertEquals(1017L, loaded17.timestamp)
        assertEquals(null, loaded17.toolName)
        assertEquals(null, loaded17.toolArgs)
        assertEquals(true, loaded17.isError)
        assertEquals("think-17", loaded17.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-18", role = MessageRole.ASSISTANT, content = "content-18-中文-🙂", timestamp = 1018L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-18"
        ))
        val loaded18 = store.load("demo.one:remote", "session-0").first { it.id == "msg-18" }
        assertEquals("msg-18", loaded18.id)
        assertEquals(MessageRole.ASSISTANT, loaded18.role)
        assertEquals("content-18-中文-🙂", loaded18.content)
        assertEquals(1018L, loaded18.timestamp)
        assertEquals(null, loaded18.toolName)
        assertEquals(null, loaded18.toolArgs)
        assertEquals(false, loaded18.isError)
        assertEquals("think-18", loaded18.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-19", role = MessageRole.ASSISTANT, content = "content-19", timestamp = 1019L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-19"
        ))
        val loaded19 = store.load("demo.one:remote", "session-1").first { it.id == "msg-19" }
        assertEquals("msg-19", loaded19.id)
        assertEquals(MessageRole.ASSISTANT, loaded19.role)
        assertEquals("content-19", loaded19.content)
        assertEquals(1019L, loaded19.timestamp)
        assertEquals(null, loaded19.toolName)
        assertEquals(null, loaded19.toolArgs)
        assertEquals(false, loaded19.isError)
        assertEquals("think-19", loaded19.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-20", role = MessageRole.ASSISTANT, content = "content-20", timestamp = 1020L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-20"
        ))
        val loaded20 = store.load("demo.one:remote", "session-0").first { it.id == "msg-20" }
        assertEquals("msg-20", loaded20.id)
        assertEquals(MessageRole.ASSISTANT, loaded20.role)
        assertEquals("content-20", loaded20.content)
        assertEquals(1020L, loaded20.timestamp)
        assertEquals(null, loaded20.toolName)
        assertEquals(null, loaded20.toolArgs)
        assertEquals(false, loaded20.isError)
        assertEquals("think-20", loaded20.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-21", role = MessageRole.ASSISTANT, content = "content-21-中文-🙂", timestamp = 1021L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-21"
        ))
        val loaded21 = store.load("demo.one:remote", "session-1").first { it.id == "msg-21" }
        assertEquals("msg-21", loaded21.id)
        assertEquals(MessageRole.ASSISTANT, loaded21.role)
        assertEquals("content-21-中文-🙂", loaded21.content)
        assertEquals(1021L, loaded21.timestamp)
        assertEquals(null, loaded21.toolName)
        assertEquals(null, loaded21.toolArgs)
        assertEquals(false, loaded21.isError)
        assertEquals("think-21", loaded21.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-22", role = MessageRole.ASSISTANT, content = "content-22", timestamp = 1022L,
            toolName = null, toolArgs = null, isError = true, reasoning = "think-22"
        ))
        val loaded22 = store.load("demo.one:remote", "session-0").first { it.id == "msg-22" }
        assertEquals("msg-22", loaded22.id)
        assertEquals(MessageRole.ASSISTANT, loaded22.role)
        assertEquals("content-22", loaded22.content)
        assertEquals(1022L, loaded22.timestamp)
        assertEquals(null, loaded22.toolName)
        assertEquals(null, loaded22.toolArgs)
        assertEquals(true, loaded22.isError)
        assertEquals("think-22", loaded22.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-23", role = MessageRole.ASSISTANT, content = "content-23", timestamp = 1023L,
            toolName = null, toolArgs = null, isError = false, reasoning = "think-23"
        ))
        val loaded23 = store.load("demo.one:remote", "session-1").first { it.id == "msg-23" }
        assertEquals("msg-23", loaded23.id)
        assertEquals(MessageRole.ASSISTANT, loaded23.role)
        assertEquals("content-23", loaded23.content)
        assertEquals(1023L, loaded23.timestamp)
        assertEquals(null, loaded23.toolName)
        assertEquals(null, loaded23.toolArgs)
        assertEquals(false, loaded23.isError)
        assertEquals("think-23", loaded23.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-24", role = MessageRole.TOOL, content = "content-24-中文-🙂", timestamp = 1024L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = true, reasoning = "think-24"
        ))
        val loaded24 = store.load("demo.one:remote", "session-0").first { it.id == "msg-24" }
        assertEquals("msg-24", loaded24.id)
        assertEquals(MessageRole.TOOL, loaded24.role)
        assertEquals("content-24-中文-🙂", loaded24.content)
        assertEquals(1024L, loaded24.timestamp)
        assertEquals("Bash", loaded24.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded24.toolArgs)
        assertEquals(true, loaded24.isError)
        assertEquals("think-24", loaded24.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-25", role = MessageRole.TOOL, content = "content-25", timestamp = 1025L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = false, reasoning = null
        ))
        val loaded25 = store.load("demo.one:remote", "session-1").first { it.id == "msg-25" }
        assertEquals("msg-25", loaded25.id)
        assertEquals(MessageRole.TOOL, loaded25.role)
        assertEquals("content-25", loaded25.content)
        assertEquals(1025L, loaded25.timestamp)
        assertEquals("Bash", loaded25.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded25.toolArgs)
        assertEquals(false, loaded25.isError)
        assertEquals(null, loaded25.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-26", role = MessageRole.TOOL, content = "content-26", timestamp = 1026L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = false, reasoning = null
        ))
        val loaded26 = store.load("demo.one:remote", "session-0").first { it.id == "msg-26" }
        assertEquals("msg-26", loaded26.id)
        assertEquals(MessageRole.TOOL, loaded26.role)
        assertEquals("content-26", loaded26.content)
        assertEquals(1026L, loaded26.timestamp)
        assertEquals("Bash", loaded26.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded26.toolArgs)
        assertEquals(false, loaded26.isError)
        assertEquals(null, loaded26.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-27", role = MessageRole.TOOL, content = "content-27-中文-🙂", timestamp = 1027L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = false, reasoning = null
        ))
        val loaded27 = store.load("demo.one:remote", "session-1").first { it.id == "msg-27" }
        assertEquals("msg-27", loaded27.id)
        assertEquals(MessageRole.TOOL, loaded27.role)
        assertEquals("content-27-中文-🙂", loaded27.content)
        assertEquals(1027L, loaded27.timestamp)
        assertEquals("Bash", loaded27.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded27.toolArgs)
        assertEquals(false, loaded27.isError)
        assertEquals(null, loaded27.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-28", role = MessageRole.TOOL, content = "content-28", timestamp = 1028L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = false, reasoning = "think-28"
        ))
        val loaded28 = store.load("demo.one:remote", "session-0").first { it.id == "msg-28" }
        assertEquals("msg-28", loaded28.id)
        assertEquals(MessageRole.TOOL, loaded28.role)
        assertEquals("content-28", loaded28.content)
        assertEquals(1028L, loaded28.timestamp)
        assertEquals("Bash", loaded28.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded28.toolArgs)
        assertEquals(false, loaded28.isError)
        assertEquals("think-28", loaded28.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-29", role = MessageRole.TOOL, content = "content-29", timestamp = 1029L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = true, reasoning = null
        ))
        val loaded29 = store.load("demo.one:remote", "session-1").first { it.id == "msg-29" }
        assertEquals("msg-29", loaded29.id)
        assertEquals(MessageRole.TOOL, loaded29.role)
        assertEquals("content-29", loaded29.content)
        assertEquals(1029L, loaded29.timestamp)
        assertEquals("Bash", loaded29.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded29.toolArgs)
        assertEquals(true, loaded29.isError)
        assertEquals(null, loaded29.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-30", role = MessageRole.TOOL, content = "content-30-中文-🙂", timestamp = 1030L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = false, reasoning = null
        ))
        val loaded30 = store.load("demo.one:remote", "session-0").first { it.id == "msg-30" }
        assertEquals("msg-30", loaded30.id)
        assertEquals(MessageRole.TOOL, loaded30.role)
        assertEquals("content-30-中文-🙂", loaded30.content)
        assertEquals(1030L, loaded30.timestamp)
        assertEquals("Bash", loaded30.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded30.toolArgs)
        assertEquals(false, loaded30.isError)
        assertEquals(null, loaded30.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-31", role = MessageRole.TOOL, content = "content-31", timestamp = 1031L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = false, reasoning = null
        ))
        val loaded31 = store.load("demo.one:remote", "session-1").first { it.id == "msg-31" }
        assertEquals("msg-31", loaded31.id)
        assertEquals(MessageRole.TOOL, loaded31.role)
        assertEquals("content-31", loaded31.content)
        assertEquals(1031L, loaded31.timestamp)
        assertEquals("Bash", loaded31.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded31.toolArgs)
        assertEquals(false, loaded31.isError)
        assertEquals(null, loaded31.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-32", role = MessageRole.TOOL, content = "content-32", timestamp = 1032L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = false, reasoning = "think-32"
        ))
        val loaded32 = store.load("demo.one:remote", "session-0").first { it.id == "msg-32" }
        assertEquals("msg-32", loaded32.id)
        assertEquals(MessageRole.TOOL, loaded32.role)
        assertEquals("content-32", loaded32.content)
        assertEquals(1032L, loaded32.timestamp)
        assertEquals("Bash", loaded32.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded32.toolArgs)
        assertEquals(false, loaded32.isError)
        assertEquals("think-32", loaded32.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-33", role = MessageRole.TOOL, content = "content-33-中文-🙂", timestamp = 1033L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = false, reasoning = null
        ))
        val loaded33 = store.load("demo.one:remote", "session-1").first { it.id == "msg-33" }
        assertEquals("msg-33", loaded33.id)
        assertEquals(MessageRole.TOOL, loaded33.role)
        assertEquals("content-33-中文-🙂", loaded33.content)
        assertEquals(1033L, loaded33.timestamp)
        assertEquals("Bash", loaded33.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded33.toolArgs)
        assertEquals(false, loaded33.isError)
        assertEquals(null, loaded33.reasoning)
        store.upsert("demo.one:remote", "session-0", AgentUIMessage(
            id = "msg-34", role = MessageRole.TOOL, content = "content-34", timestamp = 1034L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = true, reasoning = null
        ))
        val loaded34 = store.load("demo.one:remote", "session-0").first { it.id == "msg-34" }
        assertEquals("msg-34", loaded34.id)
        assertEquals(MessageRole.TOOL, loaded34.role)
        assertEquals("content-34", loaded34.content)
        assertEquals(1034L, loaded34.timestamp)
        assertEquals("Bash", loaded34.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded34.toolArgs)
        assertEquals(true, loaded34.isError)
        assertEquals(null, loaded34.reasoning)
        store.upsert("demo.one:remote", "session-1", AgentUIMessage(
            id = "msg-35", role = MessageRole.TOOL, content = "content-35", timestamp = 1035L,
            toolName = "Bash", toolArgs = "{\"cmd\":\"ls\"}", isError = false, reasoning = null
        ))
        val loaded35 = store.load("demo.one:remote", "session-1").first { it.id == "msg-35" }
        assertEquals("msg-35", loaded35.id)
        assertEquals(MessageRole.TOOL, loaded35.role)
        assertEquals("content-35", loaded35.content)
        assertEquals(1035L, loaded35.timestamp)
        assertEquals("Bash", loaded35.toolName)
        assertEquals("{\"cmd\":\"ls\"}", loaded35.toolArgs)
        assertEquals(false, loaded35.isError)
        assertEquals(null, loaded35.reasoning)
        assertEquals(18, store.load("demo.one:remote", "session-0").size)
        assertEquals(18, store.load("demo.one:remote", "session-1").size)
        assertEquals(36, dir.listFiles().orEmpty().count { it.name.endsWith(".json") })
        val reopened = PluginSessionWorkflowMessageStore(dir)
        assertEquals(18, reopened.load("demo.one:remote", "session-0").size)
        assertEquals(18, reopened.load("demo.one:remote", "session-1").size)
    }

    @Test
    fun keyMatrix_isDeterministicAndIsolatesSourcesAndSessions(): Unit {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        val keys = HashSet<String>()
        val k0 = store.keyOf("plugin-0:remote", "session-0")
        assertEquals(64, k0.length)
        assertTrue(k0.all { it in "0123456789abcdef" })
        assertEquals(k0, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-0:remote", "session-0"))
        assertNotEquals(k0, store.keyOf("plugin-0:remote", "session-1"))
        assertNotEquals(k0, store.keyOf("plugin-1:remote", "session-0"))
        assertTrue(keys.add(k0))
        val k1 = store.keyOf("plugin-1:remote", "session-1")
        assertEquals(64, k1.length)
        assertTrue(k1.all { it in "0123456789abcdef" })
        assertEquals(k1, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-1:remote", "session-1"))
        assertNotEquals(k1, store.keyOf("plugin-1:remote", "session-2"))
        assertNotEquals(k1, store.keyOf("plugin-2:remote", "session-1"))
        assertTrue(keys.add(k1))
        val k2 = store.keyOf("plugin-2:remote", "session-2")
        assertEquals(64, k2.length)
        assertTrue(k2.all { it in "0123456789abcdef" })
        assertEquals(k2, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-2:remote", "session-2"))
        assertNotEquals(k2, store.keyOf("plugin-2:remote", "session-3"))
        assertNotEquals(k2, store.keyOf("plugin-3:remote", "session-2"))
        assertTrue(keys.add(k2))
        val k3 = store.keyOf("plugin-3:remote", "session-3")
        assertEquals(64, k3.length)
        assertTrue(k3.all { it in "0123456789abcdef" })
        assertEquals(k3, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-3:remote", "session-3"))
        assertNotEquals(k3, store.keyOf("plugin-3:remote", "session-4"))
        assertNotEquals(k3, store.keyOf("plugin-4:remote", "session-3"))
        assertTrue(keys.add(k3))
        val k4 = store.keyOf("plugin-4:remote", "session-4")
        assertEquals(64, k4.length)
        assertTrue(k4.all { it in "0123456789abcdef" })
        assertEquals(k4, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-4:remote", "session-4"))
        assertNotEquals(k4, store.keyOf("plugin-4:remote", "session-5"))
        assertNotEquals(k4, store.keyOf("plugin-5:remote", "session-4"))
        assertTrue(keys.add(k4))
        val k5 = store.keyOf("plugin-5:remote", "session-5")
        assertEquals(64, k5.length)
        assertTrue(k5.all { it in "0123456789abcdef" })
        assertEquals(k5, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-5:remote", "session-5"))
        assertNotEquals(k5, store.keyOf("plugin-5:remote", "session-6"))
        assertNotEquals(k5, store.keyOf("plugin-6:remote", "session-5"))
        assertTrue(keys.add(k5))
        val k6 = store.keyOf("plugin-6:remote", "session-6")
        assertEquals(64, k6.length)
        assertTrue(k6.all { it in "0123456789abcdef" })
        assertEquals(k6, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-6:remote", "session-6"))
        assertNotEquals(k6, store.keyOf("plugin-6:remote", "session-7"))
        assertNotEquals(k6, store.keyOf("plugin-7:remote", "session-6"))
        assertTrue(keys.add(k6))
        val k7 = store.keyOf("plugin-7:remote", "session-7")
        assertEquals(64, k7.length)
        assertTrue(k7.all { it in "0123456789abcdef" })
        assertEquals(k7, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-7:remote", "session-7"))
        assertNotEquals(k7, store.keyOf("plugin-7:remote", "session-8"))
        assertNotEquals(k7, store.keyOf("plugin-8:remote", "session-7"))
        assertTrue(keys.add(k7))
        val k8 = store.keyOf("plugin-8:remote", "session-8")
        assertEquals(64, k8.length)
        assertTrue(k8.all { it in "0123456789abcdef" })
        assertEquals(k8, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-8:remote", "session-8"))
        assertNotEquals(k8, store.keyOf("plugin-8:remote", "session-9"))
        assertNotEquals(k8, store.keyOf("plugin-9:remote", "session-8"))
        assertTrue(keys.add(k8))
        val k9 = store.keyOf("plugin-9:remote", "session-9")
        assertEquals(64, k9.length)
        assertTrue(k9.all { it in "0123456789abcdef" })
        assertEquals(k9, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-9:remote", "session-9"))
        assertNotEquals(k9, store.keyOf("plugin-9:remote", "session-10"))
        assertNotEquals(k9, store.keyOf("plugin-10:remote", "session-9"))
        assertTrue(keys.add(k9))
        val k10 = store.keyOf("plugin-10:remote", "session-10")
        assertEquals(64, k10.length)
        assertTrue(k10.all { it in "0123456789abcdef" })
        assertEquals(k10, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-10:remote", "session-10"))
        assertNotEquals(k10, store.keyOf("plugin-10:remote", "session-11"))
        assertNotEquals(k10, store.keyOf("plugin-11:remote", "session-10"))
        assertTrue(keys.add(k10))
        val k11 = store.keyOf("plugin-11:remote", "session-11")
        assertEquals(64, k11.length)
        assertTrue(k11.all { it in "0123456789abcdef" })
        assertEquals(k11, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-11:remote", "session-11"))
        assertNotEquals(k11, store.keyOf("plugin-11:remote", "session-12"))
        assertNotEquals(k11, store.keyOf("plugin-12:remote", "session-11"))
        assertTrue(keys.add(k11))
        val k12 = store.keyOf("plugin-12:remote", "session-12")
        assertEquals(64, k12.length)
        assertTrue(k12.all { it in "0123456789abcdef" })
        assertEquals(k12, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-12:remote", "session-12"))
        assertNotEquals(k12, store.keyOf("plugin-12:remote", "session-13"))
        assertNotEquals(k12, store.keyOf("plugin-13:remote", "session-12"))
        assertTrue(keys.add(k12))
        val k13 = store.keyOf("plugin-13:remote", "session-13")
        assertEquals(64, k13.length)
        assertTrue(k13.all { it in "0123456789abcdef" })
        assertEquals(k13, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-13:remote", "session-13"))
        assertNotEquals(k13, store.keyOf("plugin-13:remote", "session-14"))
        assertNotEquals(k13, store.keyOf("plugin-14:remote", "session-13"))
        assertTrue(keys.add(k13))
        val k14 = store.keyOf("plugin-14:remote", "session-14")
        assertEquals(64, k14.length)
        assertTrue(k14.all { it in "0123456789abcdef" })
        assertEquals(k14, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-14:remote", "session-14"))
        assertNotEquals(k14, store.keyOf("plugin-14:remote", "session-15"))
        assertNotEquals(k14, store.keyOf("plugin-15:remote", "session-14"))
        assertTrue(keys.add(k14))
        val k15 = store.keyOf("plugin-15:remote", "session-15")
        assertEquals(64, k15.length)
        assertTrue(k15.all { it in "0123456789abcdef" })
        assertEquals(k15, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-15:remote", "session-15"))
        assertNotEquals(k15, store.keyOf("plugin-15:remote", "session-16"))
        assertNotEquals(k15, store.keyOf("plugin-16:remote", "session-15"))
        assertTrue(keys.add(k15))
        val k16 = store.keyOf("plugin-16:remote", "session-16")
        assertEquals(64, k16.length)
        assertTrue(k16.all { it in "0123456789abcdef" })
        assertEquals(k16, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-16:remote", "session-16"))
        assertNotEquals(k16, store.keyOf("plugin-16:remote", "session-17"))
        assertNotEquals(k16, store.keyOf("plugin-17:remote", "session-16"))
        assertTrue(keys.add(k16))
        val k17 = store.keyOf("plugin-17:remote", "session-17")
        assertEquals(64, k17.length)
        assertTrue(k17.all { it in "0123456789abcdef" })
        assertEquals(k17, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-17:remote", "session-17"))
        assertNotEquals(k17, store.keyOf("plugin-17:remote", "session-18"))
        assertNotEquals(k17, store.keyOf("plugin-18:remote", "session-17"))
        assertTrue(keys.add(k17))
        val k18 = store.keyOf("plugin-18:remote", "session-18")
        assertEquals(64, k18.length)
        assertTrue(k18.all { it in "0123456789abcdef" })
        assertEquals(k18, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-18:remote", "session-18"))
        assertNotEquals(k18, store.keyOf("plugin-18:remote", "session-19"))
        assertNotEquals(k18, store.keyOf("plugin-19:remote", "session-18"))
        assertTrue(keys.add(k18))
        val k19 = store.keyOf("plugin-19:remote", "session-19")
        assertEquals(64, k19.length)
        assertTrue(k19.all { it in "0123456789abcdef" })
        assertEquals(k19, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-19:remote", "session-19"))
        assertNotEquals(k19, store.keyOf("plugin-19:remote", "session-20"))
        assertNotEquals(k19, store.keyOf("plugin-20:remote", "session-19"))
        assertTrue(keys.add(k19))
        val k20 = store.keyOf("plugin-20:remote", "session-20")
        assertEquals(64, k20.length)
        assertTrue(k20.all { it in "0123456789abcdef" })
        assertEquals(k20, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-20:remote", "session-20"))
        assertNotEquals(k20, store.keyOf("plugin-20:remote", "session-21"))
        assertNotEquals(k20, store.keyOf("plugin-21:remote", "session-20"))
        assertTrue(keys.add(k20))
        val k21 = store.keyOf("plugin-21:remote", "session-21")
        assertEquals(64, k21.length)
        assertTrue(k21.all { it in "0123456789abcdef" })
        assertEquals(k21, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-21:remote", "session-21"))
        assertNotEquals(k21, store.keyOf("plugin-21:remote", "session-22"))
        assertNotEquals(k21, store.keyOf("plugin-22:remote", "session-21"))
        assertTrue(keys.add(k21))
        val k22 = store.keyOf("plugin-22:remote", "session-22")
        assertEquals(64, k22.length)
        assertTrue(k22.all { it in "0123456789abcdef" })
        assertEquals(k22, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-22:remote", "session-22"))
        assertNotEquals(k22, store.keyOf("plugin-22:remote", "session-23"))
        assertNotEquals(k22, store.keyOf("plugin-23:remote", "session-22"))
        assertTrue(keys.add(k22))
        val k23 = store.keyOf("plugin-23:remote", "session-23")
        assertEquals(64, k23.length)
        assertTrue(k23.all { it in "0123456789abcdef" })
        assertEquals(k23, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-23:remote", "session-23"))
        assertNotEquals(k23, store.keyOf("plugin-23:remote", "session-24"))
        assertNotEquals(k23, store.keyOf("plugin-24:remote", "session-23"))
        assertTrue(keys.add(k23))
        val k24 = store.keyOf("plugin-24:remote", "session-24")
        assertEquals(64, k24.length)
        assertTrue(k24.all { it in "0123456789abcdef" })
        assertEquals(k24, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-24:remote", "session-24"))
        assertNotEquals(k24, store.keyOf("plugin-24:remote", "session-25"))
        assertNotEquals(k24, store.keyOf("plugin-25:remote", "session-24"))
        assertTrue(keys.add(k24))
        val k25 = store.keyOf("plugin-25:remote", "session-25")
        assertEquals(64, k25.length)
        assertTrue(k25.all { it in "0123456789abcdef" })
        assertEquals(k25, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-25:remote", "session-25"))
        assertNotEquals(k25, store.keyOf("plugin-25:remote", "session-26"))
        assertNotEquals(k25, store.keyOf("plugin-26:remote", "session-25"))
        assertTrue(keys.add(k25))
        val k26 = store.keyOf("plugin-26:remote", "session-26")
        assertEquals(64, k26.length)
        assertTrue(k26.all { it in "0123456789abcdef" })
        assertEquals(k26, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-26:remote", "session-26"))
        assertNotEquals(k26, store.keyOf("plugin-26:remote", "session-27"))
        assertNotEquals(k26, store.keyOf("plugin-27:remote", "session-26"))
        assertTrue(keys.add(k26))
        val k27 = store.keyOf("plugin-27:remote", "session-27")
        assertEquals(64, k27.length)
        assertTrue(k27.all { it in "0123456789abcdef" })
        assertEquals(k27, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-27:remote", "session-27"))
        assertNotEquals(k27, store.keyOf("plugin-27:remote", "session-28"))
        assertNotEquals(k27, store.keyOf("plugin-28:remote", "session-27"))
        assertTrue(keys.add(k27))
        val k28 = store.keyOf("plugin-28:remote", "session-28")
        assertEquals(64, k28.length)
        assertTrue(k28.all { it in "0123456789abcdef" })
        assertEquals(k28, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-28:remote", "session-28"))
        assertNotEquals(k28, store.keyOf("plugin-28:remote", "session-29"))
        assertNotEquals(k28, store.keyOf("plugin-29:remote", "session-28"))
        assertTrue(keys.add(k28))
        val k29 = store.keyOf("plugin-29:remote", "session-29")
        assertEquals(64, k29.length)
        assertTrue(k29.all { it in "0123456789abcdef" })
        assertEquals(k29, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-29:remote", "session-29"))
        assertNotEquals(k29, store.keyOf("plugin-29:remote", "session-30"))
        assertNotEquals(k29, store.keyOf("plugin-30:remote", "session-29"))
        assertTrue(keys.add(k29))
        val k30 = store.keyOf("plugin-30:remote", "session-30")
        assertEquals(64, k30.length)
        assertTrue(k30.all { it in "0123456789abcdef" })
        assertEquals(k30, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-30:remote", "session-30"))
        assertNotEquals(k30, store.keyOf("plugin-30:remote", "session-31"))
        assertNotEquals(k30, store.keyOf("plugin-31:remote", "session-30"))
        assertTrue(keys.add(k30))
        val k31 = store.keyOf("plugin-31:remote", "session-31")
        assertEquals(64, k31.length)
        assertTrue(k31.all { it in "0123456789abcdef" })
        assertEquals(k31, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-31:remote", "session-31"))
        assertNotEquals(k31, store.keyOf("plugin-31:remote", "session-32"))
        assertNotEquals(k31, store.keyOf("plugin-32:remote", "session-31"))
        assertTrue(keys.add(k31))
        val k32 = store.keyOf("plugin-32:remote", "session-32")
        assertEquals(64, k32.length)
        assertTrue(k32.all { it in "0123456789abcdef" })
        assertEquals(k32, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-32:remote", "session-32"))
        assertNotEquals(k32, store.keyOf("plugin-32:remote", "session-33"))
        assertNotEquals(k32, store.keyOf("plugin-33:remote", "session-32"))
        assertTrue(keys.add(k32))
        val k33 = store.keyOf("plugin-33:remote", "session-33")
        assertEquals(64, k33.length)
        assertTrue(k33.all { it in "0123456789abcdef" })
        assertEquals(k33, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-33:remote", "session-33"))
        assertNotEquals(k33, store.keyOf("plugin-33:remote", "session-34"))
        assertNotEquals(k33, store.keyOf("plugin-34:remote", "session-33"))
        assertTrue(keys.add(k33))
        val k34 = store.keyOf("plugin-34:remote", "session-34")
        assertEquals(64, k34.length)
        assertTrue(k34.all { it in "0123456789abcdef" })
        assertEquals(k34, PluginSessionWorkflowMessageStore(dir).keyOf("plugin-34:remote", "session-34"))
        assertNotEquals(k34, store.keyOf("plugin-34:remote", "session-35"))
        assertNotEquals(k34, store.keyOf("plugin-35:remote", "session-34"))
        assertTrue(keys.add(k34))
        assertEquals(35, keys.size)
    }

    @Test
    fun upsertMatrix_replacesByIdAndPreservesInsertionOrder(): Unit = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        store.upsert("p:remote", "s", testUiMessage(id = "id-0", role = MessageRole.USER, content = "v0-0", timestamp = 0L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-1", role = MessageRole.USER, content = "v0-1", timestamp = 1L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-2", role = MessageRole.USER, content = "v0-2", timestamp = 2L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-3", role = MessageRole.USER, content = "v0-3", timestamp = 3L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-4", role = MessageRole.USER, content = "v0-4", timestamp = 4L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-5", role = MessageRole.USER, content = "v0-5", timestamp = 5L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-6", role = MessageRole.USER, content = "v0-6", timestamp = 6L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-7", role = MessageRole.USER, content = "v0-7", timestamp = 7L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-8", role = MessageRole.USER, content = "v0-8", timestamp = 8L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-9", role = MessageRole.USER, content = "v0-9", timestamp = 9L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-10", role = MessageRole.USER, content = "v0-10", timestamp = 10L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-11", role = MessageRole.USER, content = "v0-11", timestamp = 11L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-12", role = MessageRole.USER, content = "v0-12", timestamp = 12L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-13", role = MessageRole.USER, content = "v0-13", timestamp = 13L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-14", role = MessageRole.USER, content = "v0-14", timestamp = 14L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-15", role = MessageRole.USER, content = "v0-15", timestamp = 15L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-16", role = MessageRole.USER, content = "v0-16", timestamp = 16L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-17", role = MessageRole.USER, content = "v0-17", timestamp = 17L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-18", role = MessageRole.USER, content = "v0-18", timestamp = 18L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-19", role = MessageRole.USER, content = "v0-19", timestamp = 19L))
        assertEquals(20, store.load("p:remote", "s").size)
        store.upsert("p:remote", "s", testUiMessage(id = "id-0", role = MessageRole.ASSISTANT, content = "v1-0", timestamp = 100L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-1", role = MessageRole.ASSISTANT, content = "v1-1", timestamp = 101L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-2", role = MessageRole.ASSISTANT, content = "v1-2", timestamp = 102L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-3", role = MessageRole.ASSISTANT, content = "v1-3", timestamp = 103L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-4", role = MessageRole.ASSISTANT, content = "v1-4", timestamp = 104L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-5", role = MessageRole.ASSISTANT, content = "v1-5", timestamp = 105L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-6", role = MessageRole.ASSISTANT, content = "v1-6", timestamp = 106L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-7", role = MessageRole.ASSISTANT, content = "v1-7", timestamp = 107L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-8", role = MessageRole.ASSISTANT, content = "v1-8", timestamp = 108L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-9", role = MessageRole.ASSISTANT, content = "v1-9", timestamp = 109L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-10", role = MessageRole.ASSISTANT, content = "v1-10", timestamp = 110L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-11", role = MessageRole.ASSISTANT, content = "v1-11", timestamp = 111L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-12", role = MessageRole.ASSISTANT, content = "v1-12", timestamp = 112L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-13", role = MessageRole.ASSISTANT, content = "v1-13", timestamp = 113L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-14", role = MessageRole.ASSISTANT, content = "v1-14", timestamp = 114L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-15", role = MessageRole.ASSISTANT, content = "v1-15", timestamp = 115L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-16", role = MessageRole.ASSISTANT, content = "v1-16", timestamp = 116L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-17", role = MessageRole.ASSISTANT, content = "v1-17", timestamp = 117L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-18", role = MessageRole.ASSISTANT, content = "v1-18", timestamp = 118L))
        store.upsert("p:remote", "s", testUiMessage(id = "id-19", role = MessageRole.ASSISTANT, content = "v1-19", timestamp = 119L))
        val reloaded = PluginSessionWorkflowMessageStore(dir).load("p:remote", "s")
        assertEquals(20, reloaded.size)
        assertEquals("id-0", reloaded[0].id)
        assertEquals("v1-0", reloaded[0].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[0].role)
        assertEquals(100L, reloaded[0].timestamp)
        assertEquals("id-1", reloaded[1].id)
        assertEquals("v1-1", reloaded[1].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[1].role)
        assertEquals(101L, reloaded[1].timestamp)
        assertEquals("id-2", reloaded[2].id)
        assertEquals("v1-2", reloaded[2].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[2].role)
        assertEquals(102L, reloaded[2].timestamp)
        assertEquals("id-3", reloaded[3].id)
        assertEquals("v1-3", reloaded[3].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[3].role)
        assertEquals(103L, reloaded[3].timestamp)
        assertEquals("id-4", reloaded[4].id)
        assertEquals("v1-4", reloaded[4].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[4].role)
        assertEquals(104L, reloaded[4].timestamp)
        assertEquals("id-5", reloaded[5].id)
        assertEquals("v1-5", reloaded[5].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[5].role)
        assertEquals(105L, reloaded[5].timestamp)
        assertEquals("id-6", reloaded[6].id)
        assertEquals("v1-6", reloaded[6].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[6].role)
        assertEquals(106L, reloaded[6].timestamp)
        assertEquals("id-7", reloaded[7].id)
        assertEquals("v1-7", reloaded[7].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[7].role)
        assertEquals(107L, reloaded[7].timestamp)
        assertEquals("id-8", reloaded[8].id)
        assertEquals("v1-8", reloaded[8].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[8].role)
        assertEquals(108L, reloaded[8].timestamp)
        assertEquals("id-9", reloaded[9].id)
        assertEquals("v1-9", reloaded[9].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[9].role)
        assertEquals(109L, reloaded[9].timestamp)
        assertEquals("id-10", reloaded[10].id)
        assertEquals("v1-10", reloaded[10].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[10].role)
        assertEquals(110L, reloaded[10].timestamp)
        assertEquals("id-11", reloaded[11].id)
        assertEquals("v1-11", reloaded[11].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[11].role)
        assertEquals(111L, reloaded[11].timestamp)
        assertEquals("id-12", reloaded[12].id)
        assertEquals("v1-12", reloaded[12].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[12].role)
        assertEquals(112L, reloaded[12].timestamp)
        assertEquals("id-13", reloaded[13].id)
        assertEquals("v1-13", reloaded[13].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[13].role)
        assertEquals(113L, reloaded[13].timestamp)
        assertEquals("id-14", reloaded[14].id)
        assertEquals("v1-14", reloaded[14].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[14].role)
        assertEquals(114L, reloaded[14].timestamp)
        assertEquals("id-15", reloaded[15].id)
        assertEquals("v1-15", reloaded[15].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[15].role)
        assertEquals(115L, reloaded[15].timestamp)
        assertEquals("id-16", reloaded[16].id)
        assertEquals("v1-16", reloaded[16].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[16].role)
        assertEquals(116L, reloaded[16].timestamp)
        assertEquals("id-17", reloaded[17].id)
        assertEquals("v1-17", reloaded[17].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[17].role)
        assertEquals(117L, reloaded[17].timestamp)
        assertEquals("id-18", reloaded[18].id)
        assertEquals("v1-18", reloaded[18].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[18].role)
        assertEquals(118L, reloaded[18].timestamp)
        assertEquals("id-19", reloaded[19].id)
        assertEquals("v1-19", reloaded[19].content)
        assertEquals(MessageRole.ASSISTANT, reloaded[19].role)
        assertEquals(119L, reloaded[19].timestamp)
    }

    @Test
    fun deleteAndPluginCleanupMatrix_onlyRemovesTargetFiles(): Unit = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        store.upsert("alpha:remote", "s-1", testUiMessage(id = "alpha-1", content = "alpha-1"))
        store.upsert("alpha:remote", "s-2", testUiMessage(id = "alpha-2", content = "alpha-2"))
        store.upsert("alpha:remote", "s-3", testUiMessage(id = "alpha-3", content = "alpha-3"))
        store.upsert("alpha:remote", "s-4", testUiMessage(id = "alpha-4", content = "alpha-4"))
        store.upsert("alpha:remote", "s-5", testUiMessage(id = "alpha-5", content = "alpha-5"))
        store.upsert("alpha:remote", "s-6", testUiMessage(id = "alpha-6", content = "alpha-6"))
        store.upsert("alpha:remote", "s-7", testUiMessage(id = "alpha-7", content = "alpha-7"))
        store.upsert("beta:remote", "s-1", testUiMessage(id = "beta-1", content = "beta-1"))
        store.upsert("beta:remote", "s-2", testUiMessage(id = "beta-2", content = "beta-2"))
        store.upsert("beta:remote", "s-3", testUiMessage(id = "beta-3", content = "beta-3"))
        store.upsert("beta:remote", "s-4", testUiMessage(id = "beta-4", content = "beta-4"))
        store.upsert("beta:remote", "s-5", testUiMessage(id = "beta-5", content = "beta-5"))
        store.upsert("beta:remote", "s-6", testUiMessage(id = "beta-6", content = "beta-6"))
        store.upsert("beta:remote", "s-7", testUiMessage(id = "beta-7", content = "beta-7"))
        store.upsert("gamma:remote", "s-1", testUiMessage(id = "gamma-1", content = "gamma-1"))
        store.upsert("gamma:remote", "s-2", testUiMessage(id = "gamma-2", content = "gamma-2"))
        store.upsert("gamma:remote", "s-3", testUiMessage(id = "gamma-3", content = "gamma-3"))
        store.upsert("gamma:remote", "s-4", testUiMessage(id = "gamma-4", content = "gamma-4"))
        store.upsert("gamma:remote", "s-5", testUiMessage(id = "gamma-5", content = "gamma-5"))
        store.upsert("gamma:remote", "s-6", testUiMessage(id = "gamma-6", content = "gamma-6"))
        store.upsert("gamma:remote", "s-7", testUiMessage(id = "gamma-7", content = "gamma-7"))
        store.delete("alpha:remote", "s-1")
        assertTrue(store.load("alpha:remote", "s-1").isEmpty())
        assertEquals(0, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-1").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-2").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-3").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-4").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-5").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-6").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-7").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-1").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-2").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-3").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-4").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-5").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-6").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-7").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-1").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-2").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-3").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-4").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-5").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-6").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-7").size)
        val malformed = File(dir, "not-a-valid-envelope.json")
        malformed.writeText("{broken")
        store.deleteByPlugin("beta")
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-2").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-3").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-4").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-5").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-6").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("alpha:remote", "s-7").size)
        assertEquals(0, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-1").size)
        assertEquals(0, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-2").size)
        assertEquals(0, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-3").size)
        assertEquals(0, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-4").size)
        assertEquals(0, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-5").size)
        assertEquals(0, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-6").size)
        assertEquals(0, PluginSessionWorkflowMessageStore(dir).load("beta:remote", "s-7").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-1").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-2").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-3").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-4").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-5").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-6").size)
        assertEquals(1, PluginSessionWorkflowMessageStore(dir).load("gamma:remote", "s-7").size)
        assertTrue(malformed.exists())
        store.deleteByPlugin(" ")
        assertEquals(1, store.load("gamma:remote", "s-1").size)
        store.deleteByPlugin("gamma")
        assertTrue(store.load("gamma:remote", "s-1").isEmpty())
        store.deleteByPlugin("alpha")
        assertTrue(malformed.exists())
        assertTrue(dir.exists())
        malformed.delete()
        assertTrue(dir.exists())
    }

    @Test
    fun legacyArrayFormatAndCorruptFallback_areHandled(): Unit = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        dir.mkdirs()
        val legacyFile = File(dir, store.keyOf("legacy:remote", "s1") + ".json")
        legacyFile.writeText("""[{"id":"legacy-1","role":"USER","content":"old","timestamp":5,"isError":false},{"id":"legacy-2","role":"ASSISTANT","content":"answer","timestamp":6,"reasoning":"why"}]""")
        val legacy = PluginSessionWorkflowMessageStore(dir).load("legacy:remote", "s1")
        assertEquals(listOf("legacy-1", "legacy-2"), legacy.map { it.id })
        assertEquals(MessageRole.USER, legacy[0].role)
        assertEquals("old", legacy[0].content)
        assertEquals(5L, legacy[0].timestamp)
        assertEquals("answer", legacy[1].content)
        assertEquals("why", legacy[1].reasoning)
        store.upsert("legacy:remote", "s1", testUiMessage(id = "legacy-3", content = "new"))
        assertEquals(listOf("legacy-1", "legacy-2", "legacy-3"), store.load("legacy:remote", "s1").map { it.id })
        val corrupt = File(dir, store.keyOf("bad:remote", "s1") + ".json")
        corrupt.writeText("not json at all")
        assertTrue(store.load("bad:remote", "s1").isEmpty())
        store.upsert("bad:remote", "s1", testUiMessage(id = "recovered", content = "ok"))
        assertEquals(listOf("recovered"), store.load("bad:remote", "s1").map { it.id })
        val badRole = File(dir, store.keyOf("badrole:remote", "s1") + ".json")
        badRole.writeText("""[{"id":"x","role":"UNKNOWN_ROLE","content":"c","timestamp":2}]""")
        assertEquals(MessageRole.ASSISTANT, store.load("badrole:remote", "s1").single().role)
        val unknownEnvelope = File(dir, store.keyOf("unknown:remote", "s1") + ".json")
        unknownEnvelope.writeText("""{"sourceKey":"x","sessionId":"y","messages":[],"futureField":123}""")
        assertTrue(store.load("unknown:remote", "s1").isEmpty())
        assertTrue(store.load("missing:remote", "none").isEmpty())
        store.delete("missing:remote", "none")
    }

    @Test
    fun mergeMatrix_dedupsIdsAndRoleSignaturesAndHandlesUsers(): Unit {
        run {
            val replay = listOf(AgentUIMessage(id = "r-0", role = MessageRole.USER, content = "text-0", timestamp = 0L))
            val persisted = listOf(AgentUIMessage(id = "p-0", role = MessageRole.USER, content = "  text-0  ", timestamp = 1L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-0", merged.single().id)
            assertTrue(merged.none { it.id == "p-0" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-1", role = MessageRole.ASSISTANT, content = "text-1", timestamp = 1L))
            val persisted = listOf(AgentUIMessage(id = "p-1", role = MessageRole.ASSISTANT, content = "  text-1  ", timestamp = 2L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-1", merged.single().id)
            assertTrue(merged.none { it.id == "p-1" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-2", role = MessageRole.TOOL, content = "text-2", timestamp = 2L))
            val persisted = listOf(AgentUIMessage(id = "p-2", role = MessageRole.TOOL, content = "  text-2  ", timestamp = 3L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-2", merged.single().id)
            assertTrue(merged.none { it.id == "p-2" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-3", role = MessageRole.USER, content = "text-3", timestamp = 3L))
            val persisted = listOf(AgentUIMessage(id = "p-3", role = MessageRole.USER, content = "  text-3  ", timestamp = 4L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-3", merged.single().id)
            assertTrue(merged.none { it.id == "p-3" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-4", role = MessageRole.ASSISTANT, content = "text-4", timestamp = 4L))
            val persisted = listOf(AgentUIMessage(id = "p-4", role = MessageRole.ASSISTANT, content = "  text-4  ", timestamp = 5L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-4", merged.single().id)
            assertTrue(merged.none { it.id == "p-4" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-5", role = MessageRole.TOOL, content = "text-5", timestamp = 5L))
            val persisted = listOf(AgentUIMessage(id = "p-5", role = MessageRole.TOOL, content = "  text-5  ", timestamp = 6L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-5", merged.single().id)
            assertTrue(merged.none { it.id == "p-5" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-6", role = MessageRole.USER, content = "text-6", timestamp = 6L))
            val persisted = listOf(AgentUIMessage(id = "p-6", role = MessageRole.USER, content = "  text-6  ", timestamp = 7L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-6", merged.single().id)
            assertTrue(merged.none { it.id == "p-6" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-7", role = MessageRole.ASSISTANT, content = "text-7", timestamp = 7L))
            val persisted = listOf(AgentUIMessage(id = "p-7", role = MessageRole.ASSISTANT, content = "  text-7  ", timestamp = 8L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-7", merged.single().id)
            assertTrue(merged.none { it.id == "p-7" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-8", role = MessageRole.TOOL, content = "text-8", timestamp = 8L))
            val persisted = listOf(AgentUIMessage(id = "p-8", role = MessageRole.TOOL, content = "  text-8  ", timestamp = 9L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-8", merged.single().id)
            assertTrue(merged.none { it.id == "p-8" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-9", role = MessageRole.USER, content = "text-9", timestamp = 9L))
            val persisted = listOf(AgentUIMessage(id = "p-9", role = MessageRole.USER, content = "  text-9  ", timestamp = 10L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-9", merged.single().id)
            assertTrue(merged.none { it.id == "p-9" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-10", role = MessageRole.ASSISTANT, content = "text-10", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "p-10", role = MessageRole.ASSISTANT, content = "  text-10  ", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-10", merged.single().id)
            assertTrue(merged.none { it.id == "p-10" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-11", role = MessageRole.TOOL, content = "text-11", timestamp = 11L))
            val persisted = listOf(AgentUIMessage(id = "p-11", role = MessageRole.TOOL, content = "  text-11  ", timestamp = 12L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-11", merged.single().id)
            assertTrue(merged.none { it.id == "p-11" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-12", role = MessageRole.USER, content = "text-12", timestamp = 12L))
            val persisted = listOf(AgentUIMessage(id = "p-12", role = MessageRole.USER, content = "  text-12  ", timestamp = 13L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-12", merged.single().id)
            assertTrue(merged.none { it.id == "p-12" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-13", role = MessageRole.ASSISTANT, content = "text-13", timestamp = 13L))
            val persisted = listOf(AgentUIMessage(id = "p-13", role = MessageRole.ASSISTANT, content = "  text-13  ", timestamp = 14L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-13", merged.single().id)
            assertTrue(merged.none { it.id == "p-13" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-14", role = MessageRole.TOOL, content = "text-14", timestamp = 14L))
            val persisted = listOf(AgentUIMessage(id = "p-14", role = MessageRole.TOOL, content = "  text-14  ", timestamp = 15L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-14", merged.single().id)
            assertTrue(merged.none { it.id == "p-14" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-15", role = MessageRole.USER, content = "text-15", timestamp = 15L))
            val persisted = listOf(AgentUIMessage(id = "p-15", role = MessageRole.USER, content = "  text-15  ", timestamp = 16L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-15", merged.single().id)
            assertTrue(merged.none { it.id == "p-15" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-16", role = MessageRole.ASSISTANT, content = "text-16", timestamp = 16L))
            val persisted = listOf(AgentUIMessage(id = "p-16", role = MessageRole.ASSISTANT, content = "  text-16  ", timestamp = 17L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-16", merged.single().id)
            assertTrue(merged.none { it.id == "p-16" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-17", role = MessageRole.TOOL, content = "text-17", timestamp = 17L))
            val persisted = listOf(AgentUIMessage(id = "p-17", role = MessageRole.TOOL, content = "  text-17  ", timestamp = 18L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-17", merged.single().id)
            assertTrue(merged.none { it.id == "p-17" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-18", role = MessageRole.USER, content = "text-18", timestamp = 18L))
            val persisted = listOf(AgentUIMessage(id = "p-18", role = MessageRole.USER, content = "  text-18  ", timestamp = 19L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-18", merged.single().id)
            assertTrue(merged.none { it.id == "p-18" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-19", role = MessageRole.ASSISTANT, content = "text-19", timestamp = 19L))
            val persisted = listOf(AgentUIMessage(id = "p-19", role = MessageRole.ASSISTANT, content = "  text-19  ", timestamp = 20L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-19", merged.single().id)
            assertTrue(merged.none { it.id == "p-19" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-20", role = MessageRole.TOOL, content = "text-20", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "p-20", role = MessageRole.TOOL, content = "  text-20  ", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-20", merged.single().id)
            assertTrue(merged.none { it.id == "p-20" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-21", role = MessageRole.USER, content = "text-21", timestamp = 21L))
            val persisted = listOf(AgentUIMessage(id = "p-21", role = MessageRole.USER, content = "  text-21  ", timestamp = 22L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-21", merged.single().id)
            assertTrue(merged.none { it.id == "p-21" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-22", role = MessageRole.ASSISTANT, content = "text-22", timestamp = 22L))
            val persisted = listOf(AgentUIMessage(id = "p-22", role = MessageRole.ASSISTANT, content = "  text-22  ", timestamp = 23L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-22", merged.single().id)
            assertTrue(merged.none { it.id == "p-22" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-23", role = MessageRole.TOOL, content = "text-23", timestamp = 23L))
            val persisted = listOf(AgentUIMessage(id = "p-23", role = MessageRole.TOOL, content = "  text-23  ", timestamp = 24L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-23", merged.single().id)
            assertTrue(merged.none { it.id == "p-23" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-24", role = MessageRole.USER, content = "text-24", timestamp = 24L))
            val persisted = listOf(AgentUIMessage(id = "p-24", role = MessageRole.USER, content = "  text-24  ", timestamp = 25L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-24", merged.single().id)
            assertTrue(merged.none { it.id == "p-24" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-25", role = MessageRole.ASSISTANT, content = "text-25", timestamp = 25L))
            val persisted = listOf(AgentUIMessage(id = "p-25", role = MessageRole.ASSISTANT, content = "  text-25  ", timestamp = 26L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-25", merged.single().id)
            assertTrue(merged.none { it.id == "p-25" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-26", role = MessageRole.TOOL, content = "text-26", timestamp = 26L))
            val persisted = listOf(AgentUIMessage(id = "p-26", role = MessageRole.TOOL, content = "  text-26  ", timestamp = 27L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-26", merged.single().id)
            assertTrue(merged.none { it.id == "p-26" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-27", role = MessageRole.USER, content = "text-27", timestamp = 27L))
            val persisted = listOf(AgentUIMessage(id = "p-27", role = MessageRole.USER, content = "  text-27  ", timestamp = 28L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-27", merged.single().id)
            assertTrue(merged.none { it.id == "p-27" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-28", role = MessageRole.ASSISTANT, content = "text-28", timestamp = 28L))
            val persisted = listOf(AgentUIMessage(id = "p-28", role = MessageRole.ASSISTANT, content = "  text-28  ", timestamp = 29L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-28", merged.single().id)
            assertTrue(merged.none { it.id == "p-28" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-29", role = MessageRole.TOOL, content = "text-29", timestamp = 29L))
            val persisted = listOf(AgentUIMessage(id = "p-29", role = MessageRole.TOOL, content = "  text-29  ", timestamp = 30L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-29", merged.single().id)
            assertTrue(merged.none { it.id == "p-29" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-30", role = MessageRole.USER, content = "text-30", timestamp = 30L))
            val persisted = listOf(AgentUIMessage(id = "p-30", role = MessageRole.USER, content = "  text-30  ", timestamp = 31L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-30", merged.single().id)
            assertTrue(merged.none { it.id == "p-30" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-31", role = MessageRole.ASSISTANT, content = "text-31", timestamp = 31L))
            val persisted = listOf(AgentUIMessage(id = "p-31", role = MessageRole.ASSISTANT, content = "  text-31  ", timestamp = 32L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-31", merged.single().id)
            assertTrue(merged.none { it.id == "p-31" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-32", role = MessageRole.TOOL, content = "text-32", timestamp = 32L))
            val persisted = listOf(AgentUIMessage(id = "p-32", role = MessageRole.TOOL, content = "  text-32  ", timestamp = 33L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-32", merged.single().id)
            assertTrue(merged.none { it.id == "p-32" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-33", role = MessageRole.USER, content = "text-33", timestamp = 33L))
            val persisted = listOf(AgentUIMessage(id = "p-33", role = MessageRole.USER, content = "  text-33  ", timestamp = 34L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-33", merged.single().id)
            assertTrue(merged.none { it.id == "p-33" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-34", role = MessageRole.ASSISTANT, content = "text-34", timestamp = 34L))
            val persisted = listOf(AgentUIMessage(id = "p-34", role = MessageRole.ASSISTANT, content = "  text-34  ", timestamp = 35L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-34", merged.single().id)
            assertTrue(merged.none { it.id == "p-34" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-35", role = MessageRole.TOOL, content = "text-35", timestamp = 35L))
            val persisted = listOf(AgentUIMessage(id = "p-35", role = MessageRole.TOOL, content = "  text-35  ", timestamp = 36L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-35", merged.single().id)
            assertTrue(merged.none { it.id == "p-35" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-36", role = MessageRole.USER, content = "text-36", timestamp = 36L))
            val persisted = listOf(AgentUIMessage(id = "p-36", role = MessageRole.USER, content = "  text-36  ", timestamp = 37L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-36", merged.single().id)
            assertTrue(merged.none { it.id == "p-36" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-37", role = MessageRole.ASSISTANT, content = "text-37", timestamp = 37L))
            val persisted = listOf(AgentUIMessage(id = "p-37", role = MessageRole.ASSISTANT, content = "  text-37  ", timestamp = 38L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-37", merged.single().id)
            assertTrue(merged.none { it.id == "p-37" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-38", role = MessageRole.TOOL, content = "text-38", timestamp = 38L))
            val persisted = listOf(AgentUIMessage(id = "p-38", role = MessageRole.TOOL, content = "  text-38  ", timestamp = 39L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-38", merged.single().id)
            assertTrue(merged.none { it.id == "p-38" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "r-39", role = MessageRole.USER, content = "text-39", timestamp = 39L))
            val persisted = listOf(AgentUIMessage(id = "p-39", role = MessageRole.USER, content = "  text-39  ", timestamp = 40L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("r-39", merged.single().id)
            assertTrue(merged.none { it.id == "p-39" })
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-0", role = MessageRole.USER, content = "same-0", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-0", role = MessageRole.USER, content = "same-0", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-0", merged.single().id)
            assertEquals("same-0", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-1", role = MessageRole.ASSISTANT, content = "same-1", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-1", role = MessageRole.ASSISTANT, content = "same-1", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-1", merged.single().id)
            assertEquals("same-1", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-2", role = MessageRole.TOOL, content = "same-2", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-2", role = MessageRole.TOOL, content = "same-2", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-2", merged.single().id)
            assertEquals("same-2", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-3", role = MessageRole.USER, content = "same-3", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-3", role = MessageRole.USER, content = "same-3", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-3", merged.single().id)
            assertEquals("same-3", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-4", role = MessageRole.ASSISTANT, content = "same-4", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-4", role = MessageRole.ASSISTANT, content = "same-4", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-4", merged.single().id)
            assertEquals("same-4", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-5", role = MessageRole.TOOL, content = "same-5", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-5", role = MessageRole.TOOL, content = "same-5", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-5", merged.single().id)
            assertEquals("same-5", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-6", role = MessageRole.USER, content = "same-6", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-6", role = MessageRole.USER, content = "same-6", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-6", merged.single().id)
            assertEquals("same-6", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-7", role = MessageRole.ASSISTANT, content = "same-7", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-7", role = MessageRole.ASSISTANT, content = "same-7", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-7", merged.single().id)
            assertEquals("same-7", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-8", role = MessageRole.TOOL, content = "same-8", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-8", role = MessageRole.TOOL, content = "same-8", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-8", merged.single().id)
            assertEquals("same-8", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-9", role = MessageRole.USER, content = "same-9", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-9", role = MessageRole.USER, content = "same-9", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-9", merged.single().id)
            assertEquals("same-9", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-10", role = MessageRole.ASSISTANT, content = "same-10", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-10", role = MessageRole.ASSISTANT, content = "same-10", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-10", merged.single().id)
            assertEquals("same-10", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-11", role = MessageRole.TOOL, content = "same-11", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-11", role = MessageRole.TOOL, content = "same-11", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-11", merged.single().id)
            assertEquals("same-11", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-12", role = MessageRole.USER, content = "same-12", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-12", role = MessageRole.USER, content = "same-12", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-12", merged.single().id)
            assertEquals("same-12", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-13", role = MessageRole.ASSISTANT, content = "same-13", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-13", role = MessageRole.ASSISTANT, content = "same-13", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-13", merged.single().id)
            assertEquals("same-13", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-14", role = MessageRole.TOOL, content = "same-14", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-14", role = MessageRole.TOOL, content = "same-14", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-14", merged.single().id)
            assertEquals("same-14", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-15", role = MessageRole.USER, content = "same-15", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-15", role = MessageRole.USER, content = "same-15", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-15", merged.single().id)
            assertEquals("same-15", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-16", role = MessageRole.ASSISTANT, content = "same-16", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-16", role = MessageRole.ASSISTANT, content = "same-16", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-16", merged.single().id)
            assertEquals("same-16", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-17", role = MessageRole.TOOL, content = "same-17", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-17", role = MessageRole.TOOL, content = "same-17", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-17", merged.single().id)
            assertEquals("same-17", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-18", role = MessageRole.USER, content = "same-18", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-18", role = MessageRole.USER, content = "same-18", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-18", merged.single().id)
            assertEquals("same-18", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-19", role = MessageRole.ASSISTANT, content = "same-19", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-19", role = MessageRole.ASSISTANT, content = "same-19", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-19", merged.single().id)
            assertEquals("same-19", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-20", role = MessageRole.TOOL, content = "same-20", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-20", role = MessageRole.TOOL, content = "same-20", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-20", merged.single().id)
            assertEquals("same-20", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-21", role = MessageRole.USER, content = "same-21", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-21", role = MessageRole.USER, content = "same-21", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-21", merged.single().id)
            assertEquals("same-21", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-22", role = MessageRole.ASSISTANT, content = "same-22", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-22", role = MessageRole.ASSISTANT, content = "same-22", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-22", merged.single().id)
            assertEquals("same-22", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-23", role = MessageRole.TOOL, content = "same-23", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-23", role = MessageRole.TOOL, content = "same-23", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-23", merged.single().id)
            assertEquals("same-23", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-24", role = MessageRole.USER, content = "same-24", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-24", role = MessageRole.USER, content = "same-24", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-24", merged.single().id)
            assertEquals("same-24", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-25", role = MessageRole.ASSISTANT, content = "same-25", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-25", role = MessageRole.ASSISTANT, content = "same-25", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-25", merged.single().id)
            assertEquals("same-25", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-26", role = MessageRole.TOOL, content = "same-26", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-26", role = MessageRole.TOOL, content = "same-26", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-26", merged.single().id)
            assertEquals("same-26", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-27", role = MessageRole.USER, content = "same-27", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-27", role = MessageRole.USER, content = "same-27", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-27", merged.single().id)
            assertEquals("same-27", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-28", role = MessageRole.ASSISTANT, content = "same-28", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-28", role = MessageRole.ASSISTANT, content = "same-28", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-28", merged.single().id)
            assertEquals("same-28", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "rr-29", role = MessageRole.TOOL, content = "same-29", timestamp = 10L))
            val persisted = listOf(AgentUIMessage(id = "pp-29", role = MessageRole.TOOL, content = "same-29", timestamp = 11L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(1, merged.size)
            assertEquals("rr-29", merged.single().id)
            assertEquals("same-29", merged.single().content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-0", role = MessageRole.ASSISTANT, content = "base-0", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-0", role = MessageRole.ASSISTANT, content = "extra-0", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-0", "extra-0"), merged.map { it.id })
            assertEquals("base-0", merged[0].content)
            assertEquals("extra-0", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-1", role = MessageRole.ASSISTANT, content = "base-1", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-1", role = MessageRole.ASSISTANT, content = "extra-1", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-1", "extra-1"), merged.map { it.id })
            assertEquals("base-1", merged[0].content)
            assertEquals("extra-1", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-2", role = MessageRole.ASSISTANT, content = "base-2", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-2", role = MessageRole.ASSISTANT, content = "extra-2", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-2", "extra-2"), merged.map { it.id })
            assertEquals("base-2", merged[0].content)
            assertEquals("extra-2", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-3", role = MessageRole.ASSISTANT, content = "base-3", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-3", role = MessageRole.ASSISTANT, content = "extra-3", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-3", "extra-3"), merged.map { it.id })
            assertEquals("base-3", merged[0].content)
            assertEquals("extra-3", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-4", role = MessageRole.ASSISTANT, content = "base-4", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-4", role = MessageRole.ASSISTANT, content = "extra-4", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-4", "extra-4"), merged.map { it.id })
            assertEquals("base-4", merged[0].content)
            assertEquals("extra-4", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-5", role = MessageRole.ASSISTANT, content = "base-5", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-5", role = MessageRole.ASSISTANT, content = "extra-5", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-5", "extra-5"), merged.map { it.id })
            assertEquals("base-5", merged[0].content)
            assertEquals("extra-5", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-6", role = MessageRole.ASSISTANT, content = "base-6", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-6", role = MessageRole.ASSISTANT, content = "extra-6", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-6", "extra-6"), merged.map { it.id })
            assertEquals("base-6", merged[0].content)
            assertEquals("extra-6", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-7", role = MessageRole.ASSISTANT, content = "base-7", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-7", role = MessageRole.ASSISTANT, content = "extra-7", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-7", "extra-7"), merged.map { it.id })
            assertEquals("base-7", merged[0].content)
            assertEquals("extra-7", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-8", role = MessageRole.ASSISTANT, content = "base-8", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-8", role = MessageRole.ASSISTANT, content = "extra-8", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-8", "extra-8"), merged.map { it.id })
            assertEquals("base-8", merged[0].content)
            assertEquals("extra-8", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-9", role = MessageRole.ASSISTANT, content = "base-9", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-9", role = MessageRole.ASSISTANT, content = "extra-9", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-9", "extra-9"), merged.map { it.id })
            assertEquals("base-9", merged[0].content)
            assertEquals("extra-9", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-10", role = MessageRole.ASSISTANT, content = "base-10", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-10", role = MessageRole.ASSISTANT, content = "extra-10", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-10", "extra-10"), merged.map { it.id })
            assertEquals("base-10", merged[0].content)
            assertEquals("extra-10", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-11", role = MessageRole.ASSISTANT, content = "base-11", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-11", role = MessageRole.ASSISTANT, content = "extra-11", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-11", "extra-11"), merged.map { it.id })
            assertEquals("base-11", merged[0].content)
            assertEquals("extra-11", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-12", role = MessageRole.ASSISTANT, content = "base-12", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-12", role = MessageRole.ASSISTANT, content = "extra-12", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-12", "extra-12"), merged.map { it.id })
            assertEquals("base-12", merged[0].content)
            assertEquals("extra-12", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-13", role = MessageRole.ASSISTANT, content = "base-13", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-13", role = MessageRole.ASSISTANT, content = "extra-13", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-13", "extra-13"), merged.map { it.id })
            assertEquals("base-13", merged[0].content)
            assertEquals("extra-13", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-14", role = MessageRole.ASSISTANT, content = "base-14", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-14", role = MessageRole.ASSISTANT, content = "extra-14", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-14", "extra-14"), merged.map { it.id })
            assertEquals("base-14", merged[0].content)
            assertEquals("extra-14", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-15", role = MessageRole.ASSISTANT, content = "base-15", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-15", role = MessageRole.ASSISTANT, content = "extra-15", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-15", "extra-15"), merged.map { it.id })
            assertEquals("base-15", merged[0].content)
            assertEquals("extra-15", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-16", role = MessageRole.ASSISTANT, content = "base-16", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-16", role = MessageRole.ASSISTANT, content = "extra-16", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-16", "extra-16"), merged.map { it.id })
            assertEquals("base-16", merged[0].content)
            assertEquals("extra-16", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-17", role = MessageRole.ASSISTANT, content = "base-17", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-17", role = MessageRole.ASSISTANT, content = "extra-17", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-17", "extra-17"), merged.map { it.id })
            assertEquals("base-17", merged[0].content)
            assertEquals("extra-17", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-18", role = MessageRole.ASSISTANT, content = "base-18", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-18", role = MessageRole.ASSISTANT, content = "extra-18", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-18", "extra-18"), merged.map { it.id })
            assertEquals("base-18", merged[0].content)
            assertEquals("extra-18", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-19", role = MessageRole.ASSISTANT, content = "base-19", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-19", role = MessageRole.ASSISTANT, content = "extra-19", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-19", "extra-19"), merged.map { it.id })
            assertEquals("base-19", merged[0].content)
            assertEquals("extra-19", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-20", role = MessageRole.ASSISTANT, content = "base-20", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-20", role = MessageRole.ASSISTANT, content = "extra-20", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-20", "extra-20"), merged.map { it.id })
            assertEquals("base-20", merged[0].content)
            assertEquals("extra-20", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-21", role = MessageRole.ASSISTANT, content = "base-21", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-21", role = MessageRole.ASSISTANT, content = "extra-21", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-21", "extra-21"), merged.map { it.id })
            assertEquals("base-21", merged[0].content)
            assertEquals("extra-21", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-22", role = MessageRole.ASSISTANT, content = "base-22", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-22", role = MessageRole.ASSISTANT, content = "extra-22", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-22", "extra-22"), merged.map { it.id })
            assertEquals("base-22", merged[0].content)
            assertEquals("extra-22", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-23", role = MessageRole.ASSISTANT, content = "base-23", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-23", role = MessageRole.ASSISTANT, content = "extra-23", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-23", "extra-23"), merged.map { it.id })
            assertEquals("base-23", merged[0].content)
            assertEquals("extra-23", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-24", role = MessageRole.ASSISTANT, content = "base-24", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-24", role = MessageRole.ASSISTANT, content = "extra-24", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-24", "extra-24"), merged.map { it.id })
            assertEquals("base-24", merged[0].content)
            assertEquals("extra-24", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-25", role = MessageRole.ASSISTANT, content = "base-25", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-25", role = MessageRole.ASSISTANT, content = "extra-25", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-25", "extra-25"), merged.map { it.id })
            assertEquals("base-25", merged[0].content)
            assertEquals("extra-25", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-26", role = MessageRole.ASSISTANT, content = "base-26", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-26", role = MessageRole.ASSISTANT, content = "extra-26", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-26", "extra-26"), merged.map { it.id })
            assertEquals("base-26", merged[0].content)
            assertEquals("extra-26", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-27", role = MessageRole.ASSISTANT, content = "base-27", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-27", role = MessageRole.ASSISTANT, content = "extra-27", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-27", "extra-27"), merged.map { it.id })
            assertEquals("base-27", merged[0].content)
            assertEquals("extra-27", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-28", role = MessageRole.ASSISTANT, content = "base-28", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-28", role = MessageRole.ASSISTANT, content = "extra-28", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-28", "extra-28"), merged.map { it.id })
            assertEquals("base-28", merged[0].content)
            assertEquals("extra-28", merged[1].content)
        }
        run {
            val replay = listOf(AgentUIMessage(id = "base-29", role = MessageRole.ASSISTANT, content = "base-29", timestamp = 20L))
            val persisted = listOf(AgentUIMessage(id = "extra-29", role = MessageRole.ASSISTANT, content = "extra-29", timestamp = 21L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(listOf("base-29", "extra-29"), merged.map { it.id })
            assertEquals("base-29", merged[0].content)
            assertEquals("extra-29", merged[1].content)
        }
    }

    @Test
    fun mergeRegression_userDuplicateWithDifferentIdStaysSingleAndBeforeAssistant(): Unit {
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-0", role = MessageRole.USER, content = "question 0", timestamp = 100L),
                AgentUIMessage(id = "replay-assistant-0", role = MessageRole.ASSISTANT, content = "answer 0", timestamp = 101L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-0", role = MessageRole.USER, content = "question 0", timestamp = 100L),
                AgentUIMessage(id = "persist-assistant-0", role = MessageRole.ASSISTANT, content = "answer 0", timestamp = 101L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 0", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-0", "replay-assistant-0"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-1", role = MessageRole.USER, content = "question 1", timestamp = 101L),
                AgentUIMessage(id = "replay-assistant-1", role = MessageRole.ASSISTANT, content = "answer 1", timestamp = 102L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-1", role = MessageRole.USER, content = "question 1", timestamp = 101L),
                AgentUIMessage(id = "persist-assistant-1", role = MessageRole.ASSISTANT, content = "answer 1", timestamp = 102L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 1", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-1", "replay-assistant-1"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-2", role = MessageRole.USER, content = "question 2", timestamp = 102L),
                AgentUIMessage(id = "replay-assistant-2", role = MessageRole.ASSISTANT, content = "answer 2", timestamp = 103L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-2", role = MessageRole.USER, content = "question 2", timestamp = 102L),
                AgentUIMessage(id = "persist-assistant-2", role = MessageRole.ASSISTANT, content = "answer 2", timestamp = 103L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 2", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-2", "replay-assistant-2"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-3", role = MessageRole.USER, content = "question 3", timestamp = 103L),
                AgentUIMessage(id = "replay-assistant-3", role = MessageRole.ASSISTANT, content = "answer 3", timestamp = 104L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-3", role = MessageRole.USER, content = "question 3", timestamp = 103L),
                AgentUIMessage(id = "persist-assistant-3", role = MessageRole.ASSISTANT, content = "answer 3", timestamp = 104L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 3", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-3", "replay-assistant-3"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-4", role = MessageRole.USER, content = "question 4", timestamp = 104L),
                AgentUIMessage(id = "replay-assistant-4", role = MessageRole.ASSISTANT, content = "answer 4", timestamp = 105L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-4", role = MessageRole.USER, content = "question 4", timestamp = 104L),
                AgentUIMessage(id = "persist-assistant-4", role = MessageRole.ASSISTANT, content = "answer 4", timestamp = 105L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 4", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-4", "replay-assistant-4"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-5", role = MessageRole.USER, content = "question 5", timestamp = 105L),
                AgentUIMessage(id = "replay-assistant-5", role = MessageRole.ASSISTANT, content = "answer 5", timestamp = 106L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-5", role = MessageRole.USER, content = "question 5", timestamp = 105L),
                AgentUIMessage(id = "persist-assistant-5", role = MessageRole.ASSISTANT, content = "answer 5", timestamp = 106L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 5", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-5", "replay-assistant-5"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-6", role = MessageRole.USER, content = "question 6", timestamp = 106L),
                AgentUIMessage(id = "replay-assistant-6", role = MessageRole.ASSISTANT, content = "answer 6", timestamp = 107L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-6", role = MessageRole.USER, content = "question 6", timestamp = 106L),
                AgentUIMessage(id = "persist-assistant-6", role = MessageRole.ASSISTANT, content = "answer 6", timestamp = 107L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 6", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-6", "replay-assistant-6"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-7", role = MessageRole.USER, content = "question 7", timestamp = 107L),
                AgentUIMessage(id = "replay-assistant-7", role = MessageRole.ASSISTANT, content = "answer 7", timestamp = 108L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-7", role = MessageRole.USER, content = "question 7", timestamp = 107L),
                AgentUIMessage(id = "persist-assistant-7", role = MessageRole.ASSISTANT, content = "answer 7", timestamp = 108L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 7", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-7", "replay-assistant-7"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-8", role = MessageRole.USER, content = "question 8", timestamp = 108L),
                AgentUIMessage(id = "replay-assistant-8", role = MessageRole.ASSISTANT, content = "answer 8", timestamp = 109L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-8", role = MessageRole.USER, content = "question 8", timestamp = 108L),
                AgentUIMessage(id = "persist-assistant-8", role = MessageRole.ASSISTANT, content = "answer 8", timestamp = 109L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 8", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-8", "replay-assistant-8"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-9", role = MessageRole.USER, content = "question 9", timestamp = 109L),
                AgentUIMessage(id = "replay-assistant-9", role = MessageRole.ASSISTANT, content = "answer 9", timestamp = 110L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-9", role = MessageRole.USER, content = "question 9", timestamp = 109L),
                AgentUIMessage(id = "persist-assistant-9", role = MessageRole.ASSISTANT, content = "answer 9", timestamp = 110L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 9", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-9", "replay-assistant-9"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-10", role = MessageRole.USER, content = "question 10", timestamp = 110L),
                AgentUIMessage(id = "replay-assistant-10", role = MessageRole.ASSISTANT, content = "answer 10", timestamp = 111L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-10", role = MessageRole.USER, content = "question 10", timestamp = 110L),
                AgentUIMessage(id = "persist-assistant-10", role = MessageRole.ASSISTANT, content = "answer 10", timestamp = 111L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 10", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-10", "replay-assistant-10"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-11", role = MessageRole.USER, content = "question 11", timestamp = 111L),
                AgentUIMessage(id = "replay-assistant-11", role = MessageRole.ASSISTANT, content = "answer 11", timestamp = 112L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-11", role = MessageRole.USER, content = "question 11", timestamp = 111L),
                AgentUIMessage(id = "persist-assistant-11", role = MessageRole.ASSISTANT, content = "answer 11", timestamp = 112L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 11", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-11", "replay-assistant-11"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-12", role = MessageRole.USER, content = "question 12", timestamp = 112L),
                AgentUIMessage(id = "replay-assistant-12", role = MessageRole.ASSISTANT, content = "answer 12", timestamp = 113L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-12", role = MessageRole.USER, content = "question 12", timestamp = 112L),
                AgentUIMessage(id = "persist-assistant-12", role = MessageRole.ASSISTANT, content = "answer 12", timestamp = 113L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 12", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-12", "replay-assistant-12"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-13", role = MessageRole.USER, content = "question 13", timestamp = 113L),
                AgentUIMessage(id = "replay-assistant-13", role = MessageRole.ASSISTANT, content = "answer 13", timestamp = 114L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-13", role = MessageRole.USER, content = "question 13", timestamp = 113L),
                AgentUIMessage(id = "persist-assistant-13", role = MessageRole.ASSISTANT, content = "answer 13", timestamp = 114L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 13", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-13", "replay-assistant-13"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-14", role = MessageRole.USER, content = "question 14", timestamp = 114L),
                AgentUIMessage(id = "replay-assistant-14", role = MessageRole.ASSISTANT, content = "answer 14", timestamp = 115L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-14", role = MessageRole.USER, content = "question 14", timestamp = 114L),
                AgentUIMessage(id = "persist-assistant-14", role = MessageRole.ASSISTANT, content = "answer 14", timestamp = 115L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 14", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-14", "replay-assistant-14"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-15", role = MessageRole.USER, content = "question 15", timestamp = 115L),
                AgentUIMessage(id = "replay-assistant-15", role = MessageRole.ASSISTANT, content = "answer 15", timestamp = 116L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-15", role = MessageRole.USER, content = "question 15", timestamp = 115L),
                AgentUIMessage(id = "persist-assistant-15", role = MessageRole.ASSISTANT, content = "answer 15", timestamp = 116L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 15", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-15", "replay-assistant-15"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-16", role = MessageRole.USER, content = "question 16", timestamp = 116L),
                AgentUIMessage(id = "replay-assistant-16", role = MessageRole.ASSISTANT, content = "answer 16", timestamp = 117L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-16", role = MessageRole.USER, content = "question 16", timestamp = 116L),
                AgentUIMessage(id = "persist-assistant-16", role = MessageRole.ASSISTANT, content = "answer 16", timestamp = 117L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 16", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-16", "replay-assistant-16"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-17", role = MessageRole.USER, content = "question 17", timestamp = 117L),
                AgentUIMessage(id = "replay-assistant-17", role = MessageRole.ASSISTANT, content = "answer 17", timestamp = 118L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-17", role = MessageRole.USER, content = "question 17", timestamp = 117L),
                AgentUIMessage(id = "persist-assistant-17", role = MessageRole.ASSISTANT, content = "answer 17", timestamp = 118L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 17", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-17", "replay-assistant-17"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-18", role = MessageRole.USER, content = "question 18", timestamp = 118L),
                AgentUIMessage(id = "replay-assistant-18", role = MessageRole.ASSISTANT, content = "answer 18", timestamp = 119L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-18", role = MessageRole.USER, content = "question 18", timestamp = 118L),
                AgentUIMessage(id = "persist-assistant-18", role = MessageRole.ASSISTANT, content = "answer 18", timestamp = 119L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 18", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-18", "replay-assistant-18"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "replay-user-19", role = MessageRole.USER, content = "question 19", timestamp = 119L),
                AgentUIMessage(id = "replay-assistant-19", role = MessageRole.ASSISTANT, content = "answer 19", timestamp = 120L)
            )
            val persisted = listOf(
                AgentUIMessage(id = "persist-user-19", role = MessageRole.USER, content = "question 19", timestamp = 119L),
                AgentUIMessage(id = "persist-assistant-19", role = MessageRole.ASSISTANT, content = "answer 19", timestamp = 120L)
            )
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(2, merged.size)
            assertEquals(1, merged.count { it.role == MessageRole.USER })
            assertEquals("question 19", merged.first().content)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals(MessageRole.ASSISTANT, merged.last().role)
            assertEquals(listOf("replay-user-19", "replay-assistant-19"), merged.map { it.id })
        }
    }

    @Test
    fun mergeRegression_persistedUserOnly_isPlacedBeforeReplayReplies(): Unit {
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-0", role = MessageRole.ASSISTANT, content = "reply 0", timestamp = 200L),
                AgentUIMessage(id = "t-0", role = MessageRole.TOOL, content = "tool 0", timestamp = 201L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-0", role = MessageRole.USER, content = "ask 0", timestamp = 150L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-0", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-0", merged[1].id)
            assertEquals("t-0", merged[2].id)
            assertEquals(listOf("u-0", "a-0", "t-0"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-1", role = MessageRole.ASSISTANT, content = "reply 1", timestamp = 201L),
                AgentUIMessage(id = "t-1", role = MessageRole.TOOL, content = "tool 1", timestamp = 202L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-1", role = MessageRole.USER, content = "ask 1", timestamp = 151L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-1", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-1", merged[1].id)
            assertEquals("t-1", merged[2].id)
            assertEquals(listOf("u-1", "a-1", "t-1"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-2", role = MessageRole.ASSISTANT, content = "reply 2", timestamp = 202L),
                AgentUIMessage(id = "t-2", role = MessageRole.TOOL, content = "tool 2", timestamp = 203L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-2", role = MessageRole.USER, content = "ask 2", timestamp = 152L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-2", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-2", merged[1].id)
            assertEquals("t-2", merged[2].id)
            assertEquals(listOf("u-2", "a-2", "t-2"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-3", role = MessageRole.ASSISTANT, content = "reply 3", timestamp = 203L),
                AgentUIMessage(id = "t-3", role = MessageRole.TOOL, content = "tool 3", timestamp = 204L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-3", role = MessageRole.USER, content = "ask 3", timestamp = 153L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-3", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-3", merged[1].id)
            assertEquals("t-3", merged[2].id)
            assertEquals(listOf("u-3", "a-3", "t-3"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-4", role = MessageRole.ASSISTANT, content = "reply 4", timestamp = 204L),
                AgentUIMessage(id = "t-4", role = MessageRole.TOOL, content = "tool 4", timestamp = 205L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-4", role = MessageRole.USER, content = "ask 4", timestamp = 154L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-4", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-4", merged[1].id)
            assertEquals("t-4", merged[2].id)
            assertEquals(listOf("u-4", "a-4", "t-4"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-5", role = MessageRole.ASSISTANT, content = "reply 5", timestamp = 205L),
                AgentUIMessage(id = "t-5", role = MessageRole.TOOL, content = "tool 5", timestamp = 206L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-5", role = MessageRole.USER, content = "ask 5", timestamp = 155L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-5", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-5", merged[1].id)
            assertEquals("t-5", merged[2].id)
            assertEquals(listOf("u-5", "a-5", "t-5"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-6", role = MessageRole.ASSISTANT, content = "reply 6", timestamp = 206L),
                AgentUIMessage(id = "t-6", role = MessageRole.TOOL, content = "tool 6", timestamp = 207L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-6", role = MessageRole.USER, content = "ask 6", timestamp = 156L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-6", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-6", merged[1].id)
            assertEquals("t-6", merged[2].id)
            assertEquals(listOf("u-6", "a-6", "t-6"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-7", role = MessageRole.ASSISTANT, content = "reply 7", timestamp = 207L),
                AgentUIMessage(id = "t-7", role = MessageRole.TOOL, content = "tool 7", timestamp = 208L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-7", role = MessageRole.USER, content = "ask 7", timestamp = 157L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-7", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-7", merged[1].id)
            assertEquals("t-7", merged[2].id)
            assertEquals(listOf("u-7", "a-7", "t-7"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-8", role = MessageRole.ASSISTANT, content = "reply 8", timestamp = 208L),
                AgentUIMessage(id = "t-8", role = MessageRole.TOOL, content = "tool 8", timestamp = 209L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-8", role = MessageRole.USER, content = "ask 8", timestamp = 158L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-8", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-8", merged[1].id)
            assertEquals("t-8", merged[2].id)
            assertEquals(listOf("u-8", "a-8", "t-8"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-9", role = MessageRole.ASSISTANT, content = "reply 9", timestamp = 209L),
                AgentUIMessage(id = "t-9", role = MessageRole.TOOL, content = "tool 9", timestamp = 210L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-9", role = MessageRole.USER, content = "ask 9", timestamp = 159L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-9", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-9", merged[1].id)
            assertEquals("t-9", merged[2].id)
            assertEquals(listOf("u-9", "a-9", "t-9"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-10", role = MessageRole.ASSISTANT, content = "reply 10", timestamp = 210L),
                AgentUIMessage(id = "t-10", role = MessageRole.TOOL, content = "tool 10", timestamp = 211L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-10", role = MessageRole.USER, content = "ask 10", timestamp = 160L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-10", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-10", merged[1].id)
            assertEquals("t-10", merged[2].id)
            assertEquals(listOf("u-10", "a-10", "t-10"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-11", role = MessageRole.ASSISTANT, content = "reply 11", timestamp = 211L),
                AgentUIMessage(id = "t-11", role = MessageRole.TOOL, content = "tool 11", timestamp = 212L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-11", role = MessageRole.USER, content = "ask 11", timestamp = 161L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-11", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-11", merged[1].id)
            assertEquals("t-11", merged[2].id)
            assertEquals(listOf("u-11", "a-11", "t-11"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-12", role = MessageRole.ASSISTANT, content = "reply 12", timestamp = 212L),
                AgentUIMessage(id = "t-12", role = MessageRole.TOOL, content = "tool 12", timestamp = 213L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-12", role = MessageRole.USER, content = "ask 12", timestamp = 162L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-12", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-12", merged[1].id)
            assertEquals("t-12", merged[2].id)
            assertEquals(listOf("u-12", "a-12", "t-12"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-13", role = MessageRole.ASSISTANT, content = "reply 13", timestamp = 213L),
                AgentUIMessage(id = "t-13", role = MessageRole.TOOL, content = "tool 13", timestamp = 214L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-13", role = MessageRole.USER, content = "ask 13", timestamp = 163L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-13", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-13", merged[1].id)
            assertEquals("t-13", merged[2].id)
            assertEquals(listOf("u-13", "a-13", "t-13"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-14", role = MessageRole.ASSISTANT, content = "reply 14", timestamp = 214L),
                AgentUIMessage(id = "t-14", role = MessageRole.TOOL, content = "tool 14", timestamp = 215L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-14", role = MessageRole.USER, content = "ask 14", timestamp = 164L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-14", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-14", merged[1].id)
            assertEquals("t-14", merged[2].id)
            assertEquals(listOf("u-14", "a-14", "t-14"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-15", role = MessageRole.ASSISTANT, content = "reply 15", timestamp = 215L),
                AgentUIMessage(id = "t-15", role = MessageRole.TOOL, content = "tool 15", timestamp = 216L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-15", role = MessageRole.USER, content = "ask 15", timestamp = 165L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-15", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-15", merged[1].id)
            assertEquals("t-15", merged[2].id)
            assertEquals(listOf("u-15", "a-15", "t-15"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-16", role = MessageRole.ASSISTANT, content = "reply 16", timestamp = 216L),
                AgentUIMessage(id = "t-16", role = MessageRole.TOOL, content = "tool 16", timestamp = 217L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-16", role = MessageRole.USER, content = "ask 16", timestamp = 166L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-16", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-16", merged[1].id)
            assertEquals("t-16", merged[2].id)
            assertEquals(listOf("u-16", "a-16", "t-16"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-17", role = MessageRole.ASSISTANT, content = "reply 17", timestamp = 217L),
                AgentUIMessage(id = "t-17", role = MessageRole.TOOL, content = "tool 17", timestamp = 218L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-17", role = MessageRole.USER, content = "ask 17", timestamp = 167L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-17", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-17", merged[1].id)
            assertEquals("t-17", merged[2].id)
            assertEquals(listOf("u-17", "a-17", "t-17"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-18", role = MessageRole.ASSISTANT, content = "reply 18", timestamp = 218L),
                AgentUIMessage(id = "t-18", role = MessageRole.TOOL, content = "tool 18", timestamp = 219L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-18", role = MessageRole.USER, content = "ask 18", timestamp = 168L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-18", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-18", merged[1].id)
            assertEquals("t-18", merged[2].id)
            assertEquals(listOf("u-18", "a-18", "t-18"), merged.map { it.id })
        }
        run {
            val replay = listOf(
                AgentUIMessage(id = "a-19", role = MessageRole.ASSISTANT, content = "reply 19", timestamp = 219L),
                AgentUIMessage(id = "t-19", role = MessageRole.TOOL, content = "tool 19", timestamp = 220L)
            )
            val persisted = listOf(AgentUIMessage(id = "u-19", role = MessageRole.USER, content = "ask 19", timestamp = 169L))
            val merged = mergePersistedWorkflowMessages(replay, persisted)
            assertEquals(3, merged.size)
            assertEquals("u-19", merged.first().id)
            assertEquals(MessageRole.USER, merged.first().role)
            assertEquals("a-19", merged[1].id)
            assertEquals("t-19", merged[2].id)
            assertEquals(listOf("u-19", "a-19", "t-19"), merged.map { it.id })
        }
    }
}
