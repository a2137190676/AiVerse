package com.aiverse.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/** 面板/页面切换的短淡入时长（ms）。 */
private const val ENTER_FADE_MS = 150

/**
 * 内容首次出现（或 [key] 变化）时的短淡入：用于同一区域内切换面板、编辑器、全屏页面。
 *
 * 只淡入新内容、旧内容立即移除，不让两个页面在过渡期共存——终端与编辑器的原生视图
 * 共存曾引发窗口重布局白屏。进度只在 graphicsLayer 里读取，不触发布局。
 */
fun Modifier.enterFade(key: Any?): Modifier = composed {
    val entry = remember(key) { Animatable(0f) }
    val animate = motionEnabled()
    LaunchedEffect(key) {
        if (animate) entry.animateTo(1f, tween(ENTER_FADE_MS)) else entry.snapTo(1f)
    }
    graphicsLayer {
        alpha = entry.value
    }
}