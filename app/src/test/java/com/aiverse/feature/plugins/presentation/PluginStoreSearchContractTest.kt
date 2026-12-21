package com.aiverse.feature.plugins.presentation

import com.aiverse.feature.plugins.data.index.PluginIndexPlugin
import com.aiverse.feature.plugins.data.index.PluginIndexSource
import com.aiverse.feature.plugins.domain.LocalizedText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginStoreSearchContractTest {
    private fun item(id: String, author: String, names: Map<String, String>, description: String = "", repository: String = "o/r"): PluginStoreItem {
        val plugin = PluginIndexPlugin(
            id = id,
            name = LocalizedText(names),
            description = LocalizedText(mapOf("en" to description)),
            author = author,
            repository = repository
        )
        val source = PluginIndexSource(id = "s", name = "S", indexUrl = "https://example.com/index.json", official = false)
        return PluginStoreItem(plugin = plugin, source = source, installedVersion = null, updateAvailable = false, compatible = true, official = false)
    }

    private val items = listOf(
        item("cpa-gateway", "alice", mapOf("en" to "CPA Gateway", "zh" to "网关助手"), description = "secret keyword"),
        item("qq-bot", "BobDev", mapOf("en" to "QQ Bot")),
        item("beautify", "yhdmgf", mapOf("zh" to "美化插件", "en" to "Theme Beautify"), repository = "https://github.com/yhdmgf/beautify")
    )

    @Test fun emptyOrBlankQueryNeverMatches() {
        assertFalse(items[0].matchesStoreQuery(""))
        assertFalse(items[0].matchesStoreQuery("   "))
        assertNull(searchStoreItems(items, ""))
        assertNull(searchStoreItems(items, " \t "))
        assertNull(searchStoreItems(emptyList(), ""))
    }

    @Test fun matchesAuthorNameCaseInsensitively() {
        assertEquals(listOf("qq-bot"), searchStoreItems(items, "bobdev")!!.map { it.plugin.id })
        assertEquals(listOf("qq-bot"), searchStoreItems(items, "  BOBDEV ")!!.map { it.plugin.id })
        assertEquals(listOf("beautify"), searchStoreItems(items, "YHDMGF")!!.map { it.plugin.id })
        assertEquals(listOf("cpa-gateway"), searchStoreItems(items, "alice")!!.map { it.plugin.id })
    }

    @Test fun matchesAnyLanguageNameIncludingChinese() {
        assertEquals(listOf("cpa-gateway"), searchStoreItems(items, "网关")!!.map { it.plugin.id })
        assertEquals(listOf("cpa-gateway"), searchStoreItems(items, "gateway")!!.map { it.plugin.id })
        assertEquals(listOf("beautify"), searchStoreItems(items, "美化")!!.map { it.plugin.id })
        assertEquals(listOf("beautify"), searchStoreItems(items, "beautify")!!.map { it.plugin.id })
        assertEquals(listOf("qq-bot"), searchStoreItems(items, "bot")!!.map { it.plugin.id })
    }

    @Test fun doesNotSearchIdDescriptionOrRepository() {
        assertTrue(items[0].matchesStoreQuery("cpa-gateway").not())
        assertEquals(emptyList<PluginStoreItem>(), searchStoreItems(items, "cpa-gateway"))
        assertEquals(emptyList<PluginStoreItem>(), searchStoreItems(items, "secret"))
        assertEquals(emptyList<PluginStoreItem>(), searchStoreItems(items, "keyword"))
        assertEquals(emptyList<PluginStoreItem>(), searchStoreItems(items, "github"))
        assertEquals(emptyList<PluginStoreItem>(), searchStoreItems(items, "https"))
    }

    @Test fun substringMatchWorksAndPreservesStoreOrder() {
        assertEquals(listOf("cpa-gateway", "beautify"), searchStoreItems(items, "a")!!.map { it.plugin.id }.sorted())
        assertEquals(listOf("cpa-gateway", "beautify"), searchStoreItems(items.reversed(), "a")!!.map { it.plugin.id })
        assertEquals(emptyList<PluginStoreItem>(), searchStoreItems(items, "zzz"))
        assertEquals(listOf("qq-bot"), searchStoreItems(items, "o")!!.map { it.plugin.id })
    }

    @Test fun storeItemKeyCombinesSourceAndPluginId() {
        val it = items[0]
        assertEquals("s:cpa-gateway", it.storeItemKey())
        assertEquals("s:qq-bot", items[1].storeItemKey())
        assertEquals(emptyList<PluginStoreItem>(), searchStoreItems(emptyList(), "bot"))
    }
}
