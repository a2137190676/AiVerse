package com.aiverse.feature.plugins.data.index

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginOfficialRepositoriesTest {

    @Test
    fun officialRepositoryIsRecognizedByOwnerCaseInsensitively() {
        assertTrue(
            PluginOfficialRepositories.isOfficial("https://github.com/yhdmgf/aiverse-plugins")
        )
        assertTrue(
            PluginOfficialRepositories.isOfficial("https://github.com/YHDMGF/aiverse-plugins")
        )
    }

    @Test
    fun nonOfficialRepositoryIsNotRecognizedByAuthorName() {
        assertFalse(
            PluginOfficialRepositories.isOfficial("https://github.com/other/aiverse-plugins")
        )
    }

    @Test
    fun nonGitHubRepositoryIsNotOfficial() {
        assertFalse(
            PluginOfficialRepositories.isOfficial("https://gitlab.com/yhdmgf/aiverse-plugins")
        )
    }
}
