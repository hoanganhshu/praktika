package com.nanova.language.meliya.presentation.screens.practice

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.R
import com.nanova.language.meliya.domain.model.PracticeModality
import com.nanova.language.meliya.domain.model.PracticeScenario
import com.nanova.language.meliya.domain.model.PracticeSessionConfig
import com.nanova.language.meliya.domain.model.TopicCard
import com.nanova.language.meliya.domain.model.PracticeCampaign
import com.nanova.language.meliya.domain.model.PracticeCategory
import com.nanova.language.meliya.domain.model.PracticeCollection
import com.nanova.language.meliya.domain.model.CustomPracticeActivity

private val BgScreen = Color(0xFF0A0B0E)
private val CardBg = Color(0xFF16181F)
private val ChipBg = Color(0xFF1C1E26)
private val ChipBorder = Color(0xFF282B36)
private val PurpleCta = Color(0xFF7047EB)
private val PurpleGlow = Color(0x737047EB)
private val TextWhite = Color(0xFFFFFFFF)
private val TextLight = Color(0xFFF4F4F5)
private val TextMuted = Color(0xFF8E929E)

@Composable
fun PracticeScreen(
    viewModel: PracticeViewModel,
    onStartConversation: (PracticeSessionConfig) -> Unit,
    onNavigateCollections: () -> Unit = {},
    onNavigateCollection: (String) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    PracticeScreenContent(
        state = state,
        onStartConversation = onStartConversation,
        onTopicClick = { topic ->
            onStartConversation(PracticeSessionConfig(modeId = "topic", topicId = topic.id))
        },
        onNavigateCollections = onNavigateCollections,
        onNavigateCollection = onNavigateCollection
    )
}

@androidx.compose.ui.tooling.preview.Preview(name = "Practice", widthDp = 393, heightDp = 852)
@Composable
private fun PracticeScreenPreview() =
    com.nanova.language.meliya.presentation.preview.PracticePreviewContent()

@Composable
fun PracticeScreenContent(
    state: PracticeUiState,
    onStartConversation: (PracticeSessionConfig) -> Unit,
    onTopicClick: (TopicCard) -> Unit,
    onNavigateCollections: () -> Unit = {},
    onNavigateCollection: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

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
            // Scrollable Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(bottom = 90.dp)
                ) {
                    // Header Section: Title & Streak Badge
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Practice",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWhite,
                            letterSpacing = (-0.5).sp
                        )

                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF21113F))
                                .padding(horizontal = 17.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(painterResource(R.drawable.ic_sparkle_star), null, tint = Color(0xFFB47BFF), modifier = Modifier.size(18.dp))
                            Text("Upgrade", color = Color(0xFFB47BFF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF1F2129))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(painterResource(R.drawable.ic_fire_streak), null, tint = Color(0xFF8A8A8D), modifier = Modifier.size(16.dp))
                            Text(
                                text = "${state.streakCount}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE4E4E7)
                            )
                        }
                    }

                    CoreModalitiesGrid(
                        modalities = state.modalities,
                        onModalityClick = { modality ->
                            onStartConversation(PracticeSessionConfig(modeId = modality.id))
                        }
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    QuickScenariosSection(
                        scenarios = state.scenarios,
                        onScenarioClick = { scenario ->
                            onStartConversation(
                                PracticeSessionConfig(
                                    modeId = "scenario",
                                    scenarioId = scenario.id
                                )
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    CreateCustomActivitiesSection(
                        onFreeTalk = { onStartConversation(PracticeSessionConfig(modeId = "free_talk")) },
                        onCustomTopic = { onStartConversation(PracticeSessionConfig(modeId = "free_zone_custom")) }
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    PracticeCollectionsSection(
                        categories = state.categories,
                        onViewAll = onNavigateCollections,
                        onCollectionClick = { collection -> onNavigateCollection(collection.id) }
                    )

                    if (state.customActivities.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(26.dp))
                        MyCustomActivitiesSection(state.customActivities) { activity ->
                            onStartConversation(PracticeSessionConfig(modeId = activity.activityType.lowercase(), topicId = activity.id))
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Floating Action Button: "Bắt đầu trò chuyện tự do"
                FloatingFreeConversationButton(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                    onClick = {
                        onStartConversation(PracticeSessionConfig(modeId = "free_conversation"))
                    }
                )
            }
        }
    }
}

@Composable
private fun PracticeCampaignBanner(campaign: PracticeCampaign, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF4F46E5))))
            .clickable(onClick = onClick)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(campaign.title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text(campaign.subtitle, color = Color.White.copy(.78f), fontSize = 12.sp, lineHeight = 17.sp)
            Spacer(Modifier.height(5.dp))
            Text(
                campaign.ctaTitle,
                color = Color(0xFF4F2A8C),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(CircleShape).background(Color.White).padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
        Text("✨", fontSize = 52.sp)
    }
}

@Composable
private fun PracticeCollectionsSection(
    categories: List<PracticeCategory>,
    onViewAll: () -> Unit,
    onCollectionClick: (PracticeCollection) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        categories.forEach { category ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (category.id) {
                            "daily_life" -> "Lifestyle"
                            "travel" -> "Travel"
                            "career" -> "Career"
                            else -> category.title
                        },
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(
                        modifier = Modifier.clickable(onClick = onViewAll),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("All", color = TextMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(18.dp))
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    category.collections.forEach { collection ->
                        CollectionCard(collection, onCollectionClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionCard(collection: PracticeCollection, onClick: (PracticeCollection) -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .width(332.dp)
            .height(190.dp)
            .clip(shape)
            .background(Color(0xFF1A1A1D))
            .border(1.dp, Color.White.copy(.08f), shape)
            .clickable { onClick(collection) }
    ) {
        val localImage = practiceImageResource(collection.imageKey)
        if (localImage != null) {
            coil.compose.AsyncImage(
                model = collection.cdnImage.takeIf(String::isNotBlank),
                placeholder = painterResource(localImage),
                error = painterResource(localImage),
                fallback = painterResource(localImage),
                contentDescription = collection.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.linearGradient(listOf(Color(0xFF49336D), Color(0xFF17213A)))
                ),
                contentAlignment = Alignment.Center
            ) {
                Text(collection.activities.firstOrNull()?.iconEmoji ?: "💬", fontSize = 56.sp)
            }
        }

        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    .5f to Color.Black.copy(alpha = .10f),
                    1f to Color.Black.copy(alpha = .82f)
                )
            )
        )

        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text("${collection.activityCount} activities", color = Color.White.copy(.75f), fontSize = 12.sp)
            Text(
                text = when (collection.id) {
                    "restaurant" -> "Restaurant"
                    "shopping" -> "Shopping"
                    "airport" -> "Airport"
                    "job_interview_collection" -> "Job interview"
                    else -> collection.title
                },
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun CreateCustomActivitiesSection(onFreeTalk: () -> Unit, onCustomTopic: () -> Unit) {
    Column(Modifier.padding(horizontal = 20.dp)) {
        Text("Create your own activity", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(5.dp))
        Text("Choose a topic, role, and practice style that suits you.", color = TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CustomActionCard("🎙️", "Free conversation", "Start now", Modifier.weight(1f), onFreeTalk)
            CustomActionCard("✨", "Custom topic", "Create a scenario", Modifier.weight(1f), onCustomTopic)
        }
    }
}

@Composable
private fun CustomActionCard(icon: String, title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(CardBg).clickable(onClick = onClick).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(icon, fontSize = 26.sp)
        Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = TextMuted, fontSize = 10.sp)
    }
}

@Composable
private fun MyCustomActivitiesSection(
    activities: List<CustomPracticeActivity>,
    onClick: (CustomPracticeActivity) -> Unit
) {
    Column {
        Text("My activities", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            activities.forEach { activity ->
                Row(
                    Modifier.width(210.dp).clip(RoundedCornerShape(17.dp)).background(CardBg)
                        .clickable { onClick(activity) }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(activity.iconEmoji, fontSize = 27.sp)
                    Column(Modifier.padding(start = 11.dp)) {
                        Text(activity.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(activity.topic, color = TextMuted, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun CoreModalitiesGrid(
    modalities: List<PracticeModality>,
    onModalityClick: (PracticeModality) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Modality 1: Thảo luận
        val mod1 = modalities.getOrNull(0) ?: PracticeModality("discussion", "Discussion", "", "💬")
        ModalityItem(
            title = "Discussion",
            bgColor = Color(0xFF2E2045),
            borderColor = Color(0x33A855F7),
            onClick = { onModalityClick(mod1) }
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_chat_bubble),
                contentDescription = "Discussion",
                tint = Color(0xFFA855F7),
                modifier = Modifier.size(28.dp)
            )
        }

        // Modality 2: Nhập vai
        val mod2 = modalities.getOrNull(1) ?: PracticeModality("roleplay", "Role-play", "", "🎭")
        ModalityItem(
            title = "Role-play",
            bgColor = Color(0xFF3D2813),
            borderColor = Color(0x33F59E0B),
            onClick = { onModalityClick(mod2) }
        ) {
            Text(text = "🎭", fontSize = 26.sp)
        }

        // Modality 3: Tranh luận
        val mod3 = modalities.getOrNull(2) ?: PracticeModality("debate", "Debate", "", "⚖️")
        ModalityItem(
            title = "Debate",
            bgColor = Color(0xFF3B191E),
            borderColor = Color(0x33EF4444),
            onClick = { onModalityClick(mod3) }
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_gavel_debate),
                contentDescription = "Debate",
                tint = Color(0xFFF87171),
                modifier = Modifier
                    .size(26.dp)
                    .rotate(-12f)
            )
        }

        // Modality 4: Phỏng vấn
        val mod4 = modalities.getOrNull(3) ?: PracticeModality("interview", "Interview", "", "🪪")
        ModalityItem(
            title = "Interview",
            bgColor = Color(0xFF143247),
            borderColor = Color(0x330EA5E9),
            onClick = { onModalityClick(mod4) }
        ) {
            Box(
                modifier = Modifier
                    .size(width = 24.dp, height = 28.dp)
                    .rotate(6f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF38BDF8))
                    .shadow(2.dp, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "?",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF082F49)
                )
            }
        }
    }
}

@Composable
private fun ModalityItem(
    title: String,
    bgColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(bgColor)
                .border(1.dp, borderColor, RoundedCornerShape(22.dp))
                .shadow(4.dp, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFE4E4E7),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun QuickScenariosSection(
    scenarios: List<PracticeScenario>,
    onScenarioClick: (PracticeScenario) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Quick scenarios",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextWhite,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Row 1: Visa Application Questions + Document
        val row1Scroll = rememberScrollState()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(row1Scroll)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val scenario1 = scenarios.firstOrNull { it.id == "visa" }
                ?: PracticeScenario("visa", "Visa Application Questions", "", "", "🛂")
            ScenarioChip(
                title = "Visa Application Questions",
                iconContent = {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF2563EB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🛂", fontSize = 13.sp)
                    }
                },
                onClick = { onScenarioClick(scenario1) }
            )

            val scenario2 = scenarios.firstOrNull { it.id == "document" }
                ?: PracticeScenario("document", "Document", "", "", "📄")
            ScenarioChip(
                title = "Document",
                iconContent = {
                    Text(text = "📄", fontSize = 16.sp)
                },
                onClick = { onScenarioClick(scenario2) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Row 2: Booking a Language Test + Job Interview
        val row2Scroll = rememberScrollState()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(row2Scroll)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val scenario3 = scenarios.firstOrNull { it.id == "booking_test" }
                ?: PracticeScenario("booking_test", "Booking a Language Test", "", "", "📋")
            ScenarioChip(
                title = "Booking a Language Test",
                iconContent = {
                    Text(text = "📋", fontSize = 16.sp)
                },
                onClick = { onScenarioClick(scenario3) }
            )

            val scenario4 = scenarios.firstOrNull { it.id == "job_interview" }
                ?: PracticeScenario("job_interview", "Job Interview", "", "", "💼")
            ScenarioChip(
                title = "Job Interview",
                iconContent = {
                    Text(text = "💼", fontSize = 16.sp)
                },
                onClick = { onScenarioClick(scenario4) }
            )
        }
    }
}

@Composable
private fun ScenarioChip(
    title: String,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(ChipBg)
            .border(1.dp, ChipBorder, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        iconContent()
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextLight
        )
    }
}

@Composable
private fun LifestyleTopicSection(
    topic: TopicCard,
    onClick: (TopicCard) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Lifestyle",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.clickable { onClick(topic) }
            ) {
                Text(
                    text = "See all",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextMuted
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "See all Lifestyle topics",
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Hero Card: Restaurant
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(224.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Color(0xFF272A36), RoundedCornerShape(24.dp))
                .clickable { onClick(topic) }
        ) {
            // Background Image
            Image(
                painter = painterResource(id = practiceImageResource(topic.tutorAvatarUrl.substringAfter("drawable:")) ?: R.drawable.practice_restaurant),
                contentDescription = "Restaurant interior",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Dark Gradient Overlay (from transparent top to deep dark bottom)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0x33000000),
                                Color(0xE60A0B0E),
                                Color(0xFF0A0B0E)
                            )
                        )
                    )
            )

            // Content at Bottom
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text(
                    text = "${topic.lessonCount} activities",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFD4D4D8)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Restaurant",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = TextWhite,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

