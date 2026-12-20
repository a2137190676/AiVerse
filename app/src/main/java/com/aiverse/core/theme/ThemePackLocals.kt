package com.aiverse.core.theme

import androidx.compose.runtime.compositionLocalOf

/** 当前启用的插件主题包；宿主界面按需读取尚未映射到全局样式的槽位（终端/编辑器/图标等）。 */
val LocalActiveThemePack = compositionLocalOf<ThemePackSpec?> { null }
