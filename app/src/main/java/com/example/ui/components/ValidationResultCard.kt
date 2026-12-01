package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.ValidationUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStatusColors

@Composable
fun ValidationResultCard(
    state: ValidationUiState,
    onClearNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val statusColors = LocalStatusColors.current

    val stateKey = when (state) {
        ValidationUiState.Waiting -> "waiting"
        is ValidationUiState.NewWinner -> "new_${state.digits}"
        is ValidationUiState.AlreadyWinner -> "dup_${state.digits}"
    }

    LaunchedEffect(stateKey) {
        when (state) {
            is ValidationUiState.NewWinner -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            is ValidationUiState.AlreadyWinner -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            ValidationUiState.Waiting -> Unit
        }
    }

    AnimatedContent(
        targetState = state,
        contentKey = { current ->
            when (current) {
                ValidationUiState.Waiting -> 0
                is ValidationUiState.NewWinner -> 1
                is ValidationUiState.AlreadyWinner -> 2
            }
        },
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )) togetherWith fadeOut(tween(140))
        },
        label = "validationResultTransition",
        modifier = modifier.fillMaxWidth()
    ) { currentState ->
        when (currentState) {
            ValidationUiState.Waiting -> {
                WaitingBanner()
            }

            is ValidationUiState.NewWinner -> {
                StatusResultBanner(
                    icon = Icons.Rounded.EmojiEvents,
                    iconDescription = stringResource(R.string.cd_trophy_icon),
                    title = stringResource(R.string.status_new_winner),
                    digits = currentState.digits,
                    dateLabel = stringResource(R.string.label_date),
                    dateValue = currentState.formattedDate,
                    secondsRemaining = currentState.secondsRemaining,
                    containerColor = statusColors.winnerContainer,
                    borderColor = statusColors.winnerBorder,
                    contentColor = statusColors.winnerOnContainer,
                    accentColor = statusColors.winnerAccent,
                    onClearNow = onClearNow,
                    cardTestTag = "result_new_winner_card"
                )
            }

            is ValidationUiState.AlreadyWinner -> {
                StatusResultBanner(
                    icon = Icons.Rounded.WarningAmber,
                    iconDescription = stringResource(R.string.cd_warning_icon),
                    title = stringResource(R.string.status_already_winner),
                    digits = currentState.digits,
                    dateLabel = stringResource(R.string.label_registered_on),
                    dateValue = currentState.registeredAtText,
                    secondsRemaining = currentState.secondsRemaining,
                    containerColor = statusColors.duplicateContainer,
                    borderColor = statusColors.duplicateBorder,
                    contentColor = statusColors.duplicateOnContainer,
                    accentColor = statusColors.duplicateAccent,
                    onClearNow = onClearNow,
                    cardTestTag = "result_already_winner_card"
                )
            }
        }
    }
}

@Composable
private fun WaitingBanner() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("result_waiting_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Dialpad,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = stringResource(R.string.waiting_prompt),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.waiting_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StatusResultBanner(
    icon: ImageVector,
    iconDescription: String,
    title: String,
    digits: String,
    dateLabel: String,
    dateValue: String,
    secondsRemaining: Int,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color,
    accentColor: Color,
    onClearNow: () -> Unit,
    cardTestTag: String
) {
    val progress by animateFloatAsState(
        targetValue = (secondsRemaining.toFloat() / ValidationUiState.COUNTDOWN_SECONDS.toFloat())
            .coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 350),
        label = "countdownProgress"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTestTag),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconDescription,
                    tint = accentColor,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = contentColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = contentColor.copy(alpha = 0.08f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.label_digits),
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = digits,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 3.sp
                            ),
                            color = contentColor
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$dateLabel ",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = contentColor.copy(alpha = 0.85f)
                        )
                        Text(
                            text = dateValue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = accentColor,
                trackColor = contentColor.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.countdown_clearing, secondsRemaining),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = contentColor.copy(alpha = 0.8f)
                )

                TextButton(
                    onClick = onClearNow,
                    colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
                    modifier = Modifier.testTag("clear_now_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.action_clear_now),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
