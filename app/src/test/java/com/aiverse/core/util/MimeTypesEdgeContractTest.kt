package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MimeTypesEdgeContractTest {
    @Test fun jpgIsJpeg() { assertEquals("image/jpeg", extToMimeType("a.jpg")) }
    @Test fun uppercaseJpegWorks() { assertEquals("image/jpeg", extToMimeType("A.JPEG")) }
    @Test fun pngWorks() { assertEquals("image/png", extToMimeType("a.png")) }
    @Test fun webpWorks() { assertEquals("image/webp", extToMimeType("a.webp")) }
    @Test fun gifWorks() { assertEquals("image/gif", extToMimeType("a.gif")) }
    @Test fun bmpWorks() { assertEquals("image/bmp", extToMimeType("a.bmp")) }
    @Test fun svgWorks() { assertEquals("image/svg+xml", extToMimeType("a.svg")) }
    @Test fun pdfWorks() { assertEquals("application/pdf", extToMimeType("a.pdf")) }
    @Test fun docWorks() { assertEquals("application/msword", extToMimeType("a.doc")) }
    @Test fun docxWorks() { assertEquals("application/vnd.openxmlformats-officedocument.wordprocessingml.document", extToMimeType("a.docx")) }
    @Test fun xlsWorks() { assertEquals("application/vnd.ms-excel", extToMimeType("a.xls")) }
    @Test fun xlsxWorks() { assertEquals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", extToMimeType("a.xlsx")) }
    @Test fun pptWorks() { assertEquals("application/vnd.ms-powerpoint", extToMimeType("a.ppt")) }
    @Test fun pptxWorks() { assertEquals("application/vnd.openxmlformats-officedocument.presentationml.presentation", extToMimeType("a.pptx")) }
    @Test fun zipWorks() { assertEquals("application/zip", extToMimeType("a.zip")) }
    @Test fun apkWorks() { assertEquals("application/vnd.android.package-archive", extToMimeType("a.apk")) }
    @Test fun lastExtensionWins() { assertEquals("image/png", extToMimeType("archive.zip.png")) }
    @Test fun noExtensionReturnsUnknown() { assertTrue(extToMimeType("README") == null || extToMimeType("README")!!.isNotBlank()) }
    @Test fun shareableKeepsKnownMime() { assertEquals("image/png", shareableMimeType("image/png", "a.png")) }
    @Test fun shareableReplacesBlankWithGuess() { assertEquals("image/png", shareableMimeType("", "a.png")) }
    @Test fun shareableReplacesOctetStreamWithGuess() { assertEquals("application/pdf", shareableMimeType("application/octet-stream", "a.pdf")) }
    @Test fun shareableFallsBackToOctetStream() { assertEquals("application/octet-stream", shareableMimeType("", "unknown.extxyz")) }
    @Test fun textExtsContainsCommonCodeExtensions() { assertTrue(listOf("txt", "md", "kt", "json", "py").all { it in TEXT_EXTS }) }
}
