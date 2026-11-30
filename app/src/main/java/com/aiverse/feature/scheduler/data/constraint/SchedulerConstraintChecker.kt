package com.aiverse.feature.scheduler.data.constraint

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.PowerManager
import com.aiverse.feature.scheduler.domain.model.ExecutionConstraint
import com.aiverse.feature.scheduler.domain.model.ScheduledTask
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 执行约束判定（#318 P3）。
 *
 * 轮询 Worker 触发前先按任务上的 [ExecutionConstraint] 复核设备状态：
 * 不满足时本轮跳过并记一条 MISSED 历史，不计入失败重试，下一轮再判定。
 */
@Singleton
class SchedulerConstraintChecker @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    /** 判定结果：[satisfied] 为 false 时 [reason] 给出稳定的英文原因键，供上层映射文案。 */
    data class CheckResult(val satisfied: Boolean, val reason: String? = null)

    fun check(task: ScheduledTask): CheckResult = when (task.executionConstraints) {
        ExecutionConstraint.NONE -> CheckResult(true)
        ExecutionConstraint.CHARGING ->
            if (isCharging()) CheckResult(true) else CheckResult(false, "not_charging")
        ExecutionConstraint.WIFI_ONLY ->
            if (isOnWifi()) CheckResult(true) else CheckResult(false, "not_wifi")
        ExecutionConstraint.IDLE_ONLY ->
            if (isIdle()) CheckResult(true) else CheckResult(false, "not_idle")
    }

    private fun isCharging(): Boolean {
        val battery = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager ?: return false
        return battery.isCharging ||
            battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS) == BatteryManager.BATTERY_STATUS_FULL
    }

    private fun isOnWifi(): Boolean {
        val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val caps = connectivity.getNetworkCapabilities(connectivity.activeNetwork) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    /** 闲置近似判定：屏幕已熄屏即视为闲置；亮屏交互期间不触发闲置任务。 */
    private fun isIdle(): Boolean {
        val power = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return !power.isInteractive
    }
}
