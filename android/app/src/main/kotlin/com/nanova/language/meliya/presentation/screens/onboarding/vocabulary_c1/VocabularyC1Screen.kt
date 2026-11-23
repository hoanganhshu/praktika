package com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_c1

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
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingViolet
import com.nanova.language.meliya.presentation.screens.onboarding.common.QuestionHeading

val defaultVocabC1Words = listOf(
    "沟" to "Gōu", "拔" to "Bá", "和睦" to "Hémù", "徘徊" to "Páihuái", "裁员" to "Cáiyuán",
    "嘲笑" to "Cháoxiào", "慌张" to "Huāngzhāng", "狼狈" to "Lángbèi", "偷懒" to "Tōulǎn", "深切" to "Shēnqiè",
    "露骨" to "Lùgǔ", "贯彻" to "Guànchè", "一味" to "Yīwèi", "果断" to "Guǒduàn", "匮乏" to "Kuìfá",
    "成立" to "Chénglì", "清爽" to "Qīngshuǎng", "人质" to "Rénzhì", "斡旋" to "Wòxuán", "衰退" to "Shuāituì",
    "滴落" to "Dīluò", "余地" to "Yúdì", "疲惫" to "Píbèi", "油腻" to "Yóunì", "蓄意" to "Xùyì",
    "朴素" to "Pǔsù", "着手" to "Zhuóshǒu", "特有" to "Tèyǒu", "体贴" to "Tǐtiē"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VocabularyC1Screen(
    state: OnboardingStepState,
    words: List<Pair<String, String>> = defaultVocabC1Words,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "Select every word you know:",
            subtitle = "Advanced level C1–C2"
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
                        .background(if (isSelected) OnboardingViolet else OnboardingPanel2)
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

@Preview(name = "Vocabulary C1", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun VocabularyC1Preview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        VocabularyC1Screen(
            state = OnboardingStepState(
                selected = setOf("清爽", "和睦", "果断")
            )
        )
    }
}
