package com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_a1

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingInk
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingPanel2
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState
import com.nanova.language.meliya.presentation.screens.onboarding.common.QuestionHeading

val defaultVocabA1Words = listOf(
    "水" to "Shuǐ", "朋友" to "Péngyou", "年" to "Nián", "吃" to "Chī", "便宜" to "Piányi",
    "白色" to "Báisè", "路" to "Lù", "车" to "Chē", "喝" to "Hē", "早上" to "Zǎoshang",
    "医生" to "Yīshēng", "睡觉" to "Shuìjiào", "大" to "Dà", "家人" to "Jiārén", "猫" to "Māo",
    "孩子" to "Háizi", "晚上" to "Wǎnshang", "快" to "Kuài", "雨" to "Yǔ", "工作" to "Gōngzuò",
    "红色" to "Hóngsè", "小" to "Xiǎo", "去" to "Qù", "书" to "Shū", "手" to "Shǒu",
    "妈妈" to "Māma", "电视" to "Diànshì", "每天" to "Měitiān", "漂亮" to "Piàoliang", "穿" to "Chuān"
)

private val SelectedGreen = Color(0xFF17BF72)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VocabularyA1Screen(
    state: OnboardingStepState,
    words: List<Pair<String, String>> = defaultVocabA1Words,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "Select every word you know:",
            subtitle = "Beginner level A1–A2"
        )
        Spacer(Modifier.height(18.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 4
        ) {
            words.forEach { (hanzi, pinyin) ->
                val isSelected = hanzi in state.selected
                Row(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) SelectedGreen else OnboardingPanel2)
                        .clickable { state.onToggle(hanzi) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = hanzi,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "($pinyin)",
                        color = if (isSelected) Color.White else Color(0xFFC6C5CC),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Preview(name = "Vocabulary A1", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun VocabularyA1Preview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        VocabularyA1Screen(
            state = OnboardingStepState(
                selected = setOf("水", "朋友", "吃", "猫")
            )
        )
    }
}
