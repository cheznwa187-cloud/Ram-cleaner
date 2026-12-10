package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onOpenDeveloperOptions: () -> Unit,
    onOpenBatteryBackgroundSettings: () -> Unit,
    onOpenAppBatteryUsage: () -> Unit,
    onOpenStorageSettings: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenDeviceCare: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val boostPhase by viewModel.boostPhase.collectAsStateWithLifecycle()
    val completedTips by viewModel.completedTips.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshStats()
    }

    val scrollState = rememberScrollState()

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
            MaterialTheme.colorScheme.background
        )
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                HeaderSection()

                Spacer(modifier = Modifier.height(16.dp))

                DeviceProfileCard()

                Spacer(modifier = Modifier.height(14.dp))

                TurboBoostSection(
                    boostPhase = boostPhase,
                    onStartBoost = { viewModel.startTurboBoost() },
                    onCancelBoost = { viewModel.cancelTurboBoost() },
                    onDismissResult = { viewModel.dismissBoostResult() },
                    onOpenDeveloperOptions = onOpenDeveloperOptions
                )

                Spacer(modifier = Modifier.height(14.dp))

                LiveDeviceStatusCard(uiState = uiState)

                Spacer(modifier = Modifier.height(12.dp))

                ActionButton(
                    label = stringResource(R.string.btn_refresh_status),
                    accentColor = MaterialTheme.colorScheme.primary,
                    leadingIcon = Icons.Rounded.Refresh,
                    trailingIcon = null,
                    testTag = "refresh_status_button",
                    onClick = { viewModel.refreshStats() }
                )

                TuningChecklistSection(
                    uiState = uiState,
                    completedTips = completedTips,
                    onToggleTip = { viewModel.toggleTip(it) },
                    onOpenDeveloperOptions = onOpenDeveloperOptions,
                    onOpenStorageSettings = onOpenStorageSettings,
                    onOpenDeviceCare = onOpenDeviceCare,
                    onOpenBatteryBackgroundSettings = onOpenBatteryBackgroundSettings
                )

                SectionHeading(
                    text = stringResource(R.string.section_advanced_performance)
                )

                ActionButton(
                    label = stringResource(R.string.btn_developer_options),
                    accentColor = MaterialTheme.colorScheme.secondary,
                    leadingIcon = Icons.Rounded.DeveloperMode,
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "developer_options_button",
                    onClick = onOpenDeveloperOptions
                )

                HelperNote(text = stringResource(R.string.desc_developer_options))

                ActionButton(
                    label = stringResource(R.string.btn_battery_background),
                    accentColor = MaterialTheme.colorScheme.primary,
                    leadingIcon = Icons.Rounded.PowerSettingsNew,
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "battery_background_button",
                    onClick = onOpenBatteryBackgroundSettings
                )

                HelperNote(text = stringResource(R.string.desc_battery_background))

                ActionButton(
                    label = stringResource(R.string.btn_app_battery_usage),
                    accentColor = MaterialTheme.colorScheme.secondary,
                    leadingIcon = Icons.Rounded.Tune,
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "app_battery_usage_button",
                    onClick = onOpenAppBatteryUsage
                )

                Spacer(modifier = Modifier.height(8.dp))

                ActionButton(
                    label = stringResource(R.string.btn_storage_cache),
                    accentColor = MaterialTheme.colorScheme.primary,
                    leadingIcon = Icons.Rounded.Storage,
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "storage_cache_button",
                    onClick = onOpenStorageSettings
                )

                Spacer(modifier = Modifier.height(8.dp))

                ActionButton(
                    label = stringResource(R.string.btn_app_settings),
                    accentColor = MaterialTheme.colorScheme.secondary,
                    leadingIcon = Icons.Rounded.Settings,
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "app_settings_button",
                    onClick = onOpenAppSettings
                )

                SectionHeading(
                    text = stringResource(R.string.section_how_this_works)
                )

                HowThisWorksCard()

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.footer_text),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun HeaderSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.header_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.header_subtitle),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.header_tagline),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun DeviceProfileCard() {
    TurboPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("device_profile_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Smartphone,
                contentDescription = stringResource(R.string.cd_device_profile_icon),
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.section_device_profile),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.device_profile_value),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun LiveDeviceStatusCard(uiState: DeviceStatusUiState) {
    val reading = stringResource(R.string.status_reading)
    val ramText = when (uiState) {
        is DeviceStatusUiState.Loading -> reading
        is DeviceStatusUiState.Ready -> uiState.metrics.ramDisplay
    }
    val storageText = when (uiState) {
        is DeviceStatusUiState.Loading -> reading
        is DeviceStatusUiState.Ready -> uiState.metrics.storageDisplay
    }
    val batteryText = when (uiState) {
        is DeviceStatusUiState.Loading -> reading
        is DeviceStatusUiState.Ready -> uiState.metrics.batteryDisplay
    }
    val statusText = when (uiState) {
        is DeviceStatusUiState.Loading -> uiState.statusMessage
        is DeviceStatusUiState.Ready -> uiState.metrics.statusMessage
    }
    val ramFraction = (uiState as? DeviceStatusUiState.Ready)?.metrics?.ramUsageFraction
    val storageFraction = (uiState as? DeviceStatusUiState.Ready)?.metrics?.storageUsageFraction
    val batteryFraction = (uiState as? DeviceStatusUiState.Ready)?.metrics?.batteryFraction
    val isLowMemory = (uiState as? DeviceStatusUiState.Ready)?.metrics?.isLowMemory == true

    TurboPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_status_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Memory,
                contentDescription = stringResource(R.string.cd_live_status_icon),
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.section_live_status),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        MetricRow(
            icon = Icons.Rounded.Memory,
            label = stringResource(R.string.metric_available_memory),
            value = ramText,
            fraction = ramFraction,
            barColor = if (isLowMemory) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            },
            testTag = "metric_ram_value"
        )

        Spacer(modifier = Modifier.height(12.dp))

        MetricRow(
            icon = Icons.Rounded.Storage,
            label = stringResource(R.string.metric_available_storage),
            value = storageText,
            fraction = storageFraction,
            barColor = MaterialTheme.colorScheme.secondary,
            testTag = "metric_storage_value"
        )

        Spacer(modifier = Modifier.height(12.dp))

        MetricRow(
            icon = Icons.Rounded.BatteryChargingFull,
            label = stringResource(R.string.metric_battery),
            value = batteryText,
            fraction = batteryFraction,
            barColor = MaterialTheme.colorScheme.primary,
            testTag = "metric_battery_value"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall,
            color = if (isLowMemory) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.testTag("device_status_message")
        )
    }
}

@Composable
private fun MetricRow(
    icon: ImageVector,
    label: String,
    value: String,
    fraction: Float?,
    barColor: Color,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(testTag)
            )
        }
        if (fraction != null) {
            Spacer(modifier = Modifier.height(6.dp))
            val animatedProgress by animateFloatAsState(
                targetValue = fraction,
                animationSpec = spring(),
                label = "metric_progress"
            )
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun HowThisWorksCard() {
    TurboPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("how_this_works_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = stringResource(R.string.cd_info_icon),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.how_no_fake_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = stringResource(R.string.how_no_fake_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = stringResource(R.string.how_a32_tip_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = stringResource(R.string.how_a32_tip_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TurboPanelCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(top = 22.dp, bottom = 8.dp)
    )
}

@Composable
private fun HelperNote(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
    )
}

@Composable
private fun ActionButton(
    label: String,
    accentColor: Color,
    leadingIcon: ImageVector,
    trailingIcon: ImageVector?,
    testTag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag(testTag),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = stringResource(R.string.cd_open_settings_icon),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
