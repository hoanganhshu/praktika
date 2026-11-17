package com.nanova.language.meliya.presentation.screens.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.R
import com.nanova.language.meliya.core.theme.PraktikaTheme

private val BgDark = Color(0xFF0B0C0E)
private val CardDark = Color(0xFF16171C)
private val CardBorder = Color(0x0FFFFFFF)
private val SubTextColor = Color(0xFF8E8E93)
private val GoldOrange = Color(0xFFFF9900)
private val PurplePrimary = Color(0xFF7048E8)

@Composable
fun UserProfileScreen(
    viewModel: UserProfileViewModel,
    onNavigateToPremium: () -> Unit,
    onNavigateToTutor: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    onNavigateToCompletedLessons: () -> Unit = {},
    onNavigateToStreak: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    UserProfileContent(
        state = state,
        onNavigateToPremium = onNavigateToPremium,
        onNavigateToTutor = onNavigateToTutor,
        onSettingsClick = onNavigateToSettings,
        onCompletedLessonsClick = onNavigateToCompletedLessons,
        onStreakClick = onNavigateToStreak,
        onShareClick = { /* Open share invite */ }
    )
}

@Composable
fun UserProfileContent(
    state: UserProfileUiState,
    onNavigateToPremium: () -> Unit,
    onNavigateToTutor: () -> Unit,
    onSettingsClick: () -> Unit = {},
    onCompletedLessonsClick: () -> Unit = {},
    onStreakClick: () -> Unit = {},
    onShareClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. User Profile Header
            UserProfileHeader(
                userName = state.userName,
                userEmail = state.userEmail,
                onSettingsClick = onSettingsClick
            )

            // 2. Streak Card ("Đường nét")
            StreakCard(
                streakDays = state.streakDaysList,
                currentStreak = state.currentStreakDays,
                bestStreak = state.bestStreakDays,
                onClick = onStreakClick
            )

            // 3. Tutor Card ("Gia sư của mình")
            MyTutorCard(
                tutorName = state.tutorName,
                tutorAccent = state.tutorAccent,
                onClick = onNavigateToTutor
            )

            // 4. Share Card
            ShareCard(
                onShareClick = onShareClick
            )

            // 5. Completed Lessons Card ("Buổi học đã hoàn thành")
            CompletedLessonsCard(
                completedCount = state.completedCount,
                lessons = state.recentLessons,
                targetLanguage = state.targetLanguage,
                onClick = onCompletedLessonsClick
            )
        }
    }
}

@Composable
private fun UserProfileHeader(
    userName: String,
    userEmail: String,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Lilac Cute Character Avatar
            CuteSmileyFace(
                backgroundColor = Color(0xFF9278FB),
                faceColor = Color(0xFF36195E),
                modifier = Modifier.size(48.dp)
            )

            Column {
                Text(
                    text = userName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = (-0.2).sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = userEmail,
                    fontSize = 12.sp,
                    color = SubTextColor,
                    fontWeight = FontWeight.Normal
                )
            }
        }

        // Settings Button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF20222A))
                .border(1.dp, Color.White.copy(alpha = 0.05f), CircleShape)
                .clickable { onSettingsClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun StreakCard(
    streakDays: List<StreakDay>,
    currentStreak: Int,
    bestStreak: Int,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardDark)
            .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Streak",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = (-0.2).sp
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_pencil_edit),
                    contentDescription = null,
                    tint = SubTextColor,
                    modifier = Modifier.size(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 7-Day Indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                streakDays.forEach { day ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (day.hasFire) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (day.isToday) GoldOrange.copy(alpha = 0.20f)
                                        else Color(0xFF24252B)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day.isToday) {
                                    Text(text = "🔥", fontSize = 17.sp)
                                } else {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_fire_streak),
                                        contentDescription = null,
                                        tint = Color(0xFF62626A),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = day.label,
                                fontSize = 12.sp,
                                fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (day.isToday) GoldOrange else SubTextColor
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xB3272932))
                            )
                            Text(
                                text = day.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SubTextColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.05f))
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Stats row (Current vs Best)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Current streak
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CURRENT STREAK",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SubTextColor,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "🔥", fontSize = 16.sp)
                        Text(
                            text = "$currentStreak days",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Right: Best streak
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PERSONAL BEST",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SubTextColor,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "🔥", fontSize = 16.sp)
                        Text(
                            text = "$bestStreak days",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MyTutorCard(
    tutorName: String,
    tutorAccent: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CardDark)
            .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
            .clickable { onClick() }
    ) {
        // Tutor 3D Avatar Image on the right edge
        Image(
            painter = painterResource(id = R.drawable.tutor_leo),
            contentDescription = "3D AI Tutor $tutorName",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .height(148.dp)
                .width(180.dp),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter
        )

        // Text Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "My tutor",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = (-0.2).sp
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = SubTextColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Text(
                    text = tutorName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tutorAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SubTextColor
                )
            }
        }
    }
}

