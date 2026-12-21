package com.aiverse.feature.settings.presentation

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LogViewerHelperTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `readFilteredAppLogTail keeps only the plugin whose id appears as a whole token`() {
        val file = tempFolder.newFile("log-plugin.txt")
        file.writeText(
            listOf(
                "2026-11-18 10:00:00.000 INFO [plugin:com.foo.bar] [com.foo.bar] 启动插件进程: node index.js",
                "2026-11-18 10:00:01.000 INFO [plugin:com.foo.bar] 插件自己写的日志",
                "2026-11-18 10:00:02.000 ERROR [plugin:com.foo.bar] [com.foo.bar] console Uncaught TypeError: boom",
                "java.lang.TypeError: boom",
                "2026-11-18 10:00:03.000 WARN [plugin:foo] [foo] 关闭插件进程",
                "2026-11-18 10:00:04.000 WARN [plugin:com.foo.bar-dev] [com.foo.bar-dev] 关闭插件进程",
                "2026-11-18 10:00:05.000 INFO [FileLogger] FileLogger 初始化完成"
            ).joinToString("\n")
        )

        val result = LogViewerHelper.readFilteredAppLogTail(
            file = file,
            sourceFilter = LogSourceFilter.Plugin("com.foo.bar"),
            levelFilter = LogLevelFilter.ALL,
            tagFilter = null,
            maxLines = 100
        )
        assertEquals(
            listOf(
                "2026-11-18 10:00:00.000 INFO [plugin:com.foo.bar] [com.foo.bar] 启动插件进程: node index.js",
                "2026-11-18 10:00:01.000 INFO [plugin:com.foo.bar] 插件自己写的日志",
                "2026-11-18 10:00:02.000 ERROR [plugin:com.foo.bar] [com.foo.bar] console Uncaught TypeError: boom",
                "java.lang.TypeError: boom"
            ),
            result.visibleLines
        )
    }

    @Test
    fun `plugin filter does not match prefix-related ids or file logger lines`() {
        val filter = LogSourceFilter.Plugin("foo")
        assertTrue(filter.matches("2026-11-18 10:00:03.000 WARN [plugin:foo] [foo] 关闭插件进程", "plugin:foo"))
        assertFalse(filter.matches("2026-11-18 10:00:04.000 WARN [plugin:foo-bar] [foo-bar] 关闭", "plugin:foo-bar"))
        assertFalse(filter.matches("2026-11-18 10:00:05.000 INFO [FileLogger] FileLogger 初始化完成", "FileLogger"))
    }

    @Test
    fun `mcp filter still requires mcp tag and server token`() {
        val filter = LogSourceFilter.Mcp("git")
        assertTrue(filter.matches("2026-11-18 10:00:00.000 INFO [McpManager] [git] connected", "McpManager"))
        assertTrue(filter.matches("2026-11-18 10:00:00.000 INFO [McpManager] call mcp__git__status", "McpManager"))
        assertFalse(filter.matches("2026-11-18 10:00:00.000 INFO [Other] [git] connected", "Other"))
        assertFalse(filter.matches("2026-11-18 10:00:00.000 INFO [McpManager] [gitlab] connected", "McpManager"))
    }
}
