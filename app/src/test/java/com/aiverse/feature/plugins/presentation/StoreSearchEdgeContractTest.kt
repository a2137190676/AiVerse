package com.aiverse.feature.plugins.presentation

import com.aiverse.feature.plugins.data.index.PluginIndexPlugin
import com.aiverse.feature.plugins.data.index.PluginIndexSource
import com.aiverse.feature.plugins.domain.LocalizedText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreSearchEdgeContractTest {
    private fun item(id: String, author: String, name: String) = PluginStoreItem(
        plugin = PluginIndexPlugin(id = id, name = LocalizedText.single(name), description = LocalizedText.single("desc"), author = author, repository = "repo"),
        source = PluginIndexSource("s", "S", "https://x", true), installedVersion = null, updateAvailable = false, compatible = true, official = true
    )
    private val a = item("id-one", "Alice", "Alpha Tool")
    private val b = item("id-two", "Bob", "Beta Tool")

    @Test fun blankFails() { assertFalse(a.matchesStoreQuery("")) }
    @Test fun spacesFail() { assertFalse(a.matchesStoreQuery("   ")) }
    @Test fun tabFails() { assertFalse(a.matchesStoreQuery("\t")) }
    @Test fun newlineFails() { assertFalse(a.matchesStoreQuery("\n")) }
    @Test fun authorMatches() { assertTrue(a.matchesStoreQuery("alice")) }
    @Test fun authorUppercaseMatches() { assertTrue(a.matchesStoreQuery("ALICE")) }
    @Test fun authorPartialMatches() { assertTrue(a.matchesStoreQuery("lic")) }
    @Test fun nameMatchesLowercase() { assertTrue(a.matchesStoreQuery("alpha")) }
    @Test fun nameMatchesUppercase() { assertTrue(a.matchesStoreQuery("ALPHA")) }
    @Test fun paddedQueryTrimmed() { assertTrue(a.matchesStoreQuery("  alpha  ")) }
    @Test fun idDoesNotMatch() { assertFalse(a.matchesStoreQuery("id-one")) }
    @Test fun authorIdDoesNotMatch() { assertFalse(a.matchesStoreQuery("two")) }
    @Test fun nullQueryReturnsNull() { assertNull(searchStoreItems(listOf(a, b), "")) }
    @Test fun blankQueryReturnsNull() { assertNull(searchStoreItems(listOf(a, b), "   ")) }
    @Test fun nullQueryOnEmptyStillNull() { assertNull(searchStoreItems(emptyList(), "")) }
    @Test fun toolMatchesBoth() { assertEquals(2, searchStoreItems(listOf(a, b), "tool")!!.size) }
    @Test fun alphaMatchesOnlyFirst() { assertEquals(listOf("id-one"), searchStoreItems(listOf(a, b), "alpha")!!.map { it.plugin.id }) }
    @Test fun bobMatchesOnlySecond() { assertEquals(listOf("id-two"), searchStoreItems(listOf(a, b), "bob")!!.map { it.plugin.id }) }
    @Test fun noMatchReturnsEmptyNotNull() { assertEquals(emptyList<PluginStoreItem>(), searchStoreItems(listOf(a, b), "zzz")) }
    @Test fun resultPreservesInputOrder() { assertEquals(listOf("id-two", "id-one"), searchStoreItems(listOf(b, a), "tool")!!.map { it.plugin.id }) }
    @Test fun itemKeyUsesSourceAndPlugin() { assertEquals("s:id-one", a.storeItemKey()) }
    @Test fun officialFieldPreserved() { assertTrue(a.official) }
}
