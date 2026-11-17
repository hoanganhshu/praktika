package com.nanova.language.meliya.presentation.screens.adjustplan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.R

// Design tokens matching stitch spec:
private val ColorAppDark = Color(0xFF000000)
private val ColorCardDark = Color(0xFF151517)
private val ColorBtnDark = Color(0xFF1C1C1E)
private val ColorSubText = Color(0xFF9CA3AF)
private val ColorAccentPurpleBg = Color(0xFF231834)
private val ColorAccentPurpleText = Color(0xFFD8B4FE)
private val ColorAccentPurpleIcon = Color(0xFFB57AFF)
private val ColorNeonPurple = Color(0xFFA855F7)
private val ColorBorderSep = Color(0xFF222226)
private val ColorCircleInactive = Color(0xFF38383C)
private val ColorHomeIndicator = Color(0xFF3A3A3C)

@Composable
fun AdjustPlanScreen(
    onBack: () -> Unit = {},
    onNavigateLanguage: () -> Unit = {},
    onStartLesson: (String) -> Unit = {},
    viewModel: AdjustPlanViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    AdjustPlanContent(
        uiState = uiState,
        onBack = onBack,
        onNavigateLanguage = onNavigateLanguage,
        onToggleExpanded = { topicId -> viewModel.toggleTopicExpanded(topicId) },
        onSelectLesson = { lessonId ->
            val lesson = uiState.topics.flatMap { it.lessons }.firstOrNull { it.id == lessonId }
            if (lesson != null && lesson.status != LessonItemStatus.LOCKED) {
                viewModel.selectLesson(lessonId)
                onStartLesson(lessonId)
            }
        },
        onOpenAdjustModal = { viewModel.openAdjustModal() },
        onCloseAdjustModal = { viewModel.closeAdjustModal() },
        onSaveAdjustments = { mins, level ->
            viewModel.saveAdjustments(mins, level)
        }
    )
}

@androidx.compose.ui.tooling.preview.Preview(name = "Adjust plan", widthDp = 393, heightDp = 852)
@Composable
private fun AdjustPlanScreenPreview() =
    com.nanova.language.meliya.presentation.preview.AdjustPlanPreviewContent()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdjustPlanContent(
    uiState: AdjustPlanUiState,
    onBack: () -> Unit,
    onNavigateLanguage: () -> Unit,
    onToggleExpanded: (String) -> Unit,
    onSelectLesson: (String) -> Unit,
    onOpenAdjustModal: () -> Unit,
    onCloseAdjustModal: () -> Unit,
    onSaveAdjustments: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorAppDark)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Close button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ColorBtnDark)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onBack
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color(0xFFA1A1AA),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Placeholder to balance
                Spacer(modifier = Modifier.size(40.dp))
            }

            // Course Overview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val targetLanguageFlag = if (uiState.languageName.equals("Chinese", ignoreCase = true) ||
                    uiState.languageName.contains("Trung")) R.drawable.ic_flag_china else R.drawable.ic_flag_uk

                // Circular target-language flag, cropped to fully cover the circle.
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = targetLanguageFlag),
                        contentDescription = "Target language flag",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Language title with chevron
                Row(
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onNavigateLanguage
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = uiState.languageName,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = (-0.3).sp
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Select language",
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Subtitle Level & Category
                Text(
                    text = uiState.levelCategory,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = ColorSubText
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Adjust plan Pill Button
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ColorAccentPurpleBg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenAdjustModal
                        )
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_sliders_adjust),
                        contentDescription = "Adjust plan",
                        tint = ColorAccentPurpleIcon,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Adjust plan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorAccentPurpleText,
                        letterSpacing = 0.2.sp
                    )
                }
            }

            // HSK tree: level -> categories -> lessons.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(ColorCardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(26.dp))
                    .shadow(16.dp, RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_quarter_progress),
                            contentDescription = null,
                            tint = ColorNeonPurple,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text("HSK 1", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("${uiState.topics.size} chủ đề · ${uiState.topics.sumOf { it.lessons.size }} bài học", color = ColorSubText, fontSize = 13.sp)
                        }
                    }
                    HorizontalDivider(color = ColorBorderSep, thickness = 1.dp)
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        itemsIndexed(uiState.topics, key = { _, topic -> topic.id }) { _, topic ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleExpanded(topic.id) }
                                    .padding(horizontal = 20.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(topic.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    Text(topic.topicNumber, color = ColorSubText, fontSize = 13.sp)
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = null,
                                    tint = ColorSubText,
                                    modifier = Modifier.rotate(if (topic.isExpanded) 0f else 180f)
                                )
                            }
                            AnimatedVisibility(
                                visible = topic.isExpanded,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column(modifier = Modifier.padding(start = 14.dp)) {
                                    topic.units.forEach { unit ->
                                        Column {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(Color(0xFF1B1B1F))
                                                    .padding(horizontal = 18.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(unit.title, color = ColorAccentPurpleText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                                    Text(unit.type, color = ColorSubText, fontSize = 11.sp)
                                                }
                                                Text("${unit.lessons.size} nodes", color = ColorSubText, fontSize = 11.sp)
                                            }
                                            Column(modifier = Modifier.padding(start = 14.dp)) {
                                                unit.lessons.forEachIndexed { index, lesson ->
                                                    LessonRowItem(lesson = lesson, onClick = { onSelectLesson(lesson.id) })
                                                    if (index < unit.lessons.lastIndex) {
                                                        HorizontalDivider(color = ColorBorderSep, thickness = 1.dp)
                                                    }
                                                }
                                            }
                                            HorizontalDivider(color = ColorBorderSep, thickness = 1.dp)
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = ColorBorderSep, thickness = 1.dp)
                        }
                    }
                }
            }

        }

        // Adjust Plan Modal Dialog
        if (uiState.isAdjustingModalOpen) {
            AdjustPlanSettingsDialog(
                currentMinutes = uiState.selectedDailyMinutes,
                currentLevel = uiState.selectedTargetLevel,
                onDismiss = onCloseAdjustModal,
                onSave = onSaveAdjustments
            )
        }
    }
}

