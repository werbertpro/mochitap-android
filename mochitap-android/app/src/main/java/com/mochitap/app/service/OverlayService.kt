package com.mochitap.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.mochitap.app.MainActivity
import com.mochitap.app.R
import com.mochitap.app.animation.CatMood
import com.mochitap.app.data.Prefs
import com.mochitap.app.overlay.OverlayCatView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class OverlayService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var cat: OverlayCatView? = null
    private lateinit var windowManager: WindowManager

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForegroundCompat()
        if (Settings.canDrawOverlays(this)) attach()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_MOOD -> {
                val mood = runCatching { CatMood.valueOf(intent.getStringExtra(EXTRA_MOOD) ?: "") }.getOrNull()
                if (mood != null) cat?.previewMood(mood)
            }
        }
        if (cat == null && Settings.canDrawOverlays(this)) attach()
        return START_STICKY
    }

    private fun attach() {
        val size = (220 * resources.displayMetrics.density).toInt()
        val view = OverlayCatView(this)
        val params = WindowManager.LayoutParams(
            size,
            size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 48
            y = 180
        }
        view.onDragEnd = { x, y ->
            scope.launch(Dispatchers.IO) {
                Prefs.update { it.copy(posX = x, posY = y) }
            }
        }
        windowManager.addView(view, params)
        cat = view
        scope.launch {
            Prefs.settings().distinctUntilChanged().collect { settings ->
                view.settings = settings
                view.alpha = settings.alpha.coerceIn(0.25f, 1f)
                val px = (220 * settings.size.coerceIn(0.6f, 1.8f) * resources.displayMetrics.density).toInt()
                params.width = px
                params.height = px
                if (!view.isPressed) {
                    params.x = settings.posX
                    params.y = settings.posY
                }
                if (view.isAttachedToWindow) windowManager.updateViewLayout(view, params)
                view.invalidate()
            }
        }
    }

    private fun startForegroundCompat() {
        val channelId = "mochitap"
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(channelId) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    getString(R.string.channel_name),
                    NotificationManager.IMPORTANCE_LOW,
                ).apply { description = getString(R.string.channel_desc) },
            )
        }
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text))
            .setContentIntent(open)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(42, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(42, notification)
        }
    }

    override fun onDestroy() {
        cat?.let { view ->
            view.releaseBus()
            runCatching { windowManager.removeView(view) }
        }
        cat = null
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.mochitap.app.STOP"
        const val ACTION_MOOD = "com.mochitap.app.MOOD"
        const val EXTRA_MOOD = "mood"

        fun start(context: Context) {
            context.startForegroundService(Intent(context, OverlayService::class.java))
        }

        fun stop(context: Context) {
            context.startService(Intent(context, OverlayService::class.java).setAction(ACTION_STOP))
        }

        fun mood(context: Context, mood: String) {
            context.startService(
                Intent(context, OverlayService::class.java)
                    .setAction(ACTION_MOOD)
                    .putExtra(EXTRA_MOOD, mood),
            )
        }
    }
}
