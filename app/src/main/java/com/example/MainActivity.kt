package com.example

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.MainScreen
import com.example.ui.MainViewModel
import com.example.ui.theme.A32TurboTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            A32TurboTheme {
                MainScreen(
                    viewModel = viewModel,
                    onOpenDeveloperOptions = {
                        openSettings(
                            Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS),
                            getString(R.string.label_developer_options)
                        )
                    },
                    onOpenBatteryBackgroundSettings = {
                        openSettings(
                            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
                            getString(R.string.label_battery_optimization)
                        )
                    },
                    onOpenAppBatteryUsage = {
                        openSettings(
                            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
                            getString(R.string.label_battery_settings)
                        )
                    },
                    onOpenStorageSettings = {
                        openSettings(
                            Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS),
                            getString(R.string.label_storage_settings)
                        )
                    },
                    onOpenAppSettings = {
                        openSettings(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:$packageName")
                            ),
                            getString(R.string.label_app_details)
                        )
                    },
                    onOpenDeviceCare = {
                        openDeviceCare()
                    }
                )
            }
        }
    }

    private fun openDeviceCare() {
        val samsungDeviceCare = Intent("com.samsung.android.sm.ACTION_DASHBOARD").apply {
            setPackage("com.samsung.android.lool")
        }
        try {
            startActivity(samsungDeviceCare)
        } catch (_: Exception) {
            val launchDeviceCare = packageManager.getLaunchIntentForPackage("com.samsung.android.lool")
            if (launchDeviceCare != null) {
                openSettings(launchDeviceCare, getString(R.string.label_device_care))
            } else {
                openSettings(
                    Intent(Settings.ACTION_SETTINGS),
                    getString(R.string.label_device_care)
                )
            }
        }
    }

    private fun openSettings(intent: Intent, label: String) {
        try {
            startActivity(intent)
        } catch (_: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (_: Exception) {
                viewModel.reportSettingsUnavailable(label)
            }
        }
    }
}
