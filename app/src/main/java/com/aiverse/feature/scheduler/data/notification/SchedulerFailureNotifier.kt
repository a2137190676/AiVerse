package com.aiverse.feature.scheduler.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.aiverse.MainActivity
import com.aiverse.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 定时任务连续失败的系统通知（#318 P3）。
 *
 * 与会话内通知队列不同：任务在后台触发失败且连续达到阈值时，直接推一条系统通知，
 * 用户点击回到主界面查看执行历史。渠道懒创建，避免重复注册。
 */
@Singleton
class SchedulerFailureNotifier @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private companion object {
        const val CHANNEL_ID = "scheduler_failure"
        const val NOTIFICATION_ID = 1007
    }

    /** 推送一条连续失败通知。[reason] 为失败原因摘要。 */
    fun notifyFailure(taskName: String, reason: String, attempt: Int) {
        ensureChannel()
        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE
        )
        val body = context.getString(R.string.scheduler_failure_notification_body, taskName, reason)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle(context.getString(R.string.scheduler_failure_notification_title))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
        runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build()) }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.scheduler_failure_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.scheduler_failure_channel_desc)
            setShowBadge(true)
        }
        manager.createNotificationChannel(channel)
    }
}
