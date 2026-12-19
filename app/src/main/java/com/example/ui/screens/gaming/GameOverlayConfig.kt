package com.example.ui.screens.gaming

internal object GameOverlayConfig {
    const val PREFERENCES = "a05_game_overlay"
    const val TEXT_SIZE_SP = "text_size_sp"
    const val DEFAULT_TEXT_SIZE_SP = 13f
    const val MIN_TEXT_SIZE_SP = 10f
    const val MAX_TEXT_SIZE_SP = 22f

    fun clampTextSize(sizeSp: Float): Float =
        sizeSp.coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
}

internal fun formatOverlayMetrics(stats: GamingDeviceStats, elapsedSeconds: Long): String {
    val ram = if (stats.usedRamMb != null && stats.totalRamMb != null) {
        "RAM ${formatMemory(stats.usedRamMb)} / ${formatMemory(stats.totalRamMb)}"
    } else {
        "RAM unavailable"
    }
    val battery = stats.batteryPercent?.let { "Battery $it%" } ?: "Battery unavailable"
    val temperature = stats.batteryTemperatureC?.let { formatTemperature(it) }
    val thermal = stats.thermalStatus
    val status = listOfNotNull(temperature, thermal).joinToString(" · ")
        .ifBlank { "Device status unavailable" }

    return "${formatDuration(elapsedSeconds)}\n$ram\n$battery · $status"
}
