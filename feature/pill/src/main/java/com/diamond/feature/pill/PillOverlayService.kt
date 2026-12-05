package com.diamond.feature.pill

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.diamond.core.ui.PillState
import com.diamond.core.ui.PillStateHolder
import com.diamond.core.ui.theme.DiamondTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PillOverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private var composeView: ComposeView? = null

    private val _state = MutableStateFlow<PillState>(PillStateHolder.state.value)
    val state: StateFlow<PillState> = _state

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        startForegroundNotification()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showPill()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        serviceScope.launch {
            PillStateHolder.state.collect { _state.value = it }
        }
        serviceScope.launch {
            val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
            while (true) {
                val now = System.currentTimeMillis()
                val current = PillStateHolder.current()
                when {
                    current is PillState.Notification && now - PillStateHolder.lastNotificationTime > 5000L -> {
                        PillStateHolder.notificationCount = 0
                        PillStateHolder.update(PillState.Clock(fmt.format(Date())))
                    }
                    current is PillState.Expanded && now - PillStateHolder.lastExpandedTime > 3000L -> {
                        PillStateHolder.update(PillState.Clock(fmt.format(Date())))
                    }
                    current is PillState.Clock -> {
                        PillStateHolder.update(PillState.Clock(fmt.format(Date())))
                    }
                    else -> { /* keep other states */ }
                }
                delay(1000)
            }
        }
    }

    private fun startForegroundNotification() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val nm = getSystemService(android.app.NotificationManager::class.java)
            val channel = android.app.NotificationChannel("diamond_pill", "Diamond Pill", android.app.NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(channel)
        }
        val n = androidx.core.app.NotificationCompat.Builder(this, "diamond_pill")
            .setContentTitle("Diamond")
            .setContentText("Pill is running")
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setOngoing(true)
            .build()
        startForeground(1, n)
    }

    private fun showPill() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 40
        }
        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@PillOverlayService)
            setViewTreeSavedStateRegistryOwner(this@PillOverlayService)
            setContent {
                DiamondTheme {
                    PillRoot(state = state, onStateChange = { PillStateHolder.update(it) })
                }
            }
        }
        composeView = view
        windowManager.addView(view, params)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        serviceScope.cancel()
        composeView?.let { windowManager.removeView(it) }
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun setState(service: PillOverlayService, s: PillState) { service._state.value = s }
    }
}