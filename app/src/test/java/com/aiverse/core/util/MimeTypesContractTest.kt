package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MimeTypesContractTest {
    @Test fun mapsImageExtensions() {
        assertEquals("image/jpeg", extToMimeType("a.jpg"))
        assertEquals("image/jpeg", extToMimeType("b.JPEG"))
        assertEquals("image/png", extToMimeType("photo.png"))
        assertEquals("image/webp", extToMimeType("x.webp"))
        assertEquals("image/gif", extToMimeType("anim.gif"))
        assertEquals("image/bmp", extToMimeType("raw.bmp"))
        assertEquals("image/svg+xml", extToMimeType("icon.svg"))
    }

    @Test fun mapsDocumentAndArchiveExtensions() {
        assertEquals("application/pdf", extToMimeType("report.pdf"))
        assertEquals("application/msword", extToMimeType("old.doc"))
        assertEquals("application/vnd.openxmlformats-officedocument.wordprocessingml.document", extToMimeType("new.docx"))
        assertEquals("application/vnd.ms-excel", extToMimeType("old.xls"))
        assertEquals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", extToMimeType("new.xlsx"))
        assertEquals("application/vnd.ms-powerpoint", extToMimeType("old.ppt"))
        assertEquals("application/vnd.openxmlformats-officedocument.presentationml.presentation", extToMimeType("new.pptx"))
        assertEquals("application/zip", extToMimeType("pack.zip"))
        assertEquals("application/vnd.android.package-archive", extToMimeType("app.apk"))
    }

    @Test fun extensionLookupIsCaseInsensitiveAndUsesLastSegment() {
        assertEquals("image/png", extToMimeType("archive.backup.PNG"))
        assertEquals("application/pdf", extToMimeType("a.b.c.pdf"))
        assertEquals("image/jpeg", extToMimeType("dir.jpg/file"))
    }

    @Test fun unknownExtensionReturnsNull() {
        assertNull(extToMimeType("file"))
        assertNull(extToMimeType("file.zzzzunknownzzzz"))
        assertNull(extToMimeType(""))
        assertNull(extToMimeType("."))
    }

    @Test fun textExtensionsSetContainsCommonSourceFiles() {
        assertTrue("txt" in TEXT_EXTS)
        assertTrue("md" in TEXT_EXTS)
        assertTrue("kt" in TEXT_EXTS)
        assertTrue("java" in TEXT_EXTS)
        assertTrue("json" in TEXT_EXTS)
        assertTrue("gradle" in TEXT_EXTS)
        assertTrue("kts" in TEXT_EXTS)
        assertTrue("xml" !in TEXT_EXTS)
    }

    @Test fun shareableMimeKeepsConcreteType() {
        assertEquals("image/png", shareableMimeType("image/png", "x.jpg"))
        assertEquals("application/pdf", shareableMimeType("application/pdf", "x.txt"))
        assertEquals("text/plain", shareableMimeType("text/plain", "x.bin"))
    }

    @Test fun shareableMimeReplacesBlankAndGenericPlaceholder() {
        assertEquals("image/jpeg", shareableMimeType("", "photo.jpg"))
        assertEquals("application/pdf", shareableMimeType("   ", "report.pdf"))
        assertEquals("image/webp", shareableMimeType("application/octet-stream", "pic.webp"))
        assertEquals("image/gif", shareableMimeType("APPLICATION/OCTET-STREAM", "a.gif"))
    }

    @Test fun shareableMimeFallsBackToOctetStream() {
        assertEquals("application/octet-stream", shareableMimeType("", "file.zzzzunknownzzzz"))
        assertEquals("application/octet-stream", shareableMimeType("application/octet-stream", "noext"))
    }
}