@Composable
private fun LessonRowItem(
    lesson: PlanLessonItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Status indicator icon
        when (lesson.status) {
            LessonItemStatus.IN_PROGRESS -> {
                Icon(
                    painter = painterResource(id = R.drawable.ic_quarter_progress),
                    contentDescription = "In progress",
                    tint = ColorNeonPurple,
                    modifier = Modifier.size(24.dp)
                )
            }
            LessonItemStatus.LOCKED -> {
                Box(
                    modifier = Modifier
                        .size(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .border(2.2.dp, ColorCircleInactive, CircleShape)
                    )
                }
            }
            LessonItemStatus.COMPLETED -> {
                Box(
                    modifier = Modifier
                        .size(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Completed",
                            tint = Color.Black,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }

        // Lesson Title
        Text(
            text = lesson.title,
            fontSize = 15.sp,
            fontWeight = if (lesson.status == LessonItemStatus.IN_PROGRESS) FontWeight.Medium else FontWeight.Normal,
            color = if (lesson.status == LessonItemStatus.IN_PROGRESS) Color.White else Color(0xFFE4E4E7),
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdjustPlanSettingsDialog(
    currentMinutes: Int,
    currentLevel: String,
    onDismiss: () -> Unit,
    onSave: (Int, String) -> Unit
) {
    var selectedMinutes by remember { mutableIntStateOf(currentMinutes) }
    var selectedLevel by remember { mutableStateOf(currentLevel) }

    BasicAlertDialog(
        onDismissRequest = onDismiss
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1C1C1E))
                .border(1.dp, Color(0xFF2C2C2E), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Adjust Learning Plan",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close dialog",
                        tint = Color(0xFFA1A1AA),
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(onClick = onDismiss)
                    )
                }

                // Daily Practice Time
                Text(
                    text = "Daily Practice Goal",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorSubText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(10, 15, 20, 30).forEach { mins ->
                        val isSelected = mins == selectedMinutes
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ColorAccentPurpleBg else Color(0xFF27272A))
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) ColorNeonPurple else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedMinutes = mins }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${mins}m",
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) ColorAccentPurpleText else Color.White
                            )
                        }
                    }
                }

                // Target Proficiency Level
                Text(
                    text = "Target Level",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorSubText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("HSK 1").forEach { level ->
                        val isSelected = level == selectedLevel
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ColorAccentPurpleBg else Color(0xFF27272A))
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) ColorNeonPurple else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedLevel = level }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = level,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) ColorAccentPurpleText else Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Save button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(ColorNeonPurple)
                        .clickable { onSave(selectedMinutes, selectedLevel) }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Save Changes",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
