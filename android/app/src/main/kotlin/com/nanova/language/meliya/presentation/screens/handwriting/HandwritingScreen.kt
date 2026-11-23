package com.nanova.language.meliya.presentation.screens.handwriting

import android.graphics.Paint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.tooling.preview.Preview
import com.nanova.language.meliya.core.theme.PraktikaTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.R

// Design tokens matching Stitch node 728f725f13cc4dd39521be2ea013a626
private val AppDark = Color(0xFF111113)
private val CanvasDark = Color(0xFF1C1C20)
private val CellDark = Color(0xFF202024)
private val ButtonDark = Color(0xFF242429)
private val SearchInputBg = Color(0xFF1E1E22)
private val AccentPurple = Color(0xFF6C5CE7)
private val GridLineColor = Color(0xFF333338)
private val TextMuted = Color(0xFF9CA3AF)
private val TextLight = Color(0xFFD1D5DB)

@Composable
fun HandwritingRoute(
    onBack: () -> Unit = {},
    viewModel: HandwritingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    HandwritingScreen(
        uiState = uiState,
        onBack = onBack,
        onSelectChar = viewModel::selectCharacter,
        onToggleFreeWrite = viewModel::toggleFreeWrite,
        onToggleStrokeGuide = viewModel::toggleStrokeGuide,
        onToggleStrokeOrder = viewModel::toggleStrokeOrder,
        onPlayAudio = viewModel::playAudio,
        onAddStroke = viewModel::submitStroke,
        onClearCanvas = viewModel::clearCanvas,
        onSearchQueryChange = viewModel::updateSearchQuery
    )
}

@Composable
fun HandwritingScreen(
    uiState: HandwritingUiState,
    onBack: () -> Unit = {},
    onSelectChar: (String) -> Unit = {},
    onToggleFreeWrite: () -> Unit = {},
    onToggleStrokeGuide: () -> Unit = {},
    onToggleStrokeOrder: () -> Unit = {},
    onPlayAudio: () -> Unit = {},
    onAddStroke: (List<Offset>, Float, Float) -> Unit = { _, _, _ -> },
    onClearCanvas: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppDark)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Navigation Bar
        HandwritingTopBar(onBack = onBack)

        // Content Controls (Word, Pinyin, Audio, Free Write Switch)
        HandwritingControlHeader(
            selectedChar = uiState.selectedChar,
            isFreeWriteEnabled = uiState.isFreeWriteEnabled,
            isPlayingAudio = uiState.isPlayingAudio,
            onPlayAudio = onPlayAudio,
            onToggleFreeWrite = onToggleFreeWrite
        )

        // Practice Canvas Area (Rice Grid 米字格 & Action Buttons)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 米字格 Canvas
                MiZiGePracticeCanvas(
                    character = uiState.selectedChar.char,
                    showGuide = uiState.showStrokeGuide,
                    showOrder = uiState.showStrokeOrder,
                    drawnStrokes = uiState.drawnStrokes,
                    expectedStroke = uiState.expectedStroke,
                    strokeFeedback = uiState.strokeFeedback,
                    onStrokeFinished = onAddStroke
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Canvas Action Buttons (Stroke Order, Eraser, Guide Toggle)
                HandwritingActionButtons(
                    showStrokeOrder = uiState.showStrokeOrder,
                    showStrokeGuide = uiState.showStrokeGuide,
                    onToggleStrokeOrder = onToggleStrokeOrder,
                    onClearCanvas = onClearCanvas,
                    onToggleStrokeGuide = onToggleStrokeGuide
                )
            }
        }

        // Bottom Character Selector Strip & Search Bar
        HandwritingBottomSection(
            characters = uiState.filteredCharacters,
            selectedChar = uiState.selectedChar.char,
            searchQuery = uiState.searchQuery,
            onSelectChar = onSelectChar,
            onSearchQueryChange = onSearchQueryChange
        )

        // Bottom Home Indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(134.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            )
        }
    }
}

@Composable
private fun HandwritingTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(id = R.drawable.ic_back_chevron),
                contentDescription = "Quay lại",
                tint = Color(0xFFD1D5DB),
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = "Tập viết",
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFF3F4F6),
            letterSpacing = 0.3.sp
        )

        IconButton(onClick = { /* Settings / adjust */ }) {
            Icon(
                painter = painterResource(id = R.drawable.ic_sliders_adjust),
                contentDescription = "Cài đặt nét viết",
                tint = Color(0xFFD1D5DB),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HandwritingControlHeader(
    selectedChar: HanziCharacter,
    isFreeWriteEnabled: Boolean,
    isPlayingAudio: Boolean,
    onPlayAudio: () -> Unit,
    onToggleFreeWrite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Character + Pinyin + Audio Speaker
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = selectedChar.char,
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White
            )

            Text(
                text = "[${selectedChar.pinyin}]",
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = TextMuted
            )

            IconButton(
                onClick = onPlayAudio,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_volume_up),
                    contentDescription = "Phát âm",
                    tint = if (isPlayingAudio) AccentPurple else Color(0xFFD1D5DB),
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // Free Write Toggle Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Viết tự do",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = TextLight
            )

            val trackColor by animateColorAsState(
                targetValue = if (isFreeWriteEnabled) AccentPurple else Color(0xFF374151),
                animationSpec = tween(200),
                label = "trackColor"
            )
            val thumbOffset by animateDpAsState(
                targetValue = if (isFreeWriteEnabled) 20.dp else 0.dp,
                animationSpec = tween(200),
                label = "thumbOffset"
            )

            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(24.dp)
                    .clip(CircleShape)
                    .background(trackColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggleFreeWrite
                    )
                    .padding(2.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = thumbOffset)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .shadow(2.dp, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun MiZiGePracticeCanvas(
    character: String,
    showGuide: Boolean,
    showOrder: Boolean,
    drawnStrokes: List<StrokePath>,
    expectedStroke: List<Offset>,
    strokeFeedback: String?,
    onStrokeFinished: (List<Offset>, Float, Float) -> Unit
) {
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(20.dp))
            .background(CanvasDark)
            .pointerInput(character) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPoints = listOf(offset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        currentPoints = currentPoints + change.position
                    },
                    onDragEnd = {
                        if (currentPoints.isNotEmpty()) {
                            onStrokeFinished(currentPoints, size.width.toFloat(), size.height.toFloat())
                            currentPoints = emptyList()
                        }
                    },
                    onDragCancel = {
                        currentPoints = emptyList()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // 1. Grid Lines (米字格 Rice Grid)
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

            // Diagonal lines (dashed)
            drawLine(
                color = GridLineColor,
                start = Offset(0f, 0f),
                end = Offset(width, height),
                strokeWidth = 1.5f,
                pathEffect = dashEffect
            )
            drawLine(
                color = GridLineColor,
                start = Offset(width, 0f),
                end = Offset(0f, height),
                strokeWidth = 1.5f,
                pathEffect = dashEffect
            )

            // Center Horizontal and Vertical lines (solid)
            drawLine(
                color = GridLineColor,
                start = Offset(0f, height / 2f),
                end = Offset(width, height / 2f),
                strokeWidth = 1.5f
            )
            drawLine(
                color = GridLineColor,
                start = Offset(width / 2f, 0f),
                end = Offset(width / 2f, height),
                strokeWidth = 1.5f
            )

            // 2. Guide Calligraphy Character Watermark
            if (showGuide) {
                val textSize = width * 0.72f
                val paint = Paint().apply {
                    color = android.graphics.Color.WHITE
                    alpha = if (showOrder) 120 else 85
                    this.textSize = textSize
                    textAlign = Paint.Align.CENTER
                    typeface = android.graphics.Typeface.SERIF
                    isAntiAlias = true
                }
                val textBounds = android.graphics.Rect()
                paint.getTextBounds(character, 0, character.length, textBounds)
                val yOffset = height / 2f + (textBounds.height() / 2f) - 6f
                drawContext.canvas.nativeCanvas.drawText(
                    character,
                    width / 2f,
                    yOffset,
                    paint
                )
            }

            // 3. Committed Drawn Strokes
            drawnStrokes.forEach { stroke ->
                if (stroke.points.size > 1) {
                    val path = Path().apply {
                        moveTo(stroke.points.first().x, stroke.points.first().y)
                        for (i in 1 until stroke.points.size) {
                            lineTo(stroke.points[i].x, stroke.points[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = stroke.color,
                        style = Stroke(
                            width = stroke.strokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            // Nét kế tiếp theo dữ liệu Hanzi Writer: đúng thứ tự và đúng hướng.
            if (showOrder && expectedStroke.size > 1) {
                val expectedPath = Path().apply {
                    val first = expectedStroke.first()
                    moveTo(first.x / 1024f * width, (900f - first.y) / 900f * height)
                    expectedStroke.drop(1).forEach { point ->
                        lineTo(point.x / 1024f * width, (900f - point.y) / 900f * height)
                    }
                }
                drawPath(
                    path = expectedPath,
                    color = AccentPurple.copy(alpha = .72f),
                    style = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                val start = expectedStroke.first()
                drawCircle(
                    color = Color(0xFFFBBF24),
                    radius = 9f,
                    center = Offset(start.x / 1024f * width, (900f - start.y) / 900f * height)
                )
            }

            // 4. In-progress Stroke while dragging
            if (currentPoints.size > 1) {
                val currentPath = Path().apply {
                    moveTo(currentPoints.first().x, currentPoints.first().y)
                    for (i in 1 until currentPoints.size) {
                        lineTo(currentPoints[i].x, currentPoints[i].y)
                    }
                }
                drawPath(
                    path = currentPath,
                    color = Color.White,
                    style = Stroke(
                        width = 16f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }

    if (strokeFeedback != null) {
        Text(
            text = strokeFeedback,
            color = if (strokeFeedback.startsWith("Đúng")) Color(0xFF34D399) else Color(0xFFFCA5A5),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}


@Composable
private fun HandwritingActionButtons(
    showStrokeOrder: Boolean,
    showStrokeGuide: Boolean,
    onToggleStrokeOrder: () -> Unit,
    onClearCanvas: () -> Unit,
    onToggleStrokeGuide: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Stroke order button "人"
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(ButtonDark)
                .clickable(onClick = onToggleStrokeOrder),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "人",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (showStrokeOrder) AccentPurple else Color(0xFFE5E7EB)
            )
        }

        Spacer(modifier = Modifier.width(28.dp))

        // Center: Eraser button (prominent purple button with shadow)
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(elevation = 12.dp, shape = CircleShape, ambientColor = AccentPurple, spotColor = AccentPurple)
                .clip(CircleShape)
                .background(AccentPurple)
                .clickable(onClick = onClearCanvas),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_eraser),
                contentDescription = "Xóa và viết lại",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.width(28.dp))

        // Right: Eye button for showing/hiding stroke guide
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(ButtonDark)
                .clickable(onClick = onToggleStrokeGuide),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_eye_guide),
                contentDescription = "Ẩn hiện nét mờ",
                tint = if (showStrokeGuide) Color(0xFFD1D5DB) else Color(0xFF6B7280),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HandwritingBottomSection(
    characters: List<HanziCharacter>,
    selectedChar: String,
    searchQuery: String,
    onSelectChar: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Horizontal Character Selector Strip
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(characters, key = { it.char }) { item ->
                val isSelected = item.char == selectedChar
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) AccentPurple else CellDark)
                        .clickable { onSelectChar(item.char) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.char,
                        fontSize = 18.sp,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        color = if (isSelected) Color.White else Color(0xFFD1D5DB)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar Input
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SearchInputBg)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Tìm kiếm",
                            fontSize = 14.sp,
                            color = TextMuted
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = Color(0xFFE5E7EB),
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(AccentPurple),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Icon(
                    painter = painterResource(id = R.drawable.ic_search_lens),
                    contentDescription = "Tìm kiếm",
                    tint = TextMuted,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Preview(name = "Handwriting Screen", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun HandwritingScreenPreview() {
    PraktikaTheme(darkTheme = true) {
        HandwritingScreen(
            uiState = HandwritingUiState(),
            onBack = {},
            onSelectChar = {},
            onToggleFreeWrite = {},
            onToggleStrokeGuide = {},
            onToggleStrokeOrder = {},
            onPlayAudio = {},
            onAddStroke = { _, _, _ -> },
            onClearCanvas = {},
            onSearchQueryChange = {}
        )
    }
}
