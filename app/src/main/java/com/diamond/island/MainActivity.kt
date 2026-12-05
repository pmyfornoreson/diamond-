package com.diamond.island

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.diamond.core.ui.theme.DiamondTheme
import com.diamond.feature.pill.PillOverlayService
import com.diamond.feature.lockscreen.LockScreen
import com.diamond.feature.controlpanel.ControlPanel
import com.diamond.feature.owl.OwlMascot
import com.diamond.feature.gestures.GestureSurface
import com.diamond.feature.widgets.DiamondClockWidget
import com.diamond.feature.themes.ThemePicker
import com.diamond.feature.settings.SettingsScreen
import com.diamond.feature.media.MediaScreen
import com.diamond.feature.calls.CallsScreen
import com.diamond.feature.health.HealthScreen
import com.diamond.feature.automation.AutomationScreen
import com.diamond.feature.privacy.PrivacyScreen
import com.diamond.feature.productivity.ProductivityScreen
import com.diamond.feature.game.GameScreen
import com.diamond.feature.social.SocialScreen
import com.diamond.feature.notifintel.NotifIntelScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DiamondTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DiamondNavHost()
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        } else {
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try { startService(Intent(this@MainActivity, PillOverlayService::class.java)) } catch (_: Exception) {}
            }, 300)
        }
    }

    override fun onResume() {
        super.onResume()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)) {
            try { startService(Intent(this, PillOverlayService::class.java)) } catch (_: Exception) {}
        }
    }
}

@Composable
fun DiamondNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "home") {
        composable("home") { HomeScreen(nav) }
        composable("onboarding") { OnboardingScreen() }
        composable("lock") { LockScreen() }
        composable("control") { ControlPanel() }
        composable("owl") { OwlMascot() }
        composable("gestures") { GestureSurface() }
        composable("themes") { ThemePicker() }
        composable("media") { MediaScreen() }
        composable("calls") { CallsScreen() }
        composable("health") { HealthScreen() }
        composable("automation") { AutomationScreen() }
        composable("privacy") { PrivacyScreen() }
        composable("productivity") { ProductivityScreen() }
        composable("game") { GameScreen() }
        composable("social") { SocialScreen() }
        composable("notifintel") { NotifIntelScreen() }
        composable("settings") { SettingsScreen() }
        composable("unlock") { UnlockScreen() }
    }
}