package com.diamond.feature.pill

import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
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

    private val mediaSessionManager by lazy { getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager }
    private val telephonyManager by lazy { getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager }
    private val mediaComponentName by lazy { android.content.ComponentName(this, "com.diamond.feature.notifications.DiamondNotificationListener") }

    @Volatile
    private var currentMediaController: MediaController? = null
    @Volatile
    private var mediaActive = false
    @Volatile
    private var mediaTitle = ""
    @Volatile
    private var mediaArtist = ""
    @Volatile
    private var mediaPlaying = false

    @Volatile
    private var callActive = false
    @Volatile
    private var callCaller = ""
    @Volatile
    private var callStatus = ""

    private val _state = MutableStateFlow<PillState>(PillStateHolder.state.value)
    val state: StateFlow<PillState> = _state

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        try { startForegroundNotification() } catch (_: Exception) {}
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        serviceScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            PillStateHolder.state.collect { _state.value = it }
        }
        // Defer pill view creation to avoid blocking the main thread during service startup.
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            try {
                if (android.provider.Settings.canDrawOverlays(this@PillOverlayService)) showPill()
            } catch (_: Exception) { }
        }
        serviceScope.launch(kotlinx.coroutines.Dispatchers.IO) { registerTelephonyListener() }
        serviceScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
            while (true) {
                refreshMedia()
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
                    current is PillState.Media -> {
                        if (mediaActive) {
                            PillStateHolder.update(PillState.Media(mediaTitle, mediaArtist, mediaPlaying))
                        } else {
                            PillStateHolder.update(PillState.Clock(fmt.format(Date())))
                        }
                    }
                    current is PillState.Call -> {
                        if (callActive) {
                            PillStateHolder.update(PillState.Call(callCaller, callStatus))
                        } else {
                            PillStateHolder.update(PillState.Clock(fmt.format(Date())))
                        }
                    }
                    current is PillState.Clock -> {
                        PillStateHolder.update(PillState.Clock(fmt.format(Date())))
                    }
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
                    PillRoot(
                        state = state,
                        onTap = { handlePillTap() },
                        onMediaToggle = { toggleMedia() },
                        onMediaNext = { skipNext() },
                        onMediaPrev = { skipPrev() },
                        onOpenPhone = { openPhone() }
                    )
                }
            }
        }
        composeView = view
        try { windowManager.addView(view, params) } catch (_: Exception) { composeView = null }
    }

    private fun registerTelephonyListener() {
        val listener = object : PhoneStateListener() {
            override fun onCallStateChanged(state: Int, incomingNumber: String?) {
                when (state) {
                    TelephonyManager.CALL_STATE_RINGING -> {
                        callActive = true
                        callCaller = incomingNumber ?: "Unknown"
                        callStatus = "Incoming"
                    }
                    TelephonyManager.CALL_STATE_OFFHOOK -> {
                        callActive = true
                        if (callCaller.isBlank()) callCaller = "Unknown"
                        callStatus = "Active"
                    }
                    TelephonyManager.CALL_STATE_IDLE -> {
                        callActive = false
                        callCaller = ""
                        callStatus = ""
                    }
                }
            }
        }
        try { telephonyManager.listen(listener, PhoneStateListener.LISTEN_CALL_STATE) } catch (_: Exception) {}
    }

    private fun refreshMedia() {
        val sessions = try { mediaSessionManager.getActiveSessions(mediaComponentName) } catch (_: Exception) { emptyList() }
        val controller = sessions.firstOrNull()
        currentMediaController = controller
        if (controller != null) {
            mediaActive = true
            val md = controller.metadata
            mediaTitle = md?.getString(android.media.MediaMetadata.METADATA_KEY_TITLE) ?: "Unknown"
            mediaArtist = md?.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST) ?: ""
            val ps = controller.playbackState
            mediaPlaying = ps?.state == android.media.session.PlaybackState.STATE_PLAYING
        } else {
            mediaActive = false
            mediaTitle = ""
            mediaArtist = ""
            mediaPlaying = false
            currentMediaController = null
        }
    }

    private fun handlePillTap() {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val now = System.currentTimeMillis()
        val cur = PillStateHolder.current()
        when (cur) {
            is PillState.Expanded, is PillState.Media, is PillState.Call -> {
                PillStateHolder.update(PillState.Clock(fmt.format(Date())))
            }
            else -> {
                if (callActive) PillStateHolder.update(PillState.Call(callCaller.ifBlank { "Unknown" }, callStatus.ifBlank { "Incoming" }))
                else if (mediaActive) PillStateHolder.update(PillState.Media(mediaTitle, mediaArtist, mediaPlaying))
                else PillStateHolder.update(PillState.Expanded)
            }
        }
    }

    private fun toggleMedia() {
        val c = currentMediaController ?: return
        val ps = c.playbackState
        if (ps?.state == android.media.session.PlaybackState.STATE_PLAYING) c.transportControls.pause()
        else c.transportControls.play()
    }

    private fun skipNext() { currentMediaController?.transportControls?.skipToNext() }
    private fun skipPrev() { currentMediaController?.transportControls?.skipToPrevious() }

    private fun openPhone() {
        try { startActivity(Intent(Intent.ACTION_DIAL)) } catch (_: Exception) {}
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