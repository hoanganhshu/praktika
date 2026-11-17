package com.nanova.language.meliya.presentation.screens.lesson

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.withFrameNanos
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.R
import com.nanova.language.meliya.core.theme.PraktikaTheme

private val BgScreen = Color(0xFF0C0C0E)
private val TopBarBg = Color(0xF208080A)
private val CardBg = Color(0xFF18191D)
private val CardBorder = Color(0xFF272830)
private val PillBg = Color(0xFF1B1C21)
private val PillBorder = Color(0x20FFFFFF)
private val PurpleGlow = Color(0x737C4DFF)
private val ActivePurple = Color(0xFF7C4DFF)
private val ActiveGreen = Color(0xFF22C55E)
private val CompletedNodeBg = Color(0xFF1E1B30)
private val CompletedNodeBorder = Color(0xFF12111D)
private val CompletedCheckBg = Color(0xFF22C55E)
private val NodeIconPurple = Color(0xFF8C67FF)
private val SubtitleText = Color(0xFFA1A1AA)
private val TextWhite = Color(0xFFFFFFFF)
private val TextLightZinc = Color(0xFFF4F4F5)
private val TextMutedZinc = Color(0xFF71717A)

@Composable
fun LessonRoadmapScreen(
    onStartLesson: (String) -> Unit = {},
    onUpgradeClick: () -> Unit = {},
    onLanguageClick: () -> Unit = {},
    onAdjustPlanClick: () -> Unit = {},
    onStreakClick: () -> Unit = {},
    viewModel: LessonRoadmapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LessonRoadmapContent(
        uiState = uiState,
        onSelectLesson = { nodeId ->
            viewModel.selectLesson(nodeId)
            val selected = uiState.nodes.firstOrNull { it.id == nodeId }
            if (selected != null && selected.status != LessonStatus.LOCKED) {
                onStartLesson(nodeId)
            }
        },
        onUpgradeClick = {
            onUpgradeClick()
        },
        onLanguageClick = onLanguageClick,
        onAdjustPlanClick = onAdjustPlanClick,
        onStreakClick = onStreakClick
    )
}

@androidx.compose.ui.tooling.preview.Preview(
    name = "Lesson roadmap",
    showBackground = true,
    backgroundColor = 0xFF0C0C0E,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun LessonRoadmapScreenPreview() {
    PraktikaTheme(darkTheme = true) {
        LessonRoadmapContent(
            uiState = lessonPreviewState(),
            onSelectLesson = {},
            onUpgradeClick = {},
            onLanguageClick = {},
            onAdjustPlanClick = {},
            onStreakClick = {}
        )
    }
}

private fun lessonPreviewState() = LessonRoadmapUiState(
    languageName = "English",
    streakCount = 5,
    unitLevel = "A2",
    unitTopic = "Personal Information and Identification",
    unitTitle = "Present Simple: Be & Have",
    selectedNodeId = "ranking",
    isLoading = false,
    nodes = listOf(
        LessonNodeItem("ranking", "Ranking", "Current lesson", LessonStatus.IN_PROGRESS, LessonNodeType.TROPHY, 20, 6, 0, "Present Simple: Be & Have"),
        LessonNodeItem("skimming", "Skimming", "Locked", LessonStatus.LOCKED, LessonNodeType.CLOSED_BOOK, 20, 7, 44, "Reading Application Forms"),
        LessonNodeItem("inferring", "Inferring meaning", "Locked", LessonStatus.LOCKED, LessonNodeType.READING, 20, 8, 0),
        LessonNodeItem("paraphrase", "Paraphrase", "Locked", LessonStatus.LOCKED, LessonNodeType.TARGET, 25, 8, -44),
        LessonNodeItem("summary", "Summarizing", "Locked", LessonStatus.LOCKED, LessonNodeType.TROPHY, 30, 10, 0)
    )
)

@Composable
fun LessonRoadmapContent(
    uiState: LessonRoadmapUiState,
    onSelectLesson: (String) -> Unit,
    onUpgradeClick: () -> Unit,
    onLanguageClick: () -> Unit,
    onAdjustPlanClick: () -> Unit = {},
    onStreakClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    LaunchedEffect(uiState.selectedNodeId, uiState.nodes.size) {
        val activeIndex = uiState.nodes.indexOfFirst { it.id == uiState.selectedNodeId }
        if (activeIndex >= 0) {
            // Three items precede the first lesson: top spacer, unit card and spacer.
            val targetIndex = activeIndex + 3
            // First make the real item measurable. Its height is not fixed because section
            // labels and lesson titles vary, so a guessed dp offset drifts down the roadmap.
            listState.scrollToItem(targetIndex)
            withFrameNanos { }
            val layout = listState.layoutInfo
            val item = layout.visibleItemsInfo.firstOrNull { it.index == targetIndex }
            if (item != null) {
                val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                val itemCenter = item.offset + item.size / 2f
                listState.animateScrollBy(itemCenter - viewportCenter)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgScreen)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Navigation / Status Header Bar
            LessonTopBar(
                languageName = uiState.languageName,
                streakCount = uiState.streakCount,
                isVip = uiState.isVip,
                onLanguageClick = onLanguageClick,
                onUpgradeClick = onUpgradeClick,
                onStreakClick = onStreakClick
            )

            // Scrollable Learning Path Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item { Spacer(modifier = Modifier.height(6.dp)) }
                    item {
                        UnitHeaderCard(
                            unitLevel = uiState.unitLevel,
                            unitTopic = uiState.unitTopic,
                            unitTitle = uiState.unitTitle,
                            onClick = onAdjustPlanClick
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                    itemsIndexed(uiState.nodes, key = { _, node -> node.id }) { index, node ->
                        LessonPathItem(
                            node = node,
                            showSectionTitle = index > 0,
                            selected = uiState.selectedNodeId == node.id,
                            onNodeClick = onSelectLesson
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun LessonPathItem(
    node: LessonNodeItem,
    showSectionTitle: Boolean,
    selected: Boolean,
    onNodeClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        node.sectionTitle?.takeIf { showSectionTitle }?.let { title ->
            Text(
                text = title,
                color = Color(0xFF8F8F93),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF181818))
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            )
        }
        Box(
            modifier = Modifier.fillMaxWidth().height(132.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            PraktikaLessonNode(
                node = node,
                selected = selected,
                modifier = Modifier.offset(x = node.horizontalOffsetDp.dp),
                onClick = { onNodeClick(node.id) }
            )
        }
    }
}

@Composable
private fun LessonTopBar(
    languageName: String,
    streakCount: Int,
    isVip: Boolean,
    onLanguageClick: () -> Unit,
    onUpgradeClick: () -> Unit,
    onStreakClick: () -> Unit = {}
) {
    val languageFlag = if (languageName.equals("Chinese", ignoreCase = true) || languageName.contains("Trung")) {
        R.drawable.ic_flag_china
    } else {
        R.drawable.ic_flag_uk
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBg)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Language Selector Pill
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(PillBg)
                .border(1.dp, PillBorder, CircleShape)
                .clickable(onClick = onLanguageClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color(0x33FFFFFF), CircleShape)
            ) {
                Image(
                    painter = painterResource(id = languageFlag),
                    contentDescription = stringResource(R.string.language_flag),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
            Text(
                text = languageName,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextLightZinc
            )
        }

        // Upgrade VIP Pill
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF291745))
                .border(1.dp, Color(0x4D8B5CF6), CircleShape)
                .clickable(onClick = onUpgradeClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_sparkle_star),
                contentDescription = stringResource(R.string.upgrade),
                tint = Color(0xFFD8B4FE),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isVip) stringResource(R.string.vip_active) else stringResource(R.string.upgrade),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFE9D5FF)
            )
        }

        // Streak Counter Pill
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(PillBg)
                .border(1.dp, PillBorder, CircleShape)
                .clickable(onClick = onStreakClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_fire_streak),
                contentDescription = stringResource(R.string.streak),
                tint = SubtitleText,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "$streakCount",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFD4D4D8)
            )
        }
    }
}

