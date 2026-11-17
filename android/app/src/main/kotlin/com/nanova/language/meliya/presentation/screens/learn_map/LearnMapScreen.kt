package com.nanova.language.meliya.presentation.screens.learn_map

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.R

private val Ink = Color(0xFF33234F)
private val BrightViolet = Color(0xFF923FFF)
private val LightViolet = Color(0xFFB178FF)
private val PaleViolet = Color(0xFFD9C1FF)

private data class MapLesson(
    val id: String,
    val title: String,
    val y: Dp,
    val xFraction: Float,
    val state: NodeState
)

private enum class NodeState { COMPLETE, CURRENT, LOCKED }

private val mapLessons = listOf(
    MapLesson("overview", "Chinese overview", 176.dp, .47f, NodeState.COMPLETE),
    MapLesson("l1-1", "Introducing yourself", 405.dp, .61f, NodeState.CURRENT),
    MapLesson("l1-2", "Asking about work", 640.dp, .38f, NodeState.LOCKED),
    MapLesson("l1-3", "Talking about nationality", 875.dp, .57f, NodeState.LOCKED),
    MapLesson("l1-4", "Family members", 1110.dp, .43f, NodeState.LOCKED),
    MapLesson("l1-5", "Language abilities", 1345.dp, .65f, NodeState.LOCKED),
    MapLesson("l1-6", "Today is the first day", 1580.dp, .37f, NodeState.LOCKED),
    MapLesson("l1-7", "Birthdays", 1815.dp, .54f, NodeState.LOCKED)
)

@Composable
fun LearnMapScreen(
    onTabSelected: (Int) -> Unit,
    onStartLesson: (String) -> Unit
) {
    var selectedLessonId by remember { mutableStateOf("l1-1") }
    val scrollState = rememberScrollState()
    val selectedLesson = mapLessons.first { it.id == selectedLessonId }

    Box(Modifier.fillMaxSize().background(Color(0xFFB8D9F6))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 250.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2110.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.bg_journey),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                mapLessons.forEachIndexed { index, lesson ->
                    val nodeSize = if (lesson.state == NodeState.CURRENT) 96.dp else 78.dp
                    val x = maxWidth * lesson.xFraction - 74.dp
                    Column(
                        modifier = Modifier
                            .offset(x = x, y = lesson.y)
                            .width(148.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LessonMapNode(
                            lesson = lesson,
                            index = index,
                            size = nodeSize,
                            selected = selectedLessonId == lesson.id,
                            onClick = {
                                if (lesson.state != NodeState.LOCKED) selectedLessonId = lesson.id
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = lesson.title,
                            color = Ink,
                            fontSize = 12.sp,
                            lineHeight = 15.sp,
                            fontWeight = if (lesson.state == NodeState.CURRENT) FontWeight.Bold else FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(5.dp, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = .48f))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        MapTopStatus(modifier = Modifier.align(Alignment.TopCenter))

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ContinueLessonCard(
                lessonTitle = selectedLesson.title,
                onClick = { onStartLesson(selectedLesson.id) }
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Journey map", widthDp = 393, heightDp = 852)
@Composable
private fun LearnMapScreenPreview() =
    com.nanova.language.meliya.presentation.preview.LearnMapPreviewContent()

@Composable
private fun LessonMapNode(
    lesson: MapLesson,
    index: Int,
    size: Dp,
    selected: Boolean,
    onClick: () -> Unit
) {
    val fill = when (lesson.state) {
        NodeState.COMPLETE -> Color(0xFF7F37EC)
        NodeState.CURRENT -> BrightViolet
        NodeState.LOCKED -> if (index % 2 == 0) LightViolet else Color(0xFF9A5CF5)
    }
    Box(
        modifier = Modifier
            .size(size)
            .shadow(if (selected) 18.dp else 10.dp, CircleShape, spotColor = BrightViolet.copy(alpha = .7f))
            .clip(CircleShape)
            .background(fill)
            .border(if (selected) 5.dp else 4.dp, Color.White.copy(alpha = .96f), CircleShape)
            .clickable(enabled = lesson.state != NodeState.LOCKED, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when (lesson.state) {
            NodeState.COMPLETE -> {
                Text("汉", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed",
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp).size(20.dp)
                )
            }
            NodeState.CURRENT -> {
                // Temporary avatar placeholder; replace with the final waving lesson character later.
                Image(
                    painter = painterResource(R.drawable.tutor_leo),
                    contentDescription = "Current lesson",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(7.dp)
                        .clip(CircleShape)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(25.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFC84A))
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👋", fontSize = 13.sp)
                }
            }
            NodeState.LOCKED -> {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Upcoming lesson",
                    tint = Color.White,
                    modifier = Modifier.size(29.dp)
                )
            }
        }
    }
}

@Composable
private fun MapTopStatus(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(52.dp)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(BrightViolet)
                .border(3.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("L1", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
        }
        Box(
            Modifier
                .size(46.dp)
                .shadow(7.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = .82f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Star, contentDescription = "Current rank", tint = BrightViolet, modifier = Modifier.size(27.dp))
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = .74f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.LocalFireDepartment, null, tint = LightViolet, modifier = Modifier.size(23.dp))
            Spacer(Modifier.width(4.dp))
            Text("0/5", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ContinueLessonCard(lessonTitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .shadow(12.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = .96f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(BrightViolet),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Timeline, null, tint = Color.White, modifier = Modifier.size(27.dp))
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(lessonTitle, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("0/15 min", color = BrightViolet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f).height(5.dp).clip(CircleShape).background(PaleViolet))
            }
        }
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF1E7FF))
                .padding(horizontal = 11.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Review", color = BrightViolet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
