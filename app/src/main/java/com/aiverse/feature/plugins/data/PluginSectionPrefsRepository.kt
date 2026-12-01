package com.aiverse.feature.plugins.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.aiverse.core.datastore.preferencesCorruptionHandler
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pluginSectionPrefsDataStore by preferencesDataStore(
    name = "plugin_section_prefs",
    corruptionHandler = preferencesCorruptionHandler
)

/**
 * 插件列表分组展开状态。
 *
 * 内置能力组与自定义插件组各自独立持久化，默认展开；用户折叠/展开后写盘，
 * APP 重启（进程重建）后保持上次选择，不再回到默认展开。
 */
@Singleton
class PluginSectionPrefsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    val builtinExpanded: Flow<Boolean> =
        context.pluginSectionPrefsDataStore.data.map { it[KEY_BUILTIN] ?: true }

    val customExpanded: Flow<Boolean> =
        context.pluginSectionPrefsDataStore.data.map { it[KEY_CUSTOM] ?: true }

    suspend fun setBuiltinExpanded(expanded: Boolean) {
        context.pluginSectionPrefsDataStore.edit { it[KEY_BUILTIN] = expanded }
    }

    suspend fun setCustomExpanded(expanded: Boolean) {
        context.pluginSectionPrefsDataStore.edit { it[KEY_CUSTOM] = expanded }
    }

    private companion object {
        val KEY_BUILTIN = booleanPreferencesKey("builtin_expanded")
        val KEY_CUSTOM = booleanPreferencesKey("custom_expanded")
    }
}
