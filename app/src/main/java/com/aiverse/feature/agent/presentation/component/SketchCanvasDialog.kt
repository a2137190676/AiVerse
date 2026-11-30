package com.aiverse.feature.agent.presentation.component

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.aiverse.R
import compose.icons.FeatherIcons
import compose.icons.feathericons.Check
import compose.icons.feathericons.X
import com.aiverse.core.theme.Brand
import com.aiverse.core.theme.Radius
import com.aiverse.core.theme.Spacing

private enum class SketchTool { PEN, ERASER }

private data class SketchStroke(
    val tool: SketchTool,
    val color: Color,
    val width: Float,
    val points: List<Offset>
)

private val SketchColors = listOf(
    Color.Black,
    Brand.Blue,
    Brand.Sky,
    Brand.Orange,
    Color.Red,
    Brand.IconGray
)

/** 画笔粗细档位（dp）。 */
private val PenWidths = listOf(4f, 8f, 14f)

/** 橡皮独立粗细档位（dp），整体比画笔更粗，便于成片擦除。 */
private val EraserWidths = listOf(12f, 24f, 40f)

/**
 * 全屏手绘草图画布（#325）：画笔 / 颜色 / 粗细 / 橡皮 / 撤销重做 / 清空，
 * 有笔迹时退出先确认放弃；确认后由宿主把导出的位图落盘为图片附件。画布本身不自动发送消息。
 */
@Composable
internal fun SketchCanvasDialog(
    onDismiss: () -> Unit,
    onConfirm: (Bitmap) -> Unit
) {
    val strokes = remember { mutableStateListOf<SketchStroke>() }
    val redoStack = remember { mutableStateListOf<SketchStroke>() }
    var tool by remember { mutableStateOf(SketchTool.PEN) }
    var color by remember { mutableStateOf(Brand.Blue) }
    var penWidthDp by remember { mutableStateOf(8f) }
    var eraserWidthDp by remember { mutableStateOf(24f) }
    var showDiscard by remember { mutableStateOf(false) }
    var paperSize by remember { mutableStateOf(IntSize(1080, 1080)) }

    val hasInk = strokes.isNotEmpty()
    val density = LocalDensity.current
    val currentWidthDp = if (tool == SketchTool.ERASER) eraserWidthDp else penWidthDp

    Dialog(
        onDismissRequest = { if (hasInk) showDiscard = true else onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        val lightBackground = MaterialTheme.colorScheme.background.luminance() > 0.5f
        androidx.compose.runtime.SideEffect {
            dialogWindow?.let { window ->
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = lightBackground
                    isAppearanceLightNavigationBars = lightBackground
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // 顶栏：取消 / 标题 / 确认
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (hasInk) showDiscard = true else onDismiss() }) {
                        Icon(
                            FeatherIcons.X,
                            contentDescription = stringResource(R.string.common_cancel),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = stringResource(R.string.sketch_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onConfirm(renderBitmap(strokes, paperSize)) }) {
                        Icon(
                            FeatherIcons.Check,
                            contentDescription = stringResource(R.string.sketch_confirm),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // 画纸
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = Spacing.lg)
                        .clip(RoundedCornerShape(Radius.mdLarge))
                        .border(Spacing.xs, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(Radius.mdLarge))
                        .background(Color.White)
                        .onSizeChanged { paperSize = it }
                ) {
                    Canvas(
                        modifier = Modifier.fillMaxSize().pointerInput(tool, color, currentWidthDp) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    val widthPx = with(density) { currentWidthDp.dp.toPx() }
                                    strokes.add(SketchStroke(tool, color, widthPx, listOf(start)))
                                    redoStack.clear()
                                },
                                onDrag = { _, delta ->
                                    val index = strokes.lastIndex
                                    if (index < 0) return@detectDragGestures
                                    val last = strokes[index]
                                    strokes[index] = last.copy(
                                        points = last.points + (last.points.last() + delta)
                                    )
                                },
                                onDragEnd = { },
                                onDragCancel = { }
                            )
                        }
                    ) {
                        strokes.forEach { drawStroke(it) }
                    }
                }

                // 工具条
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg, vertical = Spacing.md)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ToolAction(
                            enabled = strokes.isNotEmpty(),
                            onClick = { redoStack.add(strokes.removeAt(strokes.lastIndex)) },
                            label = stringResource(R.string.sketch_undo)
                        )
                        ToolAction(
                            enabled = redoStack.isNotEmpty(),
                            onClick = { strokes.add(redoStack.removeAt(redoStack.lastIndex)) },
                            label = stringResource(R.string.sketch_redo)
                        )
                        ToolAction(
                            enabled = hasInk,
                            onClick = { strokes.clear(); redoStack.clear() },
                            label = stringResource(R.string.sketch_clear)
                        )
                        ToolAction(
                            active = tool == SketchTool.ERASER,
                            onClick = { tool = SketchTool.ERASER },
                            label = stringResource(R.string.sketch_eraser)
                        )
                        ToolAction(
                            active = tool == SketchTool.PEN,
                            onClick = { tool = SketchTool.PEN },
                            label = stringResource(R.string.sketch_pen)
                        )
                    }
                    Spacer(Modifier.height(Spacing.md))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SketchColors.forEach { swatch ->
                            ColorSwatch(
                                color = swatch,
                                selected = color == swatch,
                                onClick = { color = swatch }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        val widths = if (tool == SketchTool.ERASER) EraserWidths else PenWidths
                        widths.forEach { width ->
                            WidthSwatch(
                                width = width,
                                selected = currentWidthDp == width,
                                eraser = tool == SketchTool.ERASER,
                                onClick = {
                                    if (tool == SketchTool.ERASER) eraserWidthDp = width else penWidthDp = width
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false },
            title = { Text(stringResource(R.string.sketch_discard_title)) },
            text = { Text(stringResource(R.string.sketch_discard_message)) },
            confirmButton = {
                Text(
                    text = stringResource(R.string.sketch_discard_leave),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radius.sm))
                        .padding(Spacing.sm)
                        .clickable { onDismiss() }
                )
            },
            dismissButton = {
                Text(
                    text = stringResource(R.string.sketch_discard_stay),
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radius.sm))
                        .padding(Spacing.sm)
                        .clickable { showDiscard = false }
                )
            }
        )
    }
}