@Composable
private fun ShareCard(
    onShareClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardDark)
            .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Purple Smiley with Heart Badge
                Box(modifier = Modifier.size(44.dp)) {
                    CuteSmileyFace(
                        backgroundColor = Color(0xFF8E72F5),
                        faceColor = Color(0xFF301659),
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "❤️",
                        fontSize = 11.sp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                    )
                }

                Column {
                    Text(
                        text = "Share Meliya",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Learn together",
                        fontSize = 12.sp,
                        color = SubTextColor
                    )
                }
            }

            // Invite Button
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PurplePrimary)
                    .clickable { onShareClick() }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Invite friends",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun CompletedLessonsCard(
    completedCount: Int,
    lessons: List<CompletedLessonItem>,
    targetLanguage: String,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardDark)
            .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Completed lessons",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = (-0.2).sp
                )
                Text(
                    text = "$completedCount",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD1D5DB)
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = SubTextColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Lesson rows
            lessons.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Lesson Thumbnail with UK Flag Badge
                        Box(
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF26243A))
                                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0x998667FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color.White.copy(alpha = 0.7f))
                                    )
                                }
                            }

                            // Badge follows the language being learned.
                            Image(
                                painter = painterResource(
                                    id = when (targetLanguage.lowercase()) {
                                        "chinese", "mandarin", "中文", "tiếng trung" -> R.drawable.ic_flag_china
                                        "vietnamese", "tiếng việt" -> R.drawable.ic_flag_vietnam
                                        else -> R.drawable.ic_flag_uk
                                    }
                                ),
                                contentDescription = targetLanguage,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .border(1.dp, Color.Black, CircleShape)
                            )
                        }

                        Column {
                            Text(
                                text = item.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.category,
                                fontSize = 12.sp,
                                color = SubTextColor
                            )
                        }
                    }

                    // Completion Date
                    Text(
                        text = item.date,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SubTextColor
                    )
                }
            }
        }
    }
}

@Composable
private fun CuteSmileyFace(
    backgroundColor: Color,
    faceColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.65f)) {
            val eyeRadius = size.width * 0.09f
            val eyeY = size.height * 0.36f
            // Left eye
            drawCircle(
                color = faceColor,
                radius = eyeRadius,
                center = Offset(size.width * 0.32f, eyeY)
            )
            // Right eye
            drawCircle(
                color = faceColor,
                radius = eyeRadius,
                center = Offset(size.width * 0.68f, eyeY)
            )
            // Smile arc
            drawArc(
                color = faceColor,
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(size.width * 0.28f, size.height * 0.40f),
                size = Size(size.width * 0.44f, size.height * 0.34f),
                style = Stroke(
                    width = size.width * 0.10f,
                    cap = StrokeCap.Round
                )
            )
        }
    }
}

@Preview(name = "User Profile Screen", showBackground = true)
@Composable
fun UserProfilePreview() {
    PraktikaTheme(darkTheme = true) {
        UserProfileContent(
            state = UserProfileUiState(),
            onNavigateToPremium = {},
            onNavigateToTutor = {}
        )
    }
}
