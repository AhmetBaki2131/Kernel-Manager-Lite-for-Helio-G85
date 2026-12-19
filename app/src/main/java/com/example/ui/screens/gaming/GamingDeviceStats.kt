package com.example.ui.screens.gaming

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

internal data class GamingDeviceStats(
    val totalRamMb: Long? = null,
    val availableRamMb: Long? = null,
    val lowMemory: Boolean? = null,
    val batteryPercent: Int? = null,
    val batteryTemperatureC: Float? = null,
    val batteryStatus: String? = null,
    val thermalStatus: String? = null
) {
    val usedRamMb: Long?
        get() = totalRamMb?.let { total -> availableRamMb?.let { (total - it).coerceIn(0, total) } }

    val ramUsageFraction: Float?
        get() {
            val total = totalRamMb?.takeIf { it > 0L } ?: return null
            val used = usedRamMb ?: return null
            return (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }
}

internal suspend fun readGamingDeviceStats(context: Context): GamingDeviceStats = withContext(Dispatchers.IO) {
    val ram = runCatching {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        manager?.let {
            ActivityManager.MemoryInfo().also(it::getMemoryInfo)
        }
    }.getOrNull()
    val totalRamMb = ram?.totalMem?.takeIf { it > 0L }?.div(MEGABYTE)
    val availableRamMb = ram?.availMem?.div(MEGABYTE)?.let { available ->
        totalRamMb?.let { available.coerceAtMost(it) }
    }

    val battery = runCatching {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }.getOrNull()
    val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val rawTemperature = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
    val rawBatteryStatus = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1

    val thermalStatus = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        runCatching {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            powerManager?.let { thermalStatusLabel(it.currentThermalStatus) }
        }.getOrNull()
    } else {
        null
    }

    GamingDeviceStats(
        totalRamMb = totalRamMb,
        availableRamMb = availableRamMb,
        lowMemory = ram?.lowMemory,
        batteryPercent = calculateBatteryPercent(level, scale),
        batteryTemperatureC = rawTemperatureToCelsius(rawTemperature),
        batteryStatus = batteryStatusLabel(rawBatteryStatus),
        thermalStatus = thermalStatus
    )
}

internal fun calculateBatteryPercent(level: Int, scale: Int): Int? {
    if (level < 0 || scale <= 0) return null
    return ((level.toLong() * 100L) / scale).toInt().coerceIn(0, 100)
}

internal fun rawTemperatureToCelsius(rawTemperature: Int): Float? =
    rawTemperature.takeIf { it >= 0 }?.div(10f)

internal fun batteryStatusLabel(status: Int): String? = when (status) {
    BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
    BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
    BatteryManager.BATTERY_STATUS_FULL -> "Full"
    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not charging"
    else -> null
}

internal fun thermalStatusLabel(status: Int): String = when (status) {
    PowerManager.THERMAL_STATUS_NONE -> "Normal"
    PowerManager.THERMAL_STATUS_LIGHT -> "Light"
    PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
    PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
    PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
    PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
    PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
    else -> "Unknown"
}

internal fun formatDuration(seconds: Long): String {
    val safeSeconds = seconds.coerceAtLeast(0L)
    val hours = safeSeconds / 3600L
    val minutes = (safeSeconds % 3600L) / 60L
    val remainingSeconds = safeSeconds % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, remainingSeconds)
}

internal fun formatMemory(mb: Long?): String = when {
    mb == null || mb < 0L -> "Unavailable"
    mb >= 1024L -> String.format(Locale.US, "%.1f GB", mb / 1024f)
    else -> "$mb MB"
}

internal fun formatTemperature(celsius: Float?): String =
    celsius?.let { String.format(Locale.US, "%.1f°C", it) } ?: "Unavailable"

private const val MEGABYTE = 1024L * 1024L
