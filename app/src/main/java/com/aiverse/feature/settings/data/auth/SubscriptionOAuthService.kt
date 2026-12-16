package com.aiverse.feature.settings.data.auth

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

private const val TAG = "SubscriptionOAuthFgs"

/**
 * 在浏览器完成账号订阅授权期间保持进程存活。
 *
 * ChatGPT 使用 127.0.0.1:1455 本地回调，系统把 AiVerse 切到后台后可能冻结进程或网络，
 * 浏览器随后访问回环地址会直接失败。这里与 RikkaHub 的 OAuthCallbackForegroundService 对齐：
 * 授权期间挂一条低优先级前台通知，直到回调收到或登录取消才释放。
 */
class SubscriptionOAuthService : Service() {
    private var isForeground = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!hasActiveSessions()) {
            stopServiceCompletely()
            return START_NOT_STICKY
        }
        val started = startForegroundCompat()
        notifyForegroundStarted(started)
        if (!started) stopServiceCompletely()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        if (isForeground) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            isForeground = false
        }
        notifyServiceDestroyed()
        super.onDestroy()
    }

    private fun startForegroundCompat(): Boolean = runCatching {
        createNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        isForeground = true
    }.onFailure {
        Log.e(TAG, "Failed to enter foreground", it)
    }.isSuccess

    private fun stopServiceCompletely() {
        if (isForeground) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            isForeground = false
        }
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "账号授权",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            setShowBadge(false)
            enableVibration(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        val contentIntent = launchIntent?.let {
            PendingIntent.getActivity(
                this,
                NOTIFICATION_ID,
                it,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("正在等待浏览器授权")
            .setContentText("请完成账号登录，返回后继续使用（请勿结束 AiVerse）")
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .apply { contentIntent?.let(::setContentIntent) }
            .build()
    }

    companion object {
        private const val ACTION_ACQUIRE = "com.aiverse.action.SUBSCRIPTION_OAUTH_FOREGROUND_ACQUIRE"
        private const val NOTIFICATION_CHANNEL_ID = "subscription_oauth_callback"
        private const val NOTIFICATION_ID = 24_002
        private val FOREGROUND_START_TIMEOUT = 5.seconds

        private val lifecycleLock = Any()
        private val activeSessionIds = mutableSetOf<String>()
        private val pendingForegroundStarts = mutableMapOf<String, CompletableDeferred<Boolean>>()
        private var serviceIsForeground = false

        /** 启动/复用前台保活服务；返回是否已成功进入前台。 */
        internal suspend fun acquire(context: Context, sessionId: String): Boolean {
            val appContext = context.applicationContext
            val foregroundStarted = CompletableDeferred<Boolean>()
            val shouldStartService = synchronized(lifecycleLock) {
                if (!activeSessionIds.add(sessionId)) return true
                if (serviceIsForeground) {
                    foregroundStarted.complete(true)
                    false
                } else {
                    pendingForegroundStarts[sessionId] = foregroundStarted
                    true
                }
            }
            if (shouldStartService) {
                runCatching {
                    val intent = Intent(appContext, SubscriptionOAuthService::class.java).apply {
                        action = ACTION_ACQUIRE
                    }
                    ContextCompat.startForegroundService(appContext, intent)
                }.onFailure {
                    Log.e(TAG, "Unable to start subscription OAuth foreground service", it)
                    synchronized(lifecycleLock) {
                        pendingForegroundStarts.remove(sessionId)?.complete(false)
                    }
                }
            }
            val started = try {
                withTimeoutOrNull(FOREGROUND_START_TIMEOUT) {
                    foregroundStarted.await()
                } == true
            } catch (e: Throwable) {
                release(appContext, sessionId)
                throw e
            }
            if (!started) release(appContext, sessionId)
            return started
        }

        internal fun release(context: Context, sessionId: String) {
            val appContext = context.applicationContext
            synchronized(lifecycleLock) {
                if (!activeSessionIds.remove(sessionId)) return
                pendingForegroundStarts.remove(sessionId)?.cancel()
                if (activeSessionIds.isEmpty()) {
                    serviceIsForeground = false
                    runCatching {
                        appContext.stopService(Intent(appContext, SubscriptionOAuthService::class.java))
                    }
                }
            }
        }

        private fun hasActiveSessions(): Boolean = synchronized(lifecycleLock) {
            activeSessionIds.isNotEmpty()
        }

        private fun notifyForegroundStarted(started: Boolean) {
            synchronized(lifecycleLock) {
                serviceIsForeground = started
                pendingForegroundStarts.values.forEach { it.complete(started) }
                pendingForegroundStarts.clear()
                if (!started) activeSessionIds.clear()
            }
        }

        private fun notifyServiceDestroyed() {
            synchronized(lifecycleLock) {
                serviceIsForeground = false
            }
        }
    }
}
