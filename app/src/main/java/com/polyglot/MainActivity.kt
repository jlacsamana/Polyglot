package com.polyglot

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.polyglot.services.PolyglotOverlayService
import com.polyglot.ui.theme.PolyglotTheme
import java.util.jar.Manifest
import androidx.core.net.toUri

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission is granted. You can start the service.
                startMyService()
            } else {
                // Explain to the user that the feature is unavailable because the
                // features requires a permission that the user has denied.
                // TODO: Show a rationale to the user.
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        checkAndStartService()
    }

    private fun startMyService() {
        val serviceIntent = Intent(this, PolyglotOverlayService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)
    }

    private fun stopMyService() {
        val serviceIntent = Intent(this, PolyglotOverlayService::class.java)
        stopService(serviceIntent)
    }


    private fun checkAndStartService() {
        // First, check for POST_NOTIFICATIONS on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    "android.permission.POST_NOTIFICATIONS" // Use Manifest.permission
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Notification permission granted, now check for overlay permission
                    checkOverlayPermissionAndStartService()
                }
                shouldShowRequestPermissionRationale("android.permission.POST_NOTIFICATIONS") -> {
                    // TODO: Show an educational UI to the user explaining why the notification permission is needed.
                    // Then, request the permission again.
                    requestPostNotificationsPermissionLauncher.launch("android.permission.POST_NOTIFICATIONS")
                }
                else -> {
                    // Directly ask for the notification permission.
                    requestPostNotificationsPermissionLauncher.launch("android.permission.POST_NOTIFICATIONS")
                }
            }
        } else {
            // For older versions, POST_NOTIFICATIONS is not needed.
            // Proceed to check overlay permission.
            checkOverlayPermissionAndStartService()
        }
    }

    private fun checkOverlayPermissionAndStartService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Settings.canDrawOverlays(this)) {
                // Overlay permission is granted. Start the service.
                startMyService()
            } else {
                // Overlay permission is not granted. Request it.
                // TODO: You might want to show a rationale here explaining why
                // the overlay permission is needed before redirecting to settings.
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    "package:$packageName".toUri()
                )
                requestOverlayPermissionLauncher.launch(intent)
            }
        } else {
            // On versions prior to M, SYSTEM_ALERT_WINDOW is granted at install time
            // if declared in the manifest.
            startMyService()
        }
    }

    private val requestPostNotificationsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // After notification permission is granted, check for overlay permission
                checkOverlayPermissionAndStartService()
            } else {
                // Explain to the user that the feature is unavailable because the
                // notification permission was denied.
                // TODO: Show a rationale to the user.
            }
        }

    private val requestOverlayPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            // After returning from settings, check if permission was granted
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (Settings.canDrawOverlays(this)) {
                    startMyService()
                } else {
                    // Explain to the user that the overlay permission is necessary
                    // TODO: Show a rationale to the user.
                }
            } else {
                // On versions prior to M, this permission is granted at install time
                startMyService()
            }
        }

}



@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PolyglotTheme {
        Greeting("Android")
    }
}