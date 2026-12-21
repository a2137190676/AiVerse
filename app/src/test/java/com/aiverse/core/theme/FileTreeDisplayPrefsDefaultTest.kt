package com.aiverse.core.theme

import org.junit.Assert.assertTrue
import org.junit.Test
class FileTreeDisplayPrefsDefaultTest {
    @Test fun defaultShowsHiddenFiles() { assertTrue(FileTreeDisplayPrefs.Default.showHiddenFiles) }
}
