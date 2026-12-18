package com.aiverse.feature.agent.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aiverse.R
import compose.icons.FeatherIcons
import compose.icons.feathericons.ChevronDown
import compose.icons.feathericons.ChevronUp
import compose.icons.feathericons.ChevronsDown
import compose.icons.feathericons.ChevronsUp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** 滚动停止后按钮在屏上多停留的时间，之后自动淡出，避免长期遮挡正文。 */
internal const val MESSAGE_JUMPER_HIDE_DELAY_MS = 1500L

/**
 * 消息导航按钮：贴在消息列表一侧的一列圆形按钮，从上到下依次是
 * 跳到最上方、上一条、下一条、滚到最下方。
 *
 * 只在「刚滚过列表」的短窗口内出现（见调用处的滚动监听），不滚动时不占位、不遮挡内容。
 * 位置固定在右侧并垂直居中；显示与否由偏好设置里的「消息导航按钮」开关控制。
 *
 * [onJumpStart] 在每次跳转前调用：调用方要借此退出「贴底跟随」，否则列表的贴底校准
 * 会在下一帧把视口拽回底部，表现为「跳上去又自己回来」。[onJumpToBottom] 在跳到底部
 * 之后调用，用于恢复跟随。
 *
 * [items] 是列表的全部渲染项，[isAnchor] 判定其中哪一项是「对话正文」。上一条 / 下一条只在正文项
 * 之间移动：整轮折叠头、思考块、工具卡片与分组都不是正文，会被略过，不会成为落脚点。
 */
@Composable
internal fun BoxScope.ChatMessageJumper(
    show: Boolean,
    scope: CoroutineScope,
    state: LazyListState,
    items: List<ChatRenderItem>,
    isAnchor: (ChatRenderItem) -> Boolean,
    onJumpStart: () -> Unit = {},
    onJumpToBottom: () -> Unit = {}
) {
    AnimatedVisibility(
        visible = show,
        modifier = Modifier.align(Alignment.CenterEnd),
        enter = slideInHorizontally(initialOffsetX = { it * 2 }),
        exit = slideOutHorizontally(targetOffsetX = { it * 2 })
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 跳到最上方：首条消息。
            JumperButton(
                description = stringResource(R.string.chat_message_jumper_top),
                onClick = {
                    onJumpStart()
                    scope.launch { state.scrollToItem(0) }
                }
            ) {
                Icon(
                    imageVector = FeatherIcons.ChevronsUp,
                    contentDescription = null,
                    modifier = Modifier.padding(4.dp)
                )
            }
            // 上一条：视口顶部之前最近的一条正文；前面没有正文时停到列表最上方。
            JumperButton(
                description = stringResource(R.string.chat_message_jumper_previous),
                onClick = {
                    onJumpStart()
                    scope.launch {
                        var index = minOf(state.firstVisibleItemIndex, items.size) - 1
                        while (index >= 0 && !isAnchor(items[index])) index--
                        state.animateScrollToItem(index.coerceAtLeast(0))
                    }
                }
            ) {
                Icon(
                    imageVector = FeatherIcons.ChevronUp,
                    contentDescription = null,
                    modifier = Modifier.padding(4.dp)
                )
            }
            // 下一条：视口顶部之后最近的一条正文；后面没有正文时停到列表最下方。
            JumperButton(
                description = stringResource(R.string.chat_message_jumper_next),
                onClick = {
                    onJumpStart()
                    scope.launch {
                        var index = state.firstVisibleItemIndex + 1
                        while (index < items.size && !isAnchor(items[index])) index++
                        if (index < items.size) {
                            state.animateScrollToItem(index)
                        } else {
                            val lastIndex = state.layoutInfo.totalItemsCount - 1
                            if (lastIndex >= 0) {
                                state.scrollToItem(lastIndex, Int.MAX_VALUE)
                                onJumpToBottom()
                            }
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = FeatherIcons.ChevronDown,
                    contentDescription = null,
                    modifier = Modifier.padding(4.dp)
                )
            }
            // 滚到最下方：最后一项贴底（Int.MAX_VALUE 让 LazyColumn 自己刹到底部）。
            JumperButton(
                description = stringResource(R.string.chat_message_jumper_bottom),
                onClick = {
                    onJumpStart()
                    scope.launch {
                        val lastIndex = state.layoutInfo.totalItemsCount - 1
                        if (lastIndex >= 0) {
                            state.scrollToItem(lastIndex, Int.MAX_VALUE)
                            onJumpToBottom()
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = FeatherIcons.ChevronsDown,
                    contentDescription = null,
                    modifier = Modifier.padding(4.dp)
                )
            }
        }
    }
}

/** 单个跳转按钮：圆形、半透明表面色，与消息卡片同一层次。 */
@Composable
private fun JumperButton(
    description: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        // 用无点击重载的 Surface + clickable：形状裁剪先于点击，水波纹不会溢出圆角。
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        shape = CircleShape,
        tonalElevation = 4.dp,
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp).copy(alpha = 0.65f)
    ) {
        // contentDescription 挂在按钮语义上，四个方向在无障碍读屏里能区分开。
        content()
    }
}
