package com.doar.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.doar.app.navigator.AppNavigation
import com.doar.app.navigator.AppNavigator
import com.doar.app.ui.theme.DoaappTheme
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import com.doar.app.navigator.Screen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var navigator: AppNavigator

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
        } else {
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        askNotificationPermission()
        checkIntentForNavigation(intent)
        enableEdgeToEdge()
        setContent {
            DoaappTheme {
                AppNavigation()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        checkIntentForNavigation(intent)
    }

    private fun checkIntentForNavigation(intent: Intent?) {
        intent?.extras?.let { bundle ->
            val type = bundle.getString("type")

            when (type) {
                "CHAT_MESSAGE" -> {
                    val offerId = bundle.getString("offerId")
                    val offerName = bundle.getString("offerName") ?: "Chat"

                    if (offerId != null) {
                        navigator.navigateTo(Screen.OfferChat.createRoute(offerId, offerName))
                    }
                }
                "OFFER_REQUEST" -> {
                    navigator.navigateTo(Screen.Requests.route)
                }
                else -> {
                    }
            }
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}




