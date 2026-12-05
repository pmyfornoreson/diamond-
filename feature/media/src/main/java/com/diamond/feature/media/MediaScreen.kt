package com.diamond.feature.media

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject
import androidx.lifecycle.ViewModel

@HiltViewModel
class MediaViewModel @Inject constructor(
    @ApplicationContext private val ctx: Context
) : ViewModel() {
    var title by mutableStateOf("No media")
    var artist by mutableStateOf("")
    var playing by mutableStateOf(false)
    var progress by mutableStateOf(0f)
    var volume by mutableStateOf(0.5f)
    var speed by mutableStateOf(1f)
    var sleepTimer by mutableStateOf(0)

    private val audioManager = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val msm = ctx.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val cn = ComponentName(ctx.packageName, "com.diamond.feature.notifications.DiamondNotificationListener")

    fun refresh() {
        volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val sessions = try { msm.getActiveSessions(cn) } catch (e: SecurityException) { emptyList() }
        val c = sessions.firstOrNull()
        if (c != null) {
            val md = c.metadata
            title = md?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Unknown"
            artist = md?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: ""
            val state = c.playbackState
            playing = state?.state == android.media.session.PlaybackState.STATE_PLAYING
            val pos = state?.position ?: 0L
            val dur = md?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
            progress = if (dur > 0) (pos.toFloat() / dur) else 0f
        } else {
            title = "No media"; artist = ""; playing = false; progress = 0f
        }
    }

    fun updateVolume(v: Float) {
        volume = v
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (v * audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)).toInt(), 0)
    }

    fun togglePlay() {
        val c = try { msm.getActiveSessions(cn).firstOrNull() } catch (e: SecurityException) { null }
        if (playing) c?.transportControls?.pause() else c?.transportControls?.play()
    }
}

@Composable
fun MediaScreen(vm: MediaViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) {
        while (true) { vm.refresh(); kotlinx.coroutines.delay(1000) }
    }
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Media", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF2A2A3E)), contentAlignment = Alignment.Center) {
            Text("🎵 ${vm.title}\n${vm.artist}", color = Color.White, fontSize = 14.sp)
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
            Text("⏮", fontSize = 24.sp, color = Color.White)
            Text(if (vm.playing) "⏸" else "▶", fontSize = 32.sp, color = Color.White, modifier = Modifier.clickable { vm.togglePlay() })
            Text("⏭", fontSize = 24.sp, color = Color.White)
        }
        Spacer(Modifier.height(8.dp))
        Text("Progress", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        Slider(value = vm.progress, onValueChange = {}, modifier = Modifier.fillMaxWidth())
        Text("Volume", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        Slider(value = vm.volume, onValueChange = { vm.updateVolume(it) }, modifier = Modifier.fillMaxWidth())
        Text("Speed: ${vm.speed}x", color = Color.White, fontSize = 12.sp)
        Text("Sleep timer: ${vm.sleepTimer} min", color = Color.White, fontSize = 12.sp)
    }
}