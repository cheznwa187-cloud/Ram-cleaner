package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TuningTipId
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TurboSuccess
import java.util.Locale

@Composable
fun TuningChecklistSection(
    uiState: DeviceStatusUiState,
    completedTips: Set<TuningTipId>,
    onToggleTip: (TuningTipId) -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onOpenStorageSettings: () -> Unit,
    onOpenDeviceCare: () -> Unit,
    onOpenBatteryBackgroundSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val metrics = (uiState as? DeviceStatusUiState.Ready)?.metrics
    val animBadge = metrics?.maxAnimationScale?.let { scale ->
        stringResource(
            R.string.tip_anim_badge,
            String.format(Locale.getDefault(), "%.1fx", scale)
        )
    }
    val animBadgeGood = metrics?.maxAnimationScale != null && metrics.maxAnimationScale <= 0.5f

    val storageBadge = metrics?.let {
        stringResource(R.string.tip_storage_badge, it.freeStoragePercent)
    }
    val storageBadgeGood = metrics != null && metrics.freeStoragePercent >= 15

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 22.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.section_tuning_checklist),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = stringResource(
                        R.string.checklist_progress,
                        completedTips.size,
                        TuningTipId.entries.size
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = if (completedTips.size == TuningTipId.entries.size) {
                        TurboSuccess
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        TuningTipCard(
            title = stringResource(R.string.tip_anim_title),
            body = stringResource(R.string.tip_anim_body),
            badgeText = animBadge,
            badgeGood = animBadgeGood,
            actionLabel = stringResource(R.string.tip_anim_action),
            checked = TuningTipId.ANIMATION_SCALES in completedTips,
            testTag = "tip_card_animation_scales",
            onToggle = { onToggleTip(TuningTipId.ANIMATION_SCALES) },
            onActionClick = onOpenDeveloperOptions
        )

        Spacer(modifier = Modifier.height(10.dp))

        TuningTipCard(
            title = stringResource(R.string.tip_storage_title),
            body = stringResource(R.string.tip_storage_body),
            badgeText = storageBadge,
            badgeGood = storageBadgeGood,
            actionLabel = stringResource(R.string.tip_storage_action),
            checked = TuningTipId.STORAGE_FREE in completedTips,
            testTag = "tip_card_storage_free",
            onToggle = { onToggleTip(TuningTipId.STORAGE_FREE) },
            onActionClick = onOpenStorageSettings
        )

        Spacer(modifier = Modifier.height(10.dp))

        TuningTipCard(
            title = stringResource(R.string.tip_ram_plus_title),
            body = stringResource(R.string.tip_ram_plus_body),
            badgeText = null,
            badgeGood = false,
            actionLabel = stringResource(R.string.tip_ram_plus_action),
            checked = TuningTipId.RAM_PLUS in completedTips,
            testTag = "tip_card_ram_plus",
            onToggle = { onToggleTip(TuningTipId.RAM_PLUS) },
            onActionClick = onOpenDeviceCare
        )

        Spacer(modifier = Modifier.height(10.dp))

        TuningTipCard(
            title = stringResource(R.string.tip_sleeping_title),
            body = stringResource(R.string.tip_sleeping_body),
            badgeText = null,
            badgeGood = false,
            actionLabel = stringResource(R.string.tip_sleeping_action),
            checked = TuningTipId.SLEEPING_APPS in completedTips,
            testTag = "tip_card_sleeping_apps",
            onToggle = { onToggleTip(TuningTipId.SLEEPING_APPS) },
            onActionClick = onOpenBatteryBackgroundSettings
        )

        Spacer(modifier = Modifier.height(10.dp))

        TuningTipCard(
            title = stringResource(R.string.tip_trim_title),
            body = stringResource(R.string.tip_trim_body),
            badgeText = null,
            badgeGood = false,
            actionLabel = null,
            checked = TuningTipId.TRIM_BACKGROUND in completedTips,
            testTag = "tip_card_trim_background",
            onToggle = { onToggleTip(TuningTipId.TRIM_BACKGROUND) },
            onActionClick = null
        )
    }
}

@Composable
private fun TuningTipCard(
    title: String,
    body: String,
    badgeText: String?,
    badgeGood: Boolean,
    actionLabel: String?,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit,
    onActionClick: (() -> Unit)?
) {
    val borderColor by animateColorAsState(
        targetValue = if (checked) {
            TurboSuccess.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.outline
        },
        label = "tip_border_color"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onToggle)
            .testTag(testTag),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (checked) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.RadioButtonUnchecked
                    },
                    contentDescription = title,
                    tint = if (checked) {
                        TurboSuccess
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(22.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                if (badgeText != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    val badgeColor: Color = if (badgeGood) {
                        TurboSuccess
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 36.dp, top = 2.dp)
            )

            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.padding(start = 36.dp)
                ) {
                    OutlinedButton(
                        onClick = onActionClick,
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.cd_open_settings_icon),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
