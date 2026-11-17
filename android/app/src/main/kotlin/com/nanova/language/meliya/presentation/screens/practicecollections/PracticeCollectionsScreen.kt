package com.nanova.language.meliya.presentation.screens.practicecollections

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.domain.model.PracticeSessionConfig
import com.nanova.language.meliya.presentation.screens.practice.PracticeViewModel
import com.nanova.language.meliya.presentation.screens.practice.practiceImageResource
import com.nanova.language.meliya.R
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage

@Composable
fun PracticeCollectionsScreen(
    onBack: () -> Unit,
    onOpenCollection: (String) -> Unit,
    viewModel: PracticeViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val collections = state.categories.flatMap { category ->
        category.collections.map { category.title to it }
    }
    Column(Modifier.fillMaxSize().background(Color(0xFF0A0B0E))) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
            Text("Practice collections", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(collections, key = { it.second.id }) { (categoryTitle, collection) ->
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF24202F), Color(0xFF171820))))
                        .clickable { onOpenCollection(collection.id) }
                ) {
                    val fallback = practiceImageResource(collection.imageKey) ?: R.drawable.practice_restaurant
                    AsyncImage(
                        model = collection.cdnImage.takeIf(String::isNotBlank),
                        placeholder = painterResource(fallback),
                        error = painterResource(fallback),
                        fallback = painterResource(fallback),
                        contentDescription = collection.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Black.copy(.12f), Color.Black.copy(.88f)))))
                    Column(Modifier.padding(18.dp)) {
                        Text(categoryTitle, color = Color(0xFFD8BDFF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(collection.title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${collection.activityCount} activities · ${collection.subtitle}", color = Color.White.copy(.76f), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PracticeCollectionDetailsScreen(
    collectionId: String,
    onBack: () -> Unit,
    onStartConversation: (PracticeSessionConfig) -> Unit,
    viewModel: PracticeViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val collection = state.categories.flatMap { it.collections }.firstOrNull { it.id == collectionId }
    Column(Modifier.fillMaxSize().background(Color(0xFF0A0B0E))) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
            Text(collection?.title ?: "Collection details", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(collection?.subtitle.orEmpty(), color = Color(0xFFB88AFF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Choose how you want to practice this topic.", color = Color(0xFF9999A4), fontSize = 14.sp)
        }
        LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(collection?.activities.orEmpty(), key = { it.id }) { activity ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF191A20))
                        .clickable { onStartConversation(PracticeSessionConfig(activity.activityType.lowercase(), topicId = activity.id)) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val fallback = practiceImageResource(activity.localImageKey) ?: R.drawable.practice_restaurant
                    AsyncImage(
                        model = activity.cdnImage.takeIf(String::isNotBlank),
                        placeholder = painterResource(fallback),
                        error = painterResource(fallback),
                        fallback = painterResource(fallback),
                        contentDescription = activity.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(14.dp))
                    )
                    Column(Modifier.padding(start = 14.dp)) {
                        Text(activity.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("${activity.subtitle} · ${activity.durationMinutes} min · ${activity.level}", color = Color(0xFF9999A4), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
