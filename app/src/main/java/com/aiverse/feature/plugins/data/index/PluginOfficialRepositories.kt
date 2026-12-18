package com.aiverse.feature.plugins.data.index

import java.net.URI

/** 官方插件判定看源码仓库归属，不看索引里的作者展示名。 */
object PluginOfficialRepositories {
    val GITHUB_OWNERS = setOf("yhdmgf")

    fun ownerOf(repository: String): String? {
        val uri = runCatching { URI(repository) }.getOrNull() ?: return null
        if (uri.scheme != "https" || uri.host != "github.com") return null
        val segments = uri.path.trim('/').split('/')
        if (segments.size != 2 || segments.any { it.isBlank() }) return null
        return segments[0].lowercase()
    }

    /** 源码仓库 owner 属于 AiVerse 官方账号时，商店标记为官方插件。 */
    fun isOfficial(repository: String): Boolean = ownerOf(repository) in GITHUB_OWNERS
}
