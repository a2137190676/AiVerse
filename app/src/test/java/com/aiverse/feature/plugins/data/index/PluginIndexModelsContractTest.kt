package com.aiverse.feature.plugins.data.index

import com.aiverse.feature.plugins.domain.LocalizedText
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginIndexModelsContractTest {
    private val json = PluginIndexJson

    @Test fun localizedTextSerializerAcceptsPlainString() {
        val decoded = json.decodeFromString(LocalizedTextJsonSerializer, "\"  Sample  \"")
        assertEquals("Sample", decoded.resolve("zh"))
        assertEquals("Sample", decoded.resolve("en"))
    }

    @Test fun localizedTextSerializerNormalizesLanguageKeys() {
        val decoded = json.decodeFromString(LocalizedTextJsonSerializer, """{"ZH_cn":"中文","en":"English"}""")
        assertEquals("中文", decoded.resolve("zh-CN"))
        assertEquals("English", decoded.resolve("en-US"))
        assertTrue(decoded.values.containsKey("zh-cn"))
    }

    @Test fun localizedTextSerializerRejectsNonStringAndBlankMap() {
        val a = runCatching { json.decodeFromString(LocalizedTextJsonSerializer, "123") }.exceptionOrNull()
        assertTrue(a is SerializationException)
        val b = runCatching { json.decodeFromString(LocalizedTextJsonSerializer, "{}") }.exceptionOrNull()
        assertTrue(b is SerializationException)
        val c = runCatching { json.decodeFromString(LocalizedTextJsonSerializer, """{"zh":1}""") }.exceptionOrNull()
        assertTrue(c is SerializationException)
    }

    @Test fun localizedTextSerializerRejectsDuplicateNormalizedKeys() {
        val e = runCatching {
            json.decodeFromString(LocalizedTextJsonSerializer, """{"zh-CN":"甲","zh_cn":"乙"}""")
        }.exceptionOrNull()
        assertTrue(e is SerializationException)
    }

    @Test fun singleDefaultSerializesAsJsonString() {
        val encoded = json.encodeToString(LocalizedTextJsonSerializer, LocalizedText.single("Only"))
        assertEquals("\"Only\"", encoded)
    }

    @Test fun multiLanguageSerializesAsObject() {
        val encoded = json.encodeToString(LocalizedTextJsonSerializer, LocalizedText(mapOf("zh" to "中文", "en" to "Eng")))
        assertTrue(encoded.startsWith("{"))
        val decoded = json.decodeFromString(LocalizedTextJsonSerializer, encoded)
        assertEquals("中文", decoded.resolve("zh"))
        assertEquals("Eng", decoded.resolve("en"))
    }

    @Test fun pluginDocumentParsesAllOptionalFields() {
        val doc = json.decodeFromString(PluginIndexDocument.serializer(), """
            {"schema_version":1,"plugins":[{"id":"a.b","name":"N","description":{"zh":"中","en":"E"},"author":"au","repository":"r","logo":"l","icon":"zap","homepage":"h","license":"MIT","tags":["tool"],"version":"1.2.3","min_app_version":"2.0","package_url":"p","min_plugin_api_version":"1.0.0"}]}
        """.trimIndent())
        assertEquals(1, doc.schemaVersion)
        val p = doc.plugins.single()
        assertEquals("a.b", p.id)
        assertEquals("N", p.name.resolve("en"))
        assertEquals("中", p.description.resolve("zh"))
        assertEquals("l", p.logo)
        assertEquals("zap", p.icon)
        assertEquals("2.0", p.minAppVersion)
        assertEquals("p", p.packageUrl)
        assertEquals("1.0.0", p.minPluginApiVersion)
    }

    @Test fun pluginDocumentDefaultsOptionalCollectionsAndFields() {
        val doc = json.decodeFromString(PluginIndexDocument.serializer(), """
            {"schema_version":1,"plugins":[{"id":"x","name":"N","description":"D","author":"A","repository":"R","unknown":true}]}
        """.trimIndent())
        val p = doc.plugins.single()
        assertTrue(p.tags.isEmpty())
        assertEquals(null, p.version)
        assertEquals(null, p.logo)
        assertEquals(null, p.minAppVersion)
    }

    @Test fun pluginDocumentDefaultsPluginsList() {
        val doc = json.decodeFromString(PluginIndexDocument.serializer(), """{"schema_version":2}""")
        assertEquals(2, doc.schemaVersion)
        assertTrue(doc.plugins.isEmpty())
    }

    @Test fun pluginTagsNormalizeUnknownToOtherAndDeduplicate() {
        assertEquals(listOf("tool", "other"), PluginTags.normalize(listOf("tool", "unknown", "unknown")))
        assertEquals(listOf("other"), PluginTags.normalize(listOf("new-tag")))
        assertEquals(emptyList<String>(), PluginTags.normalize(emptyList()))
    }

    @Test fun pluginTagsKnownSetAndOrderAreConsistent() {
        assertEquals(PluginTags.ALL, PluginTags.ORDER.toSet())
        assertEquals(8, PluginTags.ALL.size)
        assertTrue(PluginTags.normalize(PluginTags.ORDER).containsAll(PluginTags.ORDER))
        assertEquals("provider", PluginTags.ORDER.first())
        assertEquals("other", PluginTags.ORDER.last())
    }
}
