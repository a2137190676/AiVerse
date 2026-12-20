package com.aiverse.feature.plugins.data

import com.aiverse.core.theme.ThemePackSlot
import com.aiverse.feature.plugins.domain.PluginManager
import com.aiverse.feature.plugins.domain.newmodel.PluginTheme
import com.aiverse.feature.settings.data.repository.ThemePackRepository
import com.aiverse.feature.settings.data.repository.ThemePackSelection
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/** 主题包插件的外观门面：聚合已启用插件声明的主题包，并把槽位选择落到统一外观存储。 */
@Singleton
class PluginThemeRepository @Inject constructor(
    private val manager: PluginManager,
    private val themePacks: ThemePackRepository
) {
    /** 当前所有可用的插件主题包（仅已启用插件，按名称排序）。 */
    val available: Flow<List<PluginTheme>> = manager.plugins.map { plugins ->
        plugins.filter { it.isActive }.flatMap { it.content?.themes.orEmpty() }.sortedBy { it.spec.name }
    }.flowOn(Dispatchers.IO)

    /** 当前槽位选择。 */
    val selection: Flow<ThemePackSelection> = themePacks.selectionFlow

    /** 兼容旧单一主题入口：只要任一槽位正在使用该主题包的当前代次资源即视为选中。 */
    val selected: Flow<PluginTheme?> = combine(available, themePacks.selectionFlow) { themes, selection ->
        val packs = selection.packs.values
        themes.firstOrNull { theme ->
            packs.any { it.key == theme.key && it.revision == theme.installRevision }
        }
    }.flowOn(Dispatchers.IO)

    /** 正在使用的主题包背景图绝对路径；未选择背景槽位时为 null。 */
    val backgroundPath: Flow<String?> = themePacks.selectionFlow.map { selection ->
        val pack = selection.packs[ThemePackSlot.BACKGROUND] ?: return@map null
        val name = pack.spec.background?.file ?: return@map null
        themePacks.preparedDirectory(pack)?.let { File(it, name) }?.takeIf(File::isFile)?.absolutePath
    }.flowOn(Dispatchers.IO)

    /** 正在使用的主题包背景不透明度；未选择背景槽位时为 null。 */
    val backgroundOpacity: Flow<Float?> = themePacks.selectionFlow.map { selection ->
        selection.packs[ThemePackSlot.BACKGROUND]?.let { pack ->
            selection.backgroundOpacity ?: pack.spec.background?.opacity
        }
    }.flowOn(Dispatchers.IO)

    /** 应用主题包的指定槽位（分槽位独立选择）。 */
    suspend fun apply(theme: PluginTheme, slots: Set<ThemePackSlot>): Boolean =
        manager.applyTheme(theme, slots)

    /** 兼容旧插件详情开关：整套应用该主题包提供的全部槽位。 */
    suspend fun select(theme: PluginTheme) {
        manager.applyTheme(theme, ThemePackSlot.entries.filter(theme.spec::supplies).toSet())
    }

    /** 清除所有已选主题包槽位。 */
    suspend fun clear() {
        themePacks.editAppearance { prefs ->
            ThemePackSlot.entries.forEach { slot -> themePacks.resetSelection(prefs, slot) }
        }
    }
}
