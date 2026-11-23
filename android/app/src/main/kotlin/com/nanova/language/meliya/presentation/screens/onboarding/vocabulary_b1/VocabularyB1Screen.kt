package com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_b1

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

val defaultVocabB1Words = listOf(
    "同事" to "Tóngshì", "未来" to "Wèilái", "饿" to "È", "酸" to "Suān", "煮" to "Zhǔ",
    "换衣服" to "Huàn yīfu", "速度" to "Sùdù", "热闹" to "Rènao", "平均" to "Píngjūn", "就业" to "Jiùyè",
    "管理" to "Guǎnlǐ", "营养" to "Yíngyǎng", "孝顺" to "Xiàoshùn", "积极" to "Jījí", "解决" to "Jiějué",
    "炫耀" to "Xuànyào", "变质" to "Biànzhì", "抚摸" to "Fǔmō", "睡眠不足" to "Shuìmián bùzú", "确认" to "Quèrèn",
    "传染" to "Chuánrǎn", "有效" to "Yǒuxiào", "忽视" to "Hūshì", "雇用" to "Gùyòng", "赤字" to "Chìzì",
    "发电站" to "Fādiànzhàn", "仅仅" to "Jǐnjǐn", "大幅" to "Dàfú"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VocabularyB1Screen(
    state: OnboardingStepState,
    words: List<Pair<String, String>> = defaultVocabB1Words,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QuestionHeading(
            title = "Select every word you know:",
            subtitle = "Intermediate level B1–B2"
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

@Preview(name = "Vocabulary B1", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun VocabularyB1Preview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingInk)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        VocabularyB1Screen(
            state = OnboardingStepState(
                selected = setOf("未来", "同事", "管理")
            )
        )
    }
}