@Composable
private fun UnitHeaderCard(
    unitLevel: String,
    unitTopic: String,
    unitTitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$unitLevel · $unitTopic",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = SubtitleText
            )
            Text(
                text = unitTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = stringResource(R.string.unit_details),
            tint = SubtitleText,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CenterUnitIndicator(
    unitTopic: String,
    unitTitle: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = unitTopic,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextLightZinc,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF1F2026))
                .border(1.dp, Color(0x10FFFFFF), CircleShape)
                .padding(horizontal = 14.dp, vertical = 5.dp)
        ) {
            Text(
                text = unitTitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = SubtitleText
            )
        }
    }
}

@Composable
private fun LearningPathTree(
    nodes: List<LessonNodeItem>,
    selectedNodeId: String,
    onNodeClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        nodes.forEachIndexed { index, node ->
            node.sectionTitle?.takeIf { index > 0 }?.let { title ->
                Text(
                    text = title,
                    color = Color(0xFF8F8F93),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF181818))
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                PraktikaLessonNode(
                    node = node,
                    selected = selectedNodeId == node.id,
                    modifier = Modifier.offset(x = node.horizontalOffsetDp.dp),
                    onClick = { onNodeClick(node.id) }
                )
            }
        }
    }
}

@Composable
private fun PraktikaLessonNode(
    node: LessonNodeItem,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isActive = node.status == LessonStatus.IN_PROGRESS
    val isPreview = LocalInspectionMode.current
    val pulse = if (isActive && !isPreview) {
        val transition = rememberInfiniteTransition(label = "activeLessonPulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(
                animation = tween(950, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "activeLessonScale"
        )
        value
    } else 1f

    val icon = when (node.type) {
        LessonNodeType.VOCABULARY -> R.drawable.ic_node_vocabulary
        LessonNodeType.GRAMMAR -> R.drawable.ic_node_grammar
        LessonNodeType.READING, LessonNodeType.CLOSED_BOOK -> R.drawable.ic_node_reading
        LessonNodeType.PRESENTATION -> R.drawable.ic_node_speaking
        LessonNodeType.TARGET, LessonNodeType.TROPHY -> R.drawable.ic_node_communication
    }

    Box(
        modifier = modifier
            .size(94.dp)
            .scale(pulse)
            .shadow(
                elevation = if (isActive) 14.dp else 0.dp,
                shape = CircleShape,
                ambientColor = PurpleGlow,
                spotColor = PurpleGlow
            )
            .clip(CircleShape)
            .background(
                if (isActive) {
                    Brush.linearGradient(listOf(Color(0xFF9B68FF), ActivePurple))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF181818), Color(0xFF181818)))
                }
            )
            .border(
                width = if (isActive || selected) 2.dp else 1.dp,
                color = if (isActive || selected) Color(0xFFB99AFF) else Color(0xFF303033),
                shape = CircleShape
            )
            .clickable(
                enabled = node.status != LessonStatus.LOCKED,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = node.title,
            tint = if (isActive) Color.White else Color(0xFF707072),
            modifier = Modifier.size(34.dp)
        )

    }
}
