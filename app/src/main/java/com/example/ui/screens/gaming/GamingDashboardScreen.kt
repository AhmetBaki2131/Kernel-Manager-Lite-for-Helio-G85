package com.example.ui.screens.gaming

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val DEVICE_STATS_REFRESH_MS = 15_000L
private const val SESSION_TICK_MS = 1_000L

@Composable
fun GamingDashboardScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var stats by remember { mutableStateOf(GamingDeviceStats()) }
    var screenVisible by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    var sessionActive by rememberSaveable { mutableStateOf(false) }
    var sessionStartedAt by rememberSaveable { mutableLongStateOf(0L) }
    var elapsedSeconds by rememberSaveable { mutableLongStateOf(0L) }
    val overlayPreferences = remember(context) {
        context.getSharedPreferences(GameOverlayConfig.PREFERENCES, android.content.Context.MODE_PRIVATE)
    }
    var overlayActive by remember {
        mutableStateOf(overlayPreferences.getBoolean(GameOverlayService.KEY_OVERLAY_ACTIVE, false))
    }
    var overlayTextSize by remember {
        mutableFloatStateOf(
            GameOverlayConfig.clampTextSize(
                overlayPreferences.getFloat(GameOverlayConfig.TEXT_SIZE_SP, GameOverlayConfig.DEFAULT_TEXT_SIZE_SP)
            )
        )
    }
    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Settings.canDrawOverlays(context)) {
            GameOverlayService.start(context)
            overlayActive = true
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            screenVisible = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(screenVisible) {
        if (!screenVisible) return@LaunchedEffect
        while (isActive) {
            stats = readGamingDeviceStats(context)
            delay(DEVICE_STATS_REFRESH_MS)
        }
    }

    LaunchedEffect(overlayActive, overlayTextSize) {
        overlayPreferences.edit().putFloat(GameOverlayConfig.TEXT_SIZE_SP, overlayTextSize).apply()
        if (overlayActive) {
            delay(200L)
            GameOverlayService.updateSettings(context)
        }
    }

    LaunchedEffect(screenVisible, sessionActive, sessionStartedAt) {
        if (!screenVisible || !sessionActive) return@LaunchedEffect
        while (isActive) {
            elapsedSeconds = ((SystemClock.elapsedRealtime() - sessionStartedAt) / 1_000L)
                .coerceAtLeast(0L)
            delay(SESSION_TICK_MS)
        }
    }

    DisposableEffect(screenVisible, context) {
        if (!screenVisible || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            onDispose { }
        } else {
            val powerManager = context.getSystemService(PowerManager::class.java)
            val listener = PowerManager.OnThermalStatusChangedListener { status ->
                stats = stats.copy(thermalStatus = thermalStatusLabel(status))
            }
            val registered = powerManager?.let {
                runCatching { it.addThermalStatusListener(listener) }.isSuccess
            } ?: false
            onDispose {
                if (registered) runCatching { powerManager?.removeThermalStatusListener(listener) }
            }
        }
    }

    GamingDashboardContent(
        stats = stats,
        elapsedSeconds = elapsedSeconds,
        sessionActive = sessionActive,
        onStartSession = {
            sessionStartedAt = SystemClock.elapsedRealtime()
            elapsedSeconds = 0L
            sessionActive = true
        },
        onStopSession = {
            elapsedSeconds = ((SystemClock.elapsedRealtime() - sessionStartedAt) / 1_000L)
                .coerceAtLeast(0L)
            sessionActive = false
        },
        onRefresh = { scope.launch { stats = readGamingDeviceStats(context) } },
        overlayActive = overlayActive,
        overlayTextSize = overlayTextSize,
        onToggleOverlay = {
            if (overlayActive) {
                GameOverlayService.stop(context)
                overlayActive = false
            } else if (Settings.canDrawOverlays(context)) {
                GameOverlayService.start(context)
                overlayActive = true
            } else {
                overlayPermissionLauncher.launch(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    )
                )
            }
        },
        onOverlayTextSizeChange = { size ->
            overlayTextSize = GameOverlayConfig.clampTextSize(size)
        }
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun GamingDashboardContent(
    stats: GamingDeviceStats,
    elapsedSeconds: Long,
    sessionActive: Boolean,
    onStartSession: () -> Unit,
    onStopSession: () -> Unit,
    onRefresh: () -> Unit,
    overlayActive: Boolean = false,
    overlayTextSize: Float = GameOverlayConfig.DEFAULT_TEXT_SIZE_SP,
    onToggleOverlay: () -> Unit = {},
    onOverlayTextSizeChange: (Float) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "A05 Brawl Custom",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Gaming device dashboard",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh device stats")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text("Gaming session", style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(formatDuration(elapsedSeconds),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold)
                        Text(
                            if (sessionActive) "Session tracking is active on this device."
                            else "Start a session to track your play time.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(12.dp))
                        if (sessionActive) {
                            OutlinedButton(onClick = onStopSession, modifier = Modifier.fillMaxWidth()) {
                                Text("Stop session")
                            }
                        } else {
                            Button(onClick = onStartSession, modifier = Modifier.fillMaxWidth()) {
                                Text("Start session")
                            }
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    RamMetricCard(stats = stats, modifier = Modifier.weight(1f))
                    MetricCard(
                        title = "Battery",
                        value = stats.batteryPercent?.let { "$it%" } ?: "Unavailable",
                        subtitle = listOfNotNull(
                            formatTemperature(stats.batteryTemperatureC).takeUnless { it == "Unavailable" },
                            stats.batteryStatus
                        ).ifEmpty { listOf("Battery details unavailable") }.joinToString(" · "),
                        icon = { Icon(Icons.Default.BatteryFull, contentDescription = null) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                val thermalSubtitle = when {
                    stats.thermalStatus != null -> "Reported by Android"
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.Q -> "Requires Android 10 or newer"
                    else -> "Thermal status unavailable on this device"
                }
                MetricCard(
                    title = "Android thermal status",
                    value = stats.thermalStatus ?: "Unavailable",
                    subtitle = thermalSubtitle,
                    icon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OverlayControlCard(
                    active = overlayActive,
                    textSizeSp = overlayTextSize,
                    onToggle = onToggleOverlay,
                    onTextSizeChange = onOverlayTextSizeChange
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Game FPS", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Android does not provide another app's live game FPS through the standard APIs.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                Text(
                    "Metrics are read from Android system services. Refreshing pauses when this screen is not visible.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }
        }
    }
}

@Composable
private fun OverlayControlCard(
    active: Boolean,
    textSizeSp: Float,
    onToggle: () -> Unit,
    onTextSizeChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("In-game mini overlay", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Shows session time, RAM, battery, temperature and Android thermal status over your game. Drag it to move; tap × to close.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Text("Overlay text size: ${textSizeSp.toInt()} sp", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = textSizeSp,
                onValueChange = onTextSizeChange,
                valueRange = GameOverlayConfig.MIN_TEXT_SIZE_SP..GameOverlayConfig.MAX_TEXT_SIZE_SP,
                steps = 11,
                modifier = Modifier.testTag("overlay_text_size_slider")
            )
            Button(
                onClick = onToggle,
                modifier = Modifier.fillMaxWidth().testTag("toggle_game_overlay")
            ) {
                Text(if (active) "Stop in-game overlay" else "Enable in-game overlay")
            }
            Text(
                if (active) "Overlay is active. A persistent Android notification is shown while it runs."
                else "Android will ask for permission to display over other apps.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RamMetricCard(stats: GamingDeviceStats, modifier: Modifier = Modifier) {
    val totalRam = stats.totalRamMb
    val usedRam = stats.usedRamMb
    val availableRam = stats.availableRamMb
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp)) {
            Icon(Icons.Default.Memory, contentDescription = null)
            Spacer(Modifier.height(8.dp))
            Text("RAM usage", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                if (totalRam != null && usedRam != null) {
                    "${formatMemory(usedRam)} / ${formatMemory(totalRam)}"
                } else "Unavailable",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                availableRam?.let { "${formatMemory(it)} available" } ?: "System memory unavailable",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            stats.ramUsageFraction?.let { fraction ->
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (stats.lowMemory == true) {
                Spacer(Modifier.height(6.dp))
                Text("Android reports low memory", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp)) {
            icon()
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
