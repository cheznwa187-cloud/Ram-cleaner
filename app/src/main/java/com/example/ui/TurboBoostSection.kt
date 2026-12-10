package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TurboSuccess
import com.example.ui.theme.TurboSuccessDark
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TurboBoostSection(
    boostPhase: BoostPhase,
    onStartBoost: () -> Unit,
    onCancelBoost: () -> Unit,
    onDismissResult: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glowBrush = Brush.radialGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
            Color.Transparent
        )
    )

    val borderColor = when (boostPhase) {
        is BoostPhase.Success -> TurboSuccess.copy(alpha = 0.65f)
        is BoostPhase.CountingDown -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
        is BoostPhase.Idle -> MaterialTheme.colorScheme.outline
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("turbo_boost_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(glowBrush)
                .padding(18.dp)
        ) {
            AnimatedContent(
                targetState = boostPhase,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(initialScale = 0.96f, animationSpec = spring()))
                        .togetherWith(fadeOut(tween(180)))
                },
                contentKey = { phase ->
                    when (phase) {
                        is BoostPhase.Idle -> "idle"
                        is BoostPhase.CountingDown -> "countdown"
                        is BoostPhase.Success -> "success"
                    }
                },
                label = "turbo_boost_phase"
            ) { phase ->
                when (phase) {
                    is BoostPhase.Idle -> {
                        BoostIdleContent(onStartBoost = onStartBoost)
                    }
                    is BoostPhase.CountingDown -> {
                        BoostCountdownContent(
                            phase = phase,
                            onCancelBoost = onCancelBoost
                        )
                    }
                    is BoostPhase.Success -> {
                        BoostSuccessContent(
                            phase = phase,
                            onRunAgain = onStartBoost,
                            onDone = onDismissResult,
                            onOpenDeveloperOptions = onOpenDeveloperOptions
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoostIdleContent(onStartBoost: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = stringResource(R.string.cd_boost_icon),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.boost_card_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.boost_card_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onStartBoost,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("start_turbo_boost_button"),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.background
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.btn_start_boost),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun BoostCountdownContent(
    phase: BoostPhase.CountingDown,
    onCancelBoost: () -> Unit
) {
    val targetSweep = when (phase.secondsRemaining) {
        3 -> 120f
        2 -> 240f
        else -> 360f
    }
    val sweepAngle by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "countdown_sweep"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "countdown_pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.58f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_radius"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.outline

    val stepText = when (phase.stepIndex) {
        0 -> stringResource(R.string.boost_step_1)
        1 -> stringResource(R.string.boost_step_2)
        else -> stringResource(R.string.boost_step_3)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("boost_countdown_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(152.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 10.dp.toPx()
                val diameter = size.minDimension - strokeWidth * 2f
                val topLeft = Offset(
                    (size.width - diameter) / 2f,
                    (size.height - diameter) / 2f
                )
                val arcSize = Size(diameter, diameter)
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxPulseRadius = size.minDimension / 2f

                // Expanding turbo pulse wave
                drawCircle(
                    color = primaryColor.copy(alpha = pulseAlpha),
                    radius = maxPulseRadius * pulseRadius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )

                // Track ring
                drawArc(
                    color = trackColor.copy(alpha = 0.65f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Sweeping gradient progress arc
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColor, secondaryColor, primaryColor),
                        center = center
                    ),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Glowing head indicator on the arc tip
                val tipAngleRad = ((-90f + sweepAngle) * PI / 180.0)
                val arcRadius = diameter / 2f
                val tipX = center.x + (arcRadius * cos(tipAngleRad)).toFloat()
                val tipY = center.y + (arcRadius * sin(tipAngleRad)).toFloat()
                drawCircle(
                    color = primaryColor.copy(alpha = 0.35f),
                    radius = 10.dp.toPx(),
                    center = Offset(tipX, tipY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = Offset(tipX, tipY)
                )
            }

            AnimatedContent(
                targetState = phase.secondsRemaining,
                transitionSpec = {
                    (scaleIn(initialScale = 0.5f, animationSpec = spring(Spring.DampingRatioMediumBouncy)) +
                        fadeIn(tween(150)))
                        .togetherWith(
                            scaleOut(targetScale = 1.35f, animationSpec = tween(180)) +
                                fadeOut(tween(150))
                        )
                },
                label = "countdown_digit"
            ) { seconds ->
                Text(
                    text = seconds.toString(),
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag("countdown_number_text")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedContent(
            targetState = stepText,
            transitionSpec = { fadeIn(tween(200)).togetherWith(fadeOut(tween(150))) },
            label = "countdown_step_text"
        ) { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onCancelBoost,
            modifier = Modifier.testTag("cancel_boost_button")
        ) {
            Text(
                text = stringResource(R.string.btn_cancel_boost),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BoostSuccessContent(
    phase: BoostPhase.Success,
    onRunAgain: () -> Unit,
    onDone: () -> Unit,
    onOpenDeveloperOptions: () -> Unit
) {
    val circleScale = remember { Animatable(0.35f) }
    val burstProgress = remember { Animatable(0f) }
    val checkProgress = remember { Animatable(0f) }

    LaunchedEffect(phase) {
        circleScale.snapTo(0.35f)
        burstProgress.snapTo(0f)
        checkProgress.snapTo(0f)

        launch {
            circleScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        }
        launch {
            checkProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 420,
                    delayMillis = 120,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("boost_success_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(144.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.minDimension / 2f

                // Expanding shockwave rings
                val ringAlpha = (1f - burstProgress.value).coerceIn(0f, 1f)
                if (ringAlpha > 0f) {
                    drawCircle(
                        color = TurboSuccess.copy(alpha = ringAlpha * 0.55f),
                        radius = maxRadius * (0.45f + 0.55f * burstProgress.value),
                        center = center,
                        style = Stroke(width = 3.dp.toPx() * (1f - burstProgress.value * 0.6f))
                    )
                    drawCircle(
                        color = primaryColor.copy(alpha = ringAlpha * 0.4f),
                        radius = maxRadius * (0.35f + 0.52f * burstProgress.value),
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Radiating celebratory particles
                val particleCount = 10
                val particleColors = listOf(TurboSuccess, primaryColor, secondaryColor)
                for (i in 0 until particleCount) {
                    val angle = (i * (360.0 / particleCount)) * PI / 180.0
                    val dist = maxRadius * (0.46f + 0.48f * burstProgress.value)
                    val px = center.x + (dist * cos(angle)).toFloat()
                    val py = center.y + (dist * sin(angle)).toFloat()
                    val dotRadius = (4.dp.toPx() * (1f - burstProgress.value * 0.7f)).coerceAtLeast(1f)
                    if (ringAlpha > 0.02f) {
                        drawCircle(
                            color = particleColors[i % particleColors.size].copy(alpha = ringAlpha),
                            radius = dotRadius,
                            center = Offset(px, py)
                        )
                    }
                }

                // Central emerald badge
                val badgeRadius = (maxRadius * 0.52f) * circleScale.value
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            TurboSuccess.copy(alpha = 0.34f),
                            TurboSuccessDark.copy(alpha = 0.85f)
                        ),
                        center = center,
                        radius = badgeRadius.coerceAtLeast(1f)
                    ),
                    radius = badgeRadius,
                    center = center
                )
                drawCircle(
                    color = TurboSuccess,
                    radius = badgeRadius,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )

                // Animated drawn checkmark
                if (checkProgress.value > 0f) {
                    val r = badgeRadius
                    val checkPath = Path().apply {
                        moveTo(center.x - r * 0.36f, center.y + r * 0.02f)
                        lineTo(center.x - r * 0.08f, center.y + r * 0.30f)
                        lineTo(center.x + r * 0.40f, center.y - r * 0.24f)
                    }
                    val partialPath = Path()
                    val measure = PathMeasure()
                    measure.setPath(checkPath, false)
                    measure.getSegment(
                        startDistance = 0f,
                        stopDistance = measure.length * checkProgress.value,
                        destination = partialPath,
                        startWithMoveTo = true
                    )
                    drawPath(
                        path = partialPath,
                        color = Color.White,
                        style = Stroke(
                            width = 4.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.boost_success_title),
            style = MaterialTheme.typography.labelMedium,
            color = TurboSuccess
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = phase.deltaText ?: phase.availableNowText,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("boost_result_headline")
        )

        Spacer(modifier = Modifier.height(12.dp))

        val storageHealthy = phase.afterMetrics.freeStoragePercent >= 15
        val storageLabel = if (storageHealthy) {
            stringResource(R.string.boost_storage_healthy, phase.afterMetrics.freeStoragePercent)
        } else {
            stringResource(R.string.boost_storage_low, phase.afterMetrics.freeStoragePercent)
        }

        val animScale = phase.afterMetrics.maxAnimationScale
        val animTuned = animScale != null && animScale <= 0.5f
        val animLabel = if (animScale == null) {
            stringResource(R.string.boost_anim_unavailable)
        } else {
            val formattedScale = String.format(Locale.getDefault(), "%.1fx", animScale)
            if (animTuned) {
                stringResource(R.string.boost_anim_tuned, formattedScale)
            } else {
                stringResource(R.string.boost_anim_default, formattedScale)
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ResultStatChip(
                icon = Icons.Rounded.Memory,
                text = phase.availableNowText,
                tint = MaterialTheme.colorScheme.primary
            )
            ResultStatChip(
                icon = Icons.Rounded.Storage,
                text = storageLabel,
                tint = if (storageHealthy) TurboSuccess else MaterialTheme.colorScheme.error
            )
            ResultStatChip(
                icon = if (animTuned) Icons.Rounded.CheckCircle else Icons.Rounded.Speed,
                text = animLabel,
                tint = if (animTuned) TurboSuccess else MaterialTheme.colorScheme.secondary,
                onClick = if (!animTuned) onOpenDeveloperOptions else null
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRunAgain,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("boost_rerun_button"),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_boost_rerun),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(
                onClick = onDone,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("boost_done_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TurboSuccess,
                    contentColor = MaterialTheme.colorScheme.background
                )
            ) {
                Text(
                    text = stringResource(R.string.btn_boost_done),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ResultStatChip(
    icon: ImageVector,
    text: String,
    tint: Color,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = if (onClick != null) {
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
        } else {
            Modifier
        },
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
