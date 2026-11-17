package com.nanova.language.meliya.presentation.screens.streak

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.R

// Design color tokens matching stitch spec:
private val ColorAppBg = Color(0xFF141416)
private val ColorCloseBtn = Color(0xFF27272A)
private val ColorGemPillBg = Color(0xCC1B3447)
private val ColorGemPillBorder = Color(0x80235372)
private val ColorCardBg = Color(0xFF1C1C1F)
private val ColorCalendarDayBg = Color(0xFF242428)
private val ColorTextMuted = Color(0xFF8E8E93)
private val ColorWeekDayText = Color(0xFF64646B)
private val ColorTodayOrange = Color(0xFFEA580C)
private val ColorHomeIndicator = Color(0x33FFFFFF)

@Composable
fun DayStreakScreen(
    onClose: () -> Unit = {},
    viewModel: DayStreakViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    DayStreakContent(
        uiState = uiState,
        onClose = onClose,
        onDismissWidgetBanner = { viewModel.dismissWidgetBanner() },
        onPrevMonth = { viewModel.previousMonth() },
        onNextMonth = { viewModel.nextMonth() }
    )
}

@androidx.compose.ui.tooling.preview.Preview(name = "Day streak", widthDp = 393, heightDp = 852)
@Composable
private fun DayStreakScreenPreview() =
    com.nanova.language.meliya.presentation.preview.DayStreakPreviewContent()

@Composable
fun DayStreakContent(
    uiState: DayStreakUiState,
    onClose: () -> Unit,
    onDismissWidgetBanner: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorAppBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Speaker / Notch Indicator
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .size(width = 112.dp, height = 4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Close button (X)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ColorCloseBtn.copy(alpha = 0.7f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onClose
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Gems / Diamond Pill Badge
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ColorGemPillBg)
                        .border(1.dp, ColorGemPillBorder, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_diamond_gem),
                        contentDescription = "Gems icon",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${uiState.gemsCount}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = (-0.2).sp
                    )
                }
            }

            // Hero Streak Flame Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Flame Graphic with Centered Count
                Box(
                    modifier = Modifier
                        .size(width = 128.dp, height = 144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_big_streak_flame),
                        contentDescription = "Streak flame",
                        tint = Color.Unspecified,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Streak Number
                    Text(
                        text = "${uiState.streakCount}",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (uiState.streakCount > 0) Color(0xFFF59E0B) else Color(0xFF555761),
                        modifier = Modifier.padding(top = 32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Day streak",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Practice today to start your streak",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFA1A1AA),
                    textAlign = TextAlign.Center
                )
            }

            // Add Streak Widget Card
            AnimatedVisibility(
                visible = uiState.isWidgetBannerVisible,
                exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ColorCardBg)
                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Illustrated character on cloud
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF60A5FA), Color(0xFF818CF8))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_character_cloud),
                                contentDescription = "Widget character",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Add streak widget",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "on your home screen",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                color = ColorTextMuted
                            )
                        }
                    }

                    // Dismiss button (X)
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onDismissWidgetBanner
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss widget suggestion",
                            tint = Color(0xFF71717A),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Monthly Streak Calendar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                // Month Header Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous month",
                        tint = Color(0xFF71717A),
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onPrevMonth
                            )
                    )

                    Text(
                        text = uiState.currentMonthName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next month",
                        tint = Color(0xFF71717A),
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onNextMonth
                            )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Days of Week Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { day ->
                        Text(
                            text = day,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorWeekDayText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Days Grid (7 columns)
                val days = uiState.days
                val chunkedDays = days.chunked(7)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    chunkedDays.forEach { rowDays ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            rowDays.forEach { dayItem ->
                                CalendarDayChip(dayItem = dayItem)
                            }
                            // Fill remaining empty spots in row
                            repeat(7 - rowDays.size) {
                                Spacer(modifier = Modifier.size(40.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

        }
    }
}

@Composable
private fun CalendarDayChip(
    dayItem: StreakCalendarDay
) {
    if (dayItem.dayNumber == 0) {
        Spacer(modifier = Modifier.size(40.dp))
        return
    }
    if (dayItem.isToday) {
        // Today Highlighted with Golden/Orange Ring & Ambient Glow
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(elevation = 8.dp, shape = CircleShape, spotColor = ColorTodayOrange, ambientColor = ColorTodayOrange)
                .clip(CircleShape)
                .background(ColorCalendarDayBg)
                .border(2.dp, ColorTodayOrange, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${dayItem.dayNumber}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    } else if (dayItem.isStreakDay) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF39234F))
                .border(1.dp, Color(0xFF9B5DE5), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${dayItem.dayNumber}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD8B4FE)
            )
        }
    } else {
        // Standard Day Chip
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ColorCalendarDayBg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${dayItem.dayNumber}",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorTextMuted
            )
        }
    }
}
