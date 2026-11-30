package com.aiverse.core.ui.overlay

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.aiverse.R
import com.aiverse.feature.phonecontrol.domain.PhoneControlStatus
import com.aiverse.feature.settings.data.repository.ToolSafetySettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * 手机控制常驻悬浮球服务（参照 rikkahub-agent 的 FloatingWindow + AgentOverlay）。
 *
 * 悬浮球本体由 [FloatingBallController] 基于 FloatingX 安装，可拖动、带状态徽标；
 * 顶部提示条由 [AgentOverlay] 承载当前动作 / 结果摘要。服务本身只做前台保活、状态订阅与
 * 结束振动反馈；单击回应用、拖动吸附等交互由 FloatingX 与球内 Compose 内容承担。
 *
 * 需要 [Settings.ACTION_MANAGE_OVERLAY_PERMISSION] 悬浮窗权限，未授予时关闭自身。
 */
@AndroidEntryPoint
class OverlayBallService : Service() {

    @Inject
    lateinit var toolSafety: ToolSafetySettingsRepository

    @Inject
    lateinit var phoneControlStatus: PhoneControlStatus

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    /** 上一轮是否已进入完成态，用于只在结束边沿触发一次振动。 */
    private var lastFinished = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundCompat()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_HIDE) {
            detachBall()
            stopSelf()
            return START_NOT_STICKY
        }
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        scope.launch {
            val enabled = toolSafety.overlayBallEnabledFlow.first()
            if (!enabled) {
                stopSelf()
                return@launch
            }
            FloatingBallController.install(this@OverlayBallService, phoneControlStatus)
            FloatingBallController.show()
            observeStatus()
        }
        return START_STICKY
    }

    /** 订阅手机操控状态：刷新顶部提示条文案，并在结束边沿触发振动。 */
    private fun observeStatus() {
        scope.launch {
            phoneControlStatus.state.collect { state ->
                val text = when {
                    state.active -> state.currentAction
                        ?: getString(R.string.overlay_ball_status_running)
                    state.finished && state.success == false -> state.resultSummary
                        ?: getString(R.string.overlay_ball_status_failed)
                    state.finished -> state.resultSummary
                        ?: getString(R.string.overlay_ball_status_done)
                    else -> ""
                }
                if (text.isNotEmpty()) {
                    AgentOverlay.show(this@OverlayBallService, text)
                } else {
                    AgentOverlay.hide(this@OverlayBallService)
                }
                if (state.finished && !lastFinished) {
                    notifyFinished(state.success)
                }
                lastFinished = state.finished
            }
        }
    }

    /** 任务结束反馈：成功短振一下，失败双长振。 */
    private fun notifyFinished(success: Boolean?) {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        vibrator ?: return
        val pattern = if (success == false) longArrayOf(0, 140, 90, 140) else longArrayOf(0, 70)
        runCatching {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }

    private fun detachBall() {
        FloatingBallController.cancel()
        AgentOverlay.hide(this)
    }

    private fun startForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.overlay_ball_channel),
                    NotificationManager.IMPORTANCE_LOW
                )
            )
        }
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.overlay_ball_notification))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        runCatching { startForeground(NOTIFICATION_ID, notification) }
    }

    override fun onDestroy() {
        detachBall()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "overlay_ball"
        private const val NOTIFICATION_ID = 10
        const val ACTION_SHOW = "com.aiverse.action.SHOW_OVERLAY_BALL"
        const val ACTION_HIDE = "com.aiverse.action.HIDE_OVERLAY_BALL"

        /** 开启悬浮球（幂等；需已授予悬浮窗权限，否则服务自动退出）。 */
        fun show(context: Context) {
            val intent = Intent(context, OverlayBallService::class.java).apply { action = ACTION_SHOW }
            runCatching { context.startForegroundService(intent) }
        }

        /** 关闭悬浮球。 */
        fun hide(context: Context) {
            val intent = Intent(context, OverlayBallService::class.java).apply { action = ACTION_HIDE }
            runCatching { context.startForegroundService(intent) }
        }
    }
}
