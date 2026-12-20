package com.aiverse.feature.plugins.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aiverse.core.datastore.preferencesCorruptionHandler
import com.aiverse.feature.plugins.domain.PluginManager
import com.aiverse.feature.plugins.domain.newmodel.PluginTheme
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.pluginThemeDataStore by preferencesDataStore(
    name = "plugin_theme_selection",
    corruptionHandler = preferencesCorruptionHandler
)

@Singleton
class PluginThemeRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val manager: PluginManager
) {
    private val selectedKey = stringPreferencesKey("selected_theme")

    /** 当前所有可用的插件主题包。 */
    val available: Flow<List<PluginTheme>> = manager.plugins.map { plugins ->
        plugins.filter { it.isActive }.flatMap { it.content?.themes.orEmpty() }
    }.flowOn(Dispatchers.IO)

    /** 当前选中的应用主题包；插件停用、卸载或版本变化后自动失效。 */
    val selected: Flow<PluginTheme?> = combine(available, context.pluginThemeDataStore.data.map { it[selectedKey] }) { themes, key ->
        if (key.isNullOrBlank()) null else themes.firstOrNull { it.key == key }
    }.flowOn(Dispatchers.IO)

    suspend fun select(theme: PluginTheme) {
        context.pluginThemeDataStore.edit { it[selectedKey] = theme.key }
    }

    suspend fun clear() {
        context.pluginThemeDataStore.edit { it.remove(selectedKey) }
    }
}
