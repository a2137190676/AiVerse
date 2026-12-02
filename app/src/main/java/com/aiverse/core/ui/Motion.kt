package com.aiverse.core.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.IntSize

/**
 * 全局动效规范：所有过渡按「交互类型」取同一套时长与缓动，不再各页面各写一组数字。
 *
 * - [Fast]：纯淡出、图标/颜色等小范围变化；
 * - [Base]：淡入、展开/收起的另一条曲线、查看器退场；
 * - [Medium]：高度展开、查看器入场；
 * - [Page]：整页横移与侧栏宽度，页面级过渡以此为准；
 * - [Slow]：启动向导这类整屏翻页。
 *
 * 缓动统一用 [Standard]（先快后慢，Material 标准曲线）；需要「减速落位」的展开/入场用
 * [Decelerate]，避免内容在终点处突然停住。
 */
object Motion {
    const val Fast = 140
    const val Base = 200
    const val Medium = 220
    const val Page = 260
    const val Slow = 300

    /** 整页淡入相对横移的延迟：两页几乎不同时可见，避免重叠期混色发糊。 */
    const val PageFadeInDelay = 60

    val Standard: Easing = FastOutSlowInEasing
    val Decelerate: Easing = LinearOutSlowInEasing
}

/** 按动效规范生成补间：默认 [Motion.Base] + 标准缓动。 */
fun <T> motionTween(
    durationMillis: Int = Motion.Base,
    easing: Easing = Motion.Standard
): TweenSpec<T> = tween(durationMillis = durationMillis, easing = easing)

/** 同类展开：高度自上而下生长 + 淡入，箭头旋转与内容同时起步。 */
fun expandEnter(from: Alignment.Vertical = Alignment.Bottom): EnterTransition =
    fadeIn(motionTween(Motion.Base)) +
        expandVertically(
            animationSpec = motionTween<IntSize>(Motion.Medium, Motion.Decelerate),
            expandFrom = from
        )

/** 同类收起：先快速淡出，再按 [Motion.Base] 收高度，收尾不拖沓。 */
fun expandExit(towards: Alignment.Vertical = Alignment.Bottom): ExitTransition =
    fadeOut(motionTween(Motion.Fast)) +
        shrinkVertically(
            animationSpec = motionTween<IntSize>(Motion.Base),
            shrinkTowards = towards
        )

/** 全屏查看器入场：轻微放大 + 淡入，不做翻转/大位移。 */
fun viewerEnter(): EnterTransition =
    fadeIn(motionTween(Motion.Base)) +
        scaleIn(motionTween(Motion.Medium, Motion.Decelerate), initialScale = 0.94f)

/** 全屏查看器退场：淡出并略微收小，先快速离场，避免遮挡底下的聊天界面过久。 */
fun viewerExit(): ExitTransition =
    fadeOut(motionTween(Motion.Fast)) +
        scaleOut(motionTween(Motion.Base), targetScale = 0.96f)
