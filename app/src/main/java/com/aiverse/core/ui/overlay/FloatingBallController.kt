package com.aiverse.core.ui.overlay

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import com.aiverse.feature.phonecontrol.domain.PhoneControlStatus
import com.petterp.floatingx.FloatingX
import com.petterp.floatingx.assist.FxGravity
import com.petterp.floatingx.listener.control.IFxAppControl

/**
 * 基于 FloatingX 的全局可拖动悬浮球（参照 rikkahub-agent 的 FloatingWindow）。
 *
 * 与旧版手写 WindowManager 球相比：拖动、边缘吸附、显隐动画由 FloatingX 统一承担；
 * 球内容为 Compose 渲染，订阅 [PhoneControlStatus.state] 刷新右上角状态徽标。
 *
 * 单例持有一个悬浮窗控制接口：[install] 完成安装，[show]/[hide] 控制显隐，[cancel] 释放。
 */
object FloatingBallController {

    private const val TAG = "aiverse_phone_control_ball"

    @Volatile
    private var control: IFxAppControl? = null

    fun install(context: Context, status: PhoneControlStatus) {
        if (control != null) return
        val appContext = context.applicationContext
        control = FloatingX.install {
            setTag(TAG)
            setContext(appContext)
            setGravity(FxGravity.LEFT_OR_BOTTOM)
            setOffsetXY(20f, -20f)
            setEnableAnimation(true)
            setLayoutView(ComposeView(appContext).apply {
                setContent { PhoneControlBall(status) }
            })
        }
    }

    fun show() {
        control?.show()
    }

    fun hide() {
        control?.hide()
    }

    fun cancel() {
        control?.cancel()
        control = null
    }

    /** 悬浮球本体：圆形白底 + 机器人图标 + 右上角状态徽标。 */
    @Composable
    private fun PhoneControlBall(status: PhoneControlStatus) {
        val state by status.state.collectAsState()
        val badgeColor = when {
            state.active -> 0xFF3B82F6.toInt()
            state.finished && state.success == false -> 0xFFEF4444.toInt()
            state.finished -> 0xFF34C759.toInt()
            else -> null
        }
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(androidx.compose.ui.graphics.Color(0xE6FFFFFF)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "\uD83E\uDD16")
            if (badgeColor != null) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .offset(x = 14.dp, y = (-14).dp)
                        .background(androidx.compose.ui.graphics.Color(badgeColor)),
                )
            }
        }
    }
}
