package com.example.ui.screens.gaming

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameOverlayService : Service() {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var overlayText: TextView? = null
    private var startedAtElapsedRealtime = 0L
    private var latestStats = GamingDeviceStats()
    private var metricsJob: Job? = null

    private val updateOverlay = object : Runnable {
        override fun run() {
            val elapsed = ((SystemClock.elapsedRealtime() - startedAtElapsedRealtime) / 1_000L)
                .coerceAtLeast(0L)
            overlayText?.text = formatOverlayMetrics(latestStats, elapsed)
            mainHandler.postDelayed(this, TIMER_REFRESH_MS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startedAtElapsedRealtime = SystemClock.elapsedRealtime()
        getSharedPreferences(GameOverlayConfig.PREFERENCES, MODE_PRIVATE)
            .edit().putBoolean(KEY_OVERLAY_ACTIVE, true).apply()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_UPDATE_SETTINGS -> {
                applyTextSize()
                return START_NOT_STICKY
            }
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        startAsForegroundService()
        if (overlayView == null) addOverlayWindow()
        if (overlayView == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        applyTextSize()
        mainHandler.removeCallbacks(updateOverlay)
        mainHandler.post(updateOverlay)
        refreshDeviceMetrics()
        return START_NOT_STICKY
    }

    private fun startAsForegroundService() {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(com.example.R.drawable.ic_launcher_foreground)
            .setContentTitle("A05 Brawl Custom overlay is active")
            .setContentText("Tap to return to the gaming dashboard")
            .setContentIntent(openApp)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun addOverlayWindow() {
        val density = resources.displayMetrics.density
        val metricsText = TextView(this).apply {
            setTextColor(0xFFFFFFFF.toInt())
            textSize = GameOverlayConfig.DEFAULT_TEXT_SIZE_SP
            setLineSpacing(0f, 1.05f)
            setPadding((10 * density).toInt(), (7 * density).toInt(), (4 * density).toInt(), (7 * density).toInt())
            maxWidth = (resources.displayMetrics.widthPixels * 0.72f).toInt()
            contentDescription = "Gaming session, RAM, battery and thermal status. Drag to move."
        }
        val closeButton = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            contentDescription = "Close gaming overlay"
            setColorFilter(0xFFFFFFFF.toInt())
            background = null
            setPadding((6 * density).toInt(), (6 * density).toInt(), (8 * density).toInt(), (6 * density).toInt())
            setOnClickListener { stopSelf() }
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = GradientDrawable().apply {
                setColor(0xDD161B22.toInt())
                cornerRadius = 14 * density
                setStroke((1 * density).toInt(), 0xAAFFFFFF.toInt())
            }
            addView(metricsText, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            addView(closeButton, LinearLayout.LayoutParams((40 * density).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (12 * density).toInt()
            y = (120 * density).toInt()
        }

        metricsText.setOnTouchListener(OverlayDragListener(params))
        runCatching { windowManager?.addView(container, params) }
            .onSuccess {
                overlayView = container
                overlayText = metricsText
            }
    }

    private fun applyTextSize() {
        val size = getSharedPreferences(GameOverlayConfig.PREFERENCES, MODE_PRIVATE)
            .getFloat(GameOverlayConfig.TEXT_SIZE_SP, GameOverlayConfig.DEFAULT_TEXT_SIZE_SP)
        overlayText?.textSize = GameOverlayConfig.clampTextSize(size)
    }

    private fun refreshDeviceMetrics() {
        if (metricsJob?.isActive == true) return
        metricsJob = serviceScope.launch {
            while (isActive) {
                latestStats = readGamingDeviceStats(this@GameOverlayService)
                delay(METRICS_REFRESH_MS)
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Gaming overlay",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "Shown while the in-game device information overlay is active" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(updateOverlay)
        serviceScope.cancel()
        overlayView?.let { view -> runCatching { windowManager?.removeView(view) } }
        overlayView = null
        overlayText = null
        getSharedPreferences(GameOverlayConfig.PREFERENCES, MODE_PRIVATE)
            .edit().putBoolean(KEY_OVERLAY_ACTIVE, false).apply()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private class OverlayDragListener(
        private val params: WindowManager.LayoutParams
    ) : View.OnTouchListener {
        private var startX = 0
        private var startY = 0
        private var touchX = 0f
        private var touchY = 0f

        override fun onTouch(view: View, event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - touchX).toInt()
                    params.y = startY + (event.rawY - touchY).toInt()
                    (view.parent as? View)?.let { parent ->
                        runCatching { (parent.context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).updateViewLayout(parent, params) }
                    }
                    return true
                }
            }
            return false
        }
    }

    companion object {
        const val ACTION_STOP = "com.aistudio.a05brawlcustom.action.STOP_GAME_OVERLAY"
        const val ACTION_UPDATE_SETTINGS = "com.aistudio.a05brawlcustom.action.UPDATE_OVERLAY_SETTINGS"
        const val KEY_OVERLAY_ACTIVE = "overlay_active"
        private const val CHANNEL_ID = "gaming_overlay"
        private const val NOTIFICATION_ID = 51
        private const val TIMER_REFRESH_MS = 1_000L
        private const val METRICS_REFRESH_MS = 15_000L

        fun start(context: android.content.Context) {
            val intent = Intent(context, GameOverlayService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun updateSettings(context: android.content.Context) {
            context.startService(Intent(context, GameOverlayService::class.java).setAction(ACTION_UPDATE_SETTINGS))
        }

        fun stop(context: android.content.Context) {
            context.startService(Intent(context, GameOverlayService::class.java).setAction(ACTION_STOP))
        }
    }
}
