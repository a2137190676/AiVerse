package com.aiverse.core.ui.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import android.graphics.PixelFormat

/**
 * 手机控制期间常驻屏幕顶部的纯信息提示条（参照 rikkahub-agent 的 AgentOverlay）。
 *
 * 仅用于告知用户「AI 正在操作手机 / 当前动作」，窗口以 [WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE]
 * 标记，不拦截任何用户手势；与可拖动的悬浮球 [OverlayBallService] 配合：提示条承载状态文案，
 * 悬浮球承载点击回应用与状态徽标。
 *
 * 未授予悬浮窗权限时静默不显示（纯信息用途，不阻断流程）。
 */
object AgentOverlay {

    private var view: TextView? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    fun canShow(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun show(context: Context, text: String) {
        val app = context.applicationContext
        if (!canShow(app)) return
        mainHandler.post { showInternal(app, text) }
    }

    fun hide(context: Context) {
        val app = context.applicationContext
        mainHandler.post { hideInternal(app) }
    }

    @SuppressLint("RtlHardcoded")
    private fun showInternal(app: Context, text: String) {
        val existing = view
        if (existing != null) {
            existing.text = text
            return
        }
        val wm = app.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return
        val tv = TextView(app).apply {
            this.text = text
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            val padH = (12 * app.resources.displayMetrics.density).toInt()
            val padV = (6 * app.resources.displayMetrics.density).toInt()
            setPadding(padH, padV, padH, padV)
            background = GradientDrawable().apply {
                cornerRadius = 100f
                setColor(0xCC202020.toInt())
            }
        }
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            // 避开状态栏与挖孔摄像头，不遮挡系统时钟。
            y = (64 * app.resources.displayMetrics.density).toInt()
        }
        runCatching { wm.addView(tv, params) }.onSuccess { view = tv }
    }

    private fun hideInternal(app: Context) {
        val v = view ?: return
        view = null
        val wm = app.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return
        runCatching { wm.removeViewImmediate(v) }
    }
}
