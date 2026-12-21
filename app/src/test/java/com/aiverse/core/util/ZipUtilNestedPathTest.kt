package com.aiverse.core.util

import org.junit.Assert.assertNotNull
import org.junit.Test
class ZipUtilNestedPathTest {
    @Test fun acceptsNestedPath() { assertNotNull(buildZip(listOf("dir/a.txt" to byteArrayOf(1)))) }
}