internal fun practiceImageResource(key: String): Int? = when (key) {
    "practice_restaurant", "restaurant_lifestyle", "restaurant_order" -> R.drawable.practice_restaurant
    "restaurant_request" -> R.drawable.practice_restaurant_request
    "restaurant_payment" -> R.drawable.practice_restaurant_payment
    "shopping_find" -> R.drawable.practice_shopping_find
    "shopping_compare" -> R.drawable.practice_shopping_compare
    "shopping_return" -> R.drawable.practice_shopping_return
    "practice_beach", "beach_plan" -> R.drawable.practice_beach
    "beach_service" -> R.drawable.practice_beach_service
    "beach_story" -> R.drawable.practice_beach_story
    "commute_route" -> R.drawable.practice_commute_route
    "commute_ticket" -> R.drawable.practice_commute_ticket
    "commute_lost" -> R.drawable.practice_commute_lost
    "practice_study", "study_explain" -> R.drawable.practice_study
    "study_group" -> R.drawable.practice_study_group
    "study_exam" -> R.drawable.practice_study_exam
    "campus_class" -> R.drawable.practice_campus_class
    "campus_teacher" -> R.drawable.practice_campus_teacher
    "campus_group" -> R.drawable.practice_campus_group
    "history_museum" -> R.drawable.practice_history_museum
    "history_figure" -> R.drawable.practice_history_figure
    "history_compare" -> R.drawable.practice_history_compare
    else -> null
}

@Composable
private fun ArtTopicTeaserSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Art",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "See all",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextMuted
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "See all Art topics",
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Teaser Preview Card (Gradient pill/card)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Color(0x333F3D56), RoundedCornerShape(24.dp))
                .background(CardBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0x664C1D95),
                                Color(0x66312E81)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun FloatingFreeConversationButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
    val micScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micScale"
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = CircleShape,
                ambientColor = PurpleGlow,
                spotColor = PurpleGlow
            )
            .clip(CircleShape)
            .background(PurpleCta)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Mic",
                tint = Color.White,
                modifier = Modifier
                    .size(20.dp)
                    .scale(micScale)
            )
            Text(
                text = "Start a conversation",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                letterSpacing = 0.2.sp
            )
        }
    }
}
