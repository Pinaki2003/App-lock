package com.personal.applock

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.personal.applock.data.PinManager
import com.personal.applock.service.LockForegroundService
import com.personal.applock.ui.home.HomeScreen
import com.personal.applock.ui.settings.SettingsScreen
import com.personal.applock.ui.setup.SetupScreen
import com.personal.applock.ui.theme.AppLockTheme
import com.personal.applock.util.Permissions

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LockForegroundService.start(this)

        val pinManager = PinManager(this)

        setContent {
            AppLockTheme {
                val navController = rememberNavController()

                val needsSetup = remember {
                    !pinManager.isPinSet() ||
                        !Permissions.isAccessibilityEnabled(this) ||
                        !Permissions.canDrawOverlays(this)
                }
                val start = if (needsSetup) "setup" else "home"

                NavHost(navController = navController, startDestination = start) {
                    composable("setup") {
                        SetupScreen(onDone = {
                            navController.navigate("home") {
                                popUpTo("setup") { inclusive = true }
                            }
                        })
                    }
                    composable("home") {
                        HomeScreen(onOpenSettings = { navController.navigate("settings") })
                    }
                    composable("settings") {
                        SettingsScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
