package com.nanova.language.meliya.presentation.screens.notification

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.R

// Stitch Color Palette
private val AppBg = Color(0xFF000000)
private val CardBg = Color(0xFF161618)
private val AccentPurple = Color(0xFF7042F5)
private val SwitchInactive = Color(0xFF3C3C43)
private val SubTextColor = Color(0xFF787880)
private val BackBtnBg = Color(0xFF18181A)

@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    NotificationContent(
        uiState = uiState,
        onBack = onBack,
        onToggleStreak = viewModel::toggleStreakReminder,
        onToggleDaily = viewModel::toggleDailyReminder,
        onToggleSmart = viewModel::toggleSmartReminder,
        onToggleWordOfDay = viewModel::toggleWordOfDayReminder
    )
}

@androidx.compose.ui.tooling.preview.Preview(name = "Notifications", widthDp = 393, heightDp = 852)
@Composable
private fun NotificationScreenPreview() =
    com.nanova.language.meliya.presentation.preview.NotificationPreviewContent()

@Composable
fun NotificationContent(
    uiState: NotificationUiState,
    onBack: () -> Unit,
    onToggleStreak: () -> Unit,
    onToggleDaily: () -> Unit,
    onToggleSmart: () -> Unit,
    onToggleWordOfDay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 1. Header with Circular Back Button and Title
            NotificationHeader(onBack = onBack)

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Notifications List
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Item 1: Streak reminder
                NotificationCardItem(
                    iconRes = R.drawable.ic_notif_flame,
                    title = "Streak reminder",
                    description = "When your streak is at risk",
                    isChecked = uiState.streakReminder,
                    onToggle = onToggleStreak
                )

                // Item 2: Daily Reminder
                NotificationCardItem(
                    iconRes = R.drawable.ic_notif_calendar,
                    title = "Daily Reminder",
                    description = "At the time you choose",
                    isChecked = uiState.dailyReminder,
                    onToggle = onToggleDaily
                )

                // Item 3: Smart reminder
                NotificationCardItem(
                    iconRes = R.drawable.ic_notif_clock,
                    title = "Smart reminder",
                    description = "Same time as your last lesson",
                    isChecked = uiState.smartReminder,
                    onToggle = onToggleSmart
                )

                // Item 4: Word of the day reminder
                NotificationCardItem(
                    iconRes = R.drawable.ic_notif_translate,
                    title = "Word of the day reminder",
                    description = "When the Word of the day updates",
                    isChecked = uiState.wordOfDayReminder,
                    onToggle = onToggleWordOfDay
                )
            }

            Spacer(modifier = Modifier.weight(1f, fill = false))
            Spacer(modifier = Modifier.height(32.dp))

        }
    }
}

@Composable
private fun NotificationHeader(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        contentAlignment = Alignment.Center
    ) {
        // Back Button
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(44.dp)
                .clip(CircleShape)
                .background(BackBtnBg)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Go back",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        // Screen Title
        Text(
            text = "Notifications",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = (-0.4).sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun NotificationCardItem(
    iconRes: Int,
    title: String,
    description: String,
    isChecked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Card Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CardBg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onToggle() }
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Icon and Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )

                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        letterSpacing = (-0.3).sp
                    )
                }

                // iOS-Style Toggle Switch
                IosToggleSwitch(
                    checked = isChecked,
                    onCheckedChange = { onToggle() }
                )
            }
        }

        // Subtext Description
        Text(
            text = description,
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = SubTextColor,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun IosToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) AccentPurple else SwitchInactive,
        animationSpec = tween(durationMillis = 220),
        label = "trackColor"
    )

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = tween(durationMillis = 220),
        label = "thumbOffset"
    )

    Box(
        modifier = modifier
            .width(50.dp)
            .height(30.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .shadow(elevation = 3.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
