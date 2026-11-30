package com.aiverse.feature.settings.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.aiverse.core.datastore.preferencesCorruptionHandler
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.ttsToggleDataStore by preferencesDataStore(
    name = "tts_toggle",
    corruptionHandler = preferencesCorruptionHandler
)

/**
 * 朗读「内置能力」开关：控制朗读快捷入口与朗读设置页展示。
 *
 * 只控制调用与展示，不删除已有的朗读配置。默认开启（true）。
 */
@Singleton
class TtsToggleRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    /** 朗读开关流；未设置时回退到 true（默认开启）。 */
    val enabledFlow: Flow<Boolean> =
        context.ttsToggleDataStore.data.map { it[ENABLED_KEY] ?: true }

    /** 冷读一次当前朗读开关状态。 */
    suspend fun isEnabled(): Boolean = enabledFlow.first()

    /** 设置朗读开关。 */
    suspend fun setEnabled(enabled: Boolean) {
        context.ttsToggleDataStore.edit { it[ENABLED_KEY] = enabled }
    }

    private companion object {
        val ENABLED_KEY = booleanPreferencesKey("enabled")
    }
}
