package com.aiverse.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiverse.core.tts.TtsController
import com.aiverse.feature.settings.data.repository.TtsCodeBlockMode
import com.aiverse.feature.settings.data.repository.TtsSettingsRepository
import com.aiverse.feature.settings.data.repository.TtsToggleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TtsSettingsViewModel @Inject constructor(
    private val repo: TtsSettingsRepository,
    private val ttsToggleRepository: TtsToggleRepository,
    val ttsController: TtsController
) : ViewModel() {

    /** 朗读能力总开关：关闭后隐藏朗读入口与回复朗读按钮，已存配置保留。 */
    private val _ttsEnabled = MutableStateFlow(false)
    val ttsEnabled: StateFlow<Boolean> = _ttsEnabled.asStateFlow()

    init {
        // 配置首次读取完成前按隐藏处理，避免入口先画出再被关掉（一闪而过）。
        viewModelScope.launch { _ttsEnabled.value = ttsToggleRepository.isEnabled() }
    }

    val rate = repo.rateFlow.stateIn(viewModelScope, SharingStarted.Eagerly, 1f)
    val pitch = repo.pitchFlow.stateIn(viewModelScope, SharingStarted.Eagerly, 1f)
    val autoRead = repo.autoReadFlow.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val codeBlockAnnounce = repo.codeBlockModeFlow
        .map { it == TtsCodeBlockMode.ANNOUNCE }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val onlineEnabled = repo.onlineEnabledFlow.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val baseUrl = repo.baseUrlFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val apiKey = repo.apiKeyFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val model = repo.modelFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "tts-1")
    val voice = repo.voiceFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "alloy")
    val providerType = repo.providerTypeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "auto")

    fun setRate(value: Float) = viewModelScope.launch { repo.setRate(value) }
    fun setPitch(value: Float) = viewModelScope.launch { repo.setPitch(value) }
    fun setAutoRead(enabled: Boolean) = viewModelScope.launch { repo.setAutoRead(enabled) }
    fun setCodeBlockAnnounce(enabled: Boolean) = viewModelScope.launch {
        repo.setCodeBlockMode(if (enabled) TtsCodeBlockMode.ANNOUNCE else TtsCodeBlockMode.SKIP)
    }
    fun setOnlineEnabled(enabled: Boolean) = viewModelScope.launch { repo.setOnlineEnabled(enabled) }
    fun setBaseUrl(url: String) = viewModelScope.launch { repo.setBaseUrl(url) }
    fun setApiKey(key: String) = viewModelScope.launch { repo.setApiKey(key) }
    fun setModel(model: String) = viewModelScope.launch { repo.setModel(model) }
    fun setVoice(voice: String) = viewModelScope.launch { repo.setVoice(voice) }
    fun setProviderType(type: String) = viewModelScope.launch { repo.setProviderType(type) }
}
