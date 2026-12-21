package com.aiverse.feature.plugins.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginManifestContribContractTest {
    @Test fun sessionSourceHandlersOnlyListAndReadRequired() {
        val h = PluginSessionSourceHandlersRef(listSessions = "list", readSession = "read")
        assertNull(h.sendMessage)
        assertNull(h.interruptSession)
        assertNull(h.createSession)
        assertNull(h.refresh)
        val full = h.copy(sendMessage = "send", interruptSession = "stop", createSession = "new", refresh = "r")
        assertEquals("stop", full.interruptSession)
        val ref = PluginSessionSourceRef("s", LocalizedText.single("S"), h)
        assertEquals("s", ref.id)
        assertEquals(h, ref.handlers)
    }

    @Test fun externalSessionHandlersReadMessagesRequiredOthersOptional() {
        val h = PluginExternalSessionHandlersRef(readMessages = "read")
        assertNull(h.refresh); assertNull(h.createSession); assertNull(h.deleteSession)
        assertNull(h.renameSession); assertNull(h.pinSession); assertNull(h.watchMessages); assertNull(h.readAttachment)
        val ref = PluginExternalSessionRef("e", LocalizedText.single("E"), handlers = h)
        assertEquals("", ref.description.resolve("en"))
        val desc = ref.copy(description = LocalizedText.single("desc"))
        assertEquals("desc", desc.description.resolve("zh"))
    }

    @Test fun runtimeTypesAndDependencyRefs() {
        assertEquals("javascript", PluginRuntimeTypes.JAVASCRIPT)
        assertEquals("python", PluginRuntimeTypes.PYTHON)
        assertEquals(setOf("javascript", "python"), PluginRuntimeTypes.ALL)
        val runtime = PluginRuntimeRef("javascript", "index.js")
        assertNull(runtime.command); assertNull(runtime.dependencies); assertFalse(runtime.resident)
        val resident = runtime.copy(resident = true, command = listOf("node"), dependencies = PluginDependencyRef("node", "20"))
        assertTrue(resident.resident)
        assertEquals(listOf("node"), resident.command)
        assertEquals("20", resident.dependencies?.file)
    }

    @Test
    fun toolRefAndLabelPreserveStructuredFields() {
        val tool = PluginToolRef("t", LocalizedText.single("T"), LocalizedText.single("D"), "{}", "handler")
        assertEquals("t", tool.id)
        assertEquals("{}", tool.inputSchema)
        assertEquals("handler", tool.handler)
        assertEquals("T", tool.title.resolve("zh"))
    }

    @Test fun backendCapabilitiesDefaults() {
        val c = PluginExecutionBackendCapabilitiesRef()
        assertTrue(c.filesystem); assertTrue(c.command); assertFalse(c.terminal); assertFalse(c.fileWatch); assertFalse(c.portForward)
        assertTrue(c.isRemoteEnvironment)
        assertEquals("scan", c.workspaceDiscovery)
        assertEquals("appPrivateDir", c.projectConfigLocation)
        assertEquals(setOf("scan", "register", "hybrid"), PluginBackendDiscoveryModes.ALL)
        assertEquals(setOf("workspaceDir", "appPrivateDir"), PluginBackendConfigLocations.ALL)
    }

    @Test fun backendHandlersAllOptionalAndBackendRefDefaults() {
        val h = PluginExecutionBackendHandlersRef()
        assertNull(h.fs); assertNull(h.exec); assertNull(h.execStream); assertNull(h.execHealth); assertNull(h.terminal)
        assertNull(h.workspaceList); assertNull(h.workspaceCreate); assertNull(h.workspaceDelete); assertNull(h.workspaceSelect)
        val ref = PluginExecutionBackendRef("b", LocalizedText.single("B"), handlers = h.copy(fs = "fs", exec = "exec"))
        assertEquals("fs", ref.handlers.fs)
        assertEquals("", ref.description.resolve("en"))
        assertTrue(ref.capabilities.command)
    }

    @Test fun workflowCapabilitiesDefaultsAndHandlers() {
        val c = PluginWorkflowCapabilitiesRef()
        assertTrue(c.streaming); assertTrue(c.tools); assertFalse(c.compaction); assertFalse(c.titleGeneration); assertFalse(c.attachments)
        val h = PluginWorkflowHandlersRef("start", "cancel")
        assertNull(h.compact); assertNull(h.generateTitle)
        val ref = PluginWorkflowRef("w", LocalizedText.single("W"), handlers = h)
        assertEquals(h, ref.handlers)
        assertEquals("", ref.description.resolve("zh"))
        val custom = c.copy(attachments = true, compaction = true, titleGeneration = true, streaming = false)
        assertTrue(custom.attachments && custom.compaction && custom.titleGeneration && !custom.streaming)
    }

    @Test fun completionRefDefaultsAndCopy() {
        val c = PluginCompletionRef("id", "words.json", listOf("kt"))
        assertTrue(c.filenames.isEmpty())
        assertEquals(listOf("kt"), c.extensions)
        assertEquals(listOf("Makefile"), c.copy(filenames = listOf("Makefile")).filenames)
    }

    @Test fun languageRefDefaultsAndCopy() {
        val l = PluginLanguageRef("id", LocalizedText.single("Kotlin"), "source.kt", "syntax.json", listOf("kt"))
        assertTrue(l.filenames.isEmpty())
        assertEquals("syntax.json", l.grammar)
        assertEquals("source.kt", l.scopeName)
        val withNames = l.copy(filenames = listOf("build.gradle"))
        assertEquals(listOf("build.gradle"), withNames.filenames)
    }

    @Test fun languageServerRefOptionalSectionsAndCommand() {
        val s = PluginLanguageServerRef("id", LocalizedText.single("LSP"), "kotlin", listOf("kt"), command = listOf("kotlin-ls"))
        assertTrue(s.filenames.isEmpty())
        assertNull(s.initializationOptions)
        assertTrue(s.settings.isEmpty())
        assertNull(s.install)
        val configured = s.copy(command = listOf("kotlin-ls", "--stdio"), install = listOf("brew", "install", "x"))
        assertEquals(listOf("kotlin-ls", "--stdio"), configured.command)
        assertEquals(3, configured.install!!.size)
    }

    @Test fun errorCodesAndErrorDetailDefaults() {
        val e = PluginError(PluginErrorCode.entries.first())
        assertEquals("", e.detail)
        assertTrue(PluginErrorCode.entries.size >= 5)
        assertEquals(e, e.copy())
    }

    @Test fun overlayAndPermissionRefsCarryPurpose() {
        val o = PluginOverlayRef("p")
        assertTrue(o.surfaces.isEmpty())
        assertEquals("p", o.purpose)
        assertEquals(PluginShizukuRef("p"), PluginShizukuRef("p"))
        assertEquals(PluginSshRef("p"), PluginSshRef("p"))
        assertEquals(PluginBackupRef("p"), PluginBackupRef("p"))
        assertEquals(PluginModelAccessRef("p"), PluginModelAccessRef("p"))
    }
}