@Composable
private fun ToolAction(
    label: String,
    enabled: Boolean = true,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val tint = when {
        active -> MaterialTheme.colorScheme.primary
        enabled -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = tint,
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.sm))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = Spacing.sm, vertical = Spacing.xs)
    )
}

@Composable
private fun ColorSwatch(
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    // 选中环按底色明度取黑白对比色，不套主题主色，避免取色圆被染成蓝色而看不出所选颜色。
    val ringColor = if (!selected) {
        MaterialTheme.colorScheme.outlineVariant
    } else if (color.luminance() > 0.5f) {
        Color.Black
    } else {
        Color.White
    }
    Box(
        modifier = Modifier
            .size(Spacing.lg)
            .clip(CircleShape)
            .background(color)
            .border(
                if (selected) Spacing.sm else Spacing.xs,
                ringColor,
                CircleShape
            )
            .clickable(onClick = onClick)
    )
}

@Composable
private fun WidthSwatch(
    width: Float,
    selected: Boolean,
    eraser: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(Spacing.lg)
            .clip(CircleShape)
            .border(
                if (selected) Spacing.sm else Spacing.xs,
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width.dp)
                .clip(CircleShape)
                .background(
                    if (eraser) MaterialTheme.colorScheme.outlineVariant
                    else MaterialTheme.colorScheme.onSurface
                )
        )
    }
}

private fun DrawScope.drawStroke(stroke: SketchStroke) {
    val path = Path().apply {
        stroke.points.forEachIndexed { index, point ->
            if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
        }
    }
    drawPath(
        path = path,
        color = if (stroke.tool == SketchTool.ERASER) Color.White else stroke.color,
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = stroke.width,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

private fun renderBitmap(strokes: List<SketchStroke>, size: IntSize): Bitmap {
    val width = size.width.coerceAtLeast(1)
    val height = size.height.coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)
    val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    strokes.forEach { stroke ->
        paint.color = if (stroke.tool == SketchTool.ERASER) android.graphics.Color.WHITE else stroke.color.toArgb()
        paint.strokeWidth = stroke.width
        val path = AndroidPath().apply {
            stroke.points.forEachIndexed { index, point ->
                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        }
        canvas.drawPath(path, paint)
    }
    return bitmap
}
