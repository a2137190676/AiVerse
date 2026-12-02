package com.aiverse.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * 全屏查看器（图片/草图/视频/PDF）的统一容器：进入时轻微放大淡入，退出时淡出收起，
 * 且**退出动画播完才真正关闭 dialog**，不再一按返回就瞬间消失。见 issue #413。
 *
 * 对外参数与 [Dialog] 保持一致，调用方只替换函数名即可。
 */
@Composable
fun ViewerDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false
    ),
    content: @Composable () -> Unit
) {
    val visibleState = remember { MutableTransitionState(false).apply { targetState = true } }
    var dismissed by remember { mutableStateOf(false) }

    // 退场动画结束（currentState=false 且不再变化）才通知父级卸载，避免动画被提前打断。
    LaunchedEffect(visibleState.isIdle, visibleState.currentState, dismissed) {
        if (dismissed && visibleState.isIdle && !visibleState.currentState) {
            onDismissRequest()
        }
    }

    Dialog(
        onDismissRequest = {
            if (!dismissed) {
                dismissed = true
                visibleState.targetState = false
            }
        },
        properties = properties
    ) {
        AnimatedVisibility(
            visibleState = visibleState,
            enter = viewerEnter(),
            exit = viewerExit(),
            modifier = Modifier.fillMaxSize()
        ) {
            content()
        }
    }
}
