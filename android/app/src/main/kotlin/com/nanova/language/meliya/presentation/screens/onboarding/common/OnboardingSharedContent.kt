package com.nanova.language.meliya.presentation.screens.onboarding.common

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.R
import kotlinx.coroutines.launch

internal val Ink = Color(0xFF0D0D12)
internal val Panel = Color(0xFF1A1A22)
internal val Panel2 = Color(0xFF22222C)
internal val Muted = Color(0xFFA6A5B0)
internal val Violet = Color(0xFF8739F5)
internal val Violet2 = Color(0xFF544DF4)
internal val Mint = Color(0xFF10D6A1)

internal data class Choice(
    val id: String,
    val label: String,
    val detail: String = "",
    val icon: String = "",
    val vectorIcon: ImageVector? = null,
    val imageRes: Int? = null
)
internal data class StepCopy(val title: String, val subtitle: String, val options: List<Choice> = emptyList(), val multi: Boolean = false, val center: Boolean = false)

internal val onboardingPages = mapOf(
    2 to StepCopy("What is your native language?", "Choose the language you are most comfortable with to personalize your experience.", listOf(Choice("vi", "Vietnamese", "Vietnamese", "🇻🇳"), Choice("en", "English", "English", "🇬🇧"), Choice("it", "Italiano", "Italian", "🇮🇹"), Choice("pt", "Português", "Brazilian Portuguese", "🇧🇷"), Choice("pt-pt", "Português", "European Portuguese", "🇵🇹"), Choice("es", "Español", "Spanish", "🇪🇸"), Choice("fr", "Français", "French", "🇫🇷"), Choice("ja", "日本語", "Japanese", "🇯🇵"))),
    3 to StepCopy("Start speaking a new language\nwith Meliya", "Get a personalized learning plan based on your language goals", listOf(Choice("6-19", "6–19 years old", imageRes = R.drawable.age_6_19), Choice("20-29", "20–29 years old", imageRes = R.drawable.age_20_29), Choice("30-44", "30–44 years old", imageRes = R.drawable.age_30_44), Choice("45+", "45+ years old", imageRes = R.drawable.age_45_plus)), center=true),
    4 to StepCopy("What is your gender?", "Our tutors want to address you correctly", listOf(Choice("male", "Male", "He / him", "👨🏻"), Choice("female", "Female", "She / her", "👩🏻"), Choice("other", "Prefer not to say", "Keep it private", "🤔")), center=true),
    5 to StepCopy("Why do you want to learn a new language?", "Choose your main goal so we can personalize your lessons", listOf(Choice("career", "Career growth", icon="💼"), Choice("travel", "Travel", icon="✈️"), Choice("study", "Study abroad", icon="🎓"), Choice("abroad", "Live abroad", icon="🌍"), Choice("self", "Personal growth", icon="💪"))),
    6 to StepCopy("What is your current\nlanguage level?", "Choose the option that best matches your current ability", listOf(Choice("beginner", "Complete beginner", imageRes = R.drawable.level_one_leaf), Choice("basic", "Beginner", imageRes = R.drawable.level_two_leaves), Choice("intermediate", "Pre-intermediate", imageRes = R.drawable.level_sprout), Choice("upper", "Intermediate", imageRes = R.drawable.level_young_tree), Choice("advanced", "Advanced", imageRes = R.drawable.level_leafy_tree), Choice("fluent", "Fluent", imageRes = R.drawable.level_mature_tree), Choice("native", "Near-native", imageRes = R.drawable.level_apple_tree)), center=true),
    7 to StepCopy("What level do you want to reach?", "Choose the proficiency goal you want to achieve", listOf(Choice("target_basic", "Basic communication", "Handle everyday situations", imageRes = R.drawable.target_message), Choice("target_work", "Confidence at work", "Meetings, presentations, and conversations with colleagues", imageRes = R.drawable.target_work), Choice("target_natural", "Natural conversation", "Speak comfortably with native speakers", imageRes = R.drawable.target_conversation), Choice("target_travel", "Independent travel", "Handle situations abroad on your own", imageRes = R.drawable.target_globe), Choice("target_study", "Study and exams", "Follow lectures and read study materials", imageRes = R.drawable.target_study), Choice("target_advanced", "Professional fluency", "Use the language flexibly in your field", imageRes = R.drawable.target_star))),
    8 to StepCopy("How was your previous\nlearning experience?", "Choose everything that applies to you", listOf(Choice("vocabulary", "It was too expensive", icon="💸"), Choice("forget", "I need more speaking practice", icon="🗣️"), Choice("motivation", "It was hard to find time and stay consistent", icon="⏰"), Choice("boring", "The course was too boring", icon="📚"), Choice("progress", "I didn't see progress", icon="📉"), Choice("schedule", "The schedule wasn't flexible", icon="🗓️")), multi=true),
    9 to StepCopy("How have you studied before?", "Choose every method you have tried", listOf(Choice("app", "Mobile apps", icon="📱"), Choice("tutor", "Online tutors", icon="🧑‍🏫"), Choice("school", "Language school", icon="🏫"), Choice("online", "Online courses", icon="💻"), Choice("youtube", "YouTube", icon="▶️"), Choice("movies", "Movies", icon="🎞️"), Choice("music", "Music", icon="🎧")), multi=true),
    10 to StepCopy("When did you last study\na new language?", "Help us design a learning path that suits you", listOf(Choice("current", "Within the last 6 months", imageRes = R.drawable.study_history_recent), Choice("year", "1–2 years ago", imageRes = R.drawable.study_history_years), Choice("long", "More than 3 years ago", imageRes = R.drawable.study_history_hourglass), Choice("never", "I have never studied before", imageRes = R.drawable.study_history_never)), center=false),
    11 to StepCopy("Where will you use\nthe new language?", "Choose the situations that matter most to you", listOf(Choice("interview", "Job interviews", icon="💼"), Choice("travel", "Work presentations", icon="🗣️"), Choice("friends", "Partner negotiations", icon="🤝"), Choice("meetings", "Work meetings", icon="📊"), Choice("conference", "Industry conferences", icon="🎤"), Choice("network", "Professional networking", icon="🌐"), Choice("daily", "Casual conversation", icon="💬")), multi=true),
    12 to StepCopy("What are your interests?", "Choose topics you would like to discuss", listOf(Choice("shopping", "Shopping", icon="🛍️"), Choice("food", "Cooking", icon="🍳"), Choice("travel", "Sports", icon="⚽"), Choice("fashion", "Fashion", icon="👗"), Choice("yoga", "Yoga", icon="🧘"), Choice("work", "Work", icon="💼"), Choice("music", "Music", icon="🎵"), Choice("history", "History", icon="🏛️"), Choice("movies", "Movies", icon="🎬"), Choice("books", "Books", icon="📚")), multi=true),
    13 to StepCopy("Is there an important upcoming event\nyou want to prepare for?", "Help us design your short-term learning plan", listOf(Choice("no", "I simply want to start learning", icon="🎯"), Choice("travel", "A trip abroad", icon="✈️"), Choice("interview", "A job interview", icon="☎️"), Choice("exam", "An upcoming exam", icon="📝"), Choice("abroad", "Studying or moving abroad", icon="🎓"), Choice("none", "No upcoming event", icon="✕"))),
    15 to StepCopy("What should your tutor call you?", ""),
    17 to StepCopy("Select every word you know:", "Beginner level A1–A2", multi=true, center=true),
    18 to StepCopy("Select every word you know:", "Intermediate level B1–B2", multi=true, center=true),
    19 to StepCopy("Select every word you know:", "Advanced level C1–C2", multi=true, center=true),
    20 to StepCopy("Ready to see your\nvocabulary results?", "Enter your email to receive detailed results"),
    22 to StepCopy("Your personalized plan is ready!", "We've built a learning path based on your goals.", center=true),
    23 to StepCopy("Meliya delivers a superior learning experience", "It feels like learning with a real tutor, but is more affordable, flexible, and effective.", center=true)
)

private val vocabA1 = listOf("水" to "Shuǐ", "朋友" to "Péngyou", "年" to "Nián", "吃" to "Chī", "便宜" to "Piányi", "白色" to "Báisè", "路" to "Lù", "车" to "Chē", "喝" to "Hē", "早上" to "Zǎoshang", "医生" to "Yīshēng", "睡觉" to "Shuìjiào", "大" to "Dà", "家人" to "Jiārén", "猫" to "Māo", "孩子" to "Háizi", "晚上" to "Wǎnshang", "快" to "Kuài", "雨" to "Yǔ", "工作" to "Gōngzuò", "红色" to "Hóngsè", "小" to "Xiǎo", "去" to "Qù", "书" to "Shū", "手" to "Shǒu", "妈妈" to "Māma", "电视" to "Diànshì", "每天" to "Měitiān", "漂亮" to "Piàoliang", "穿" to "Chuān")
private val vocabB1 = listOf("同事" to "Tóngshì", "未来" to "Wèilái", "饿" to "È", "酸" to "Suān", "煮" to "Zhǔ", "换衣服" to "Huàn yīfu", "速度" to "Sùdù", "热闹" to "Rènao", "平均" to "Píngjūn", "就业" to "Jiùyè", "管理" to "Guǎnlǐ", "营养" to "Yíngyǎng", "孝顺" to "Xiàoshùn", "积极" to "Jījí", "解决" to "Jiějué", "炫耀" to "Xuànyào", "变质" to "Biànzhì", "抚摸" to "Fǔmō", "睡眠不足" to "Shuìmián bùzú", "确认" to "Quèrèn", "传染" to "Chuánrǎn", "有效" to "Yǒuxiào", "忽视" to "Hūshì", "雇用" to "Gùyòng", "赤字" to "Chìzì", "发电站" to "Fādiànzhàn", "仅仅" to "Jǐnjǐn", "大幅" to "Dàfú")
private val vocabC1 = listOf("沟" to "Gōu", "拔" to "Bá", "和睦" to "Hémù", "徘徊" to "Páihuái", "裁员" to "Cáiyuán", "嘲笑" to "Cháoxiào", "慌张" to "Huāngzhāng", "狼狈" to "Lángbèi", "偷懒" to "Tōulǎn", "深切" to "Shēnqiè", "露骨" to "Lùgǔ", "贯彻" to "Guànchè", "一味" to "Yīwèi", "果断" to "Guǒduàn", "匮乏" to "Kuìfá", "成立" to "Chénglì", "清爽" to "Qīngshuǎng", "人质" to "Rénzhì", "斡旋" to "Wòxuán", "衰退" to "Shuāituì", "滴落" to "Dīluò", "余地" to "Yúdì", "疲惫" to "Píbèi", "油腻" to "Yóunì", "蓄意" to "Xùyì", "朴素" to "Pǔsù", "着手" to "Zhuóshǒu", "特有" to "Tèyǒu", "体贴" to "Tǐtiē")

internal data class OnboardingStepState(
    val selected: Set<String>,
    val onToggle: (String) -> Unit,
    val search: String,
    val onSearch: (String) -> Unit,
    val name: String,
    val onName: (String) -> Unit,
    val email: String,
    val onEmail: (String) -> Unit
)

@Composable
internal fun NativeLanguageBody(state: OnboardingStepState) {
    val spec = onboardingPages.getValue(2)
    QuestionHeading(spec, 2)
    Spacer(Modifier.height(10.dp))
    spec.options.filter { it.label.contains(state.search, true) || it.detail.contains(state.search, true) }
        .forEach { LanguageRow(it, it.id in state.selected) { state.onToggle(it.id) } }
}

@Composable
internal fun AgeSelectionBody(state: OnboardingStepState) {
    val spec = onboardingPages.getValue(3)
    QuestionHeading(spec, 3)
    Spacer(Modifier.height(14.dp))
    SmallBadge("◷   3-minute quiz")
    Spacer(Modifier.height(15.dp))
    AgeGrid(spec.options, state.selected, state.onToggle)
}

@Composable
internal fun CurrentLevelBody(state: OnboardingStepState) {
    val spec = onboardingPages.getValue(6)
    QuestionHeading(spec, 6)
    Spacer(Modifier.height(18.dp))
    LevelGrid(spec.options, state.selected, state.onToggle)
}

@Composable
internal fun ChoiceQuestionBody(page: Int, state: OnboardingStepState) {
    val spec = onboardingPages.getValue(page)
    QuestionHeading(spec, page)
    Spacer(Modifier.height(if (spec.center) 26.dp else 18.dp))
    spec.options.forEach { choice ->
        ChoiceRow(choice, choice.id in state.selected) { state.onToggle(choice.id) }
        Spacer(Modifier.height(if (page >= 8) 8.dp else 10.dp))
    }
    
}

@Composable
private fun QuestionHeading(spec: StepCopy, page: Int) {
    Text(spec.title, color=Color.White, fontSize=if(page==3) 23.sp else 24.sp, lineHeight=if(page==3) 29.sp else 30.sp, fontWeight=FontWeight.ExtraBold, letterSpacing=(-.45).sp, textAlign=TextAlign.Center, modifier=Modifier.fillMaxWidth())
    if (spec.subtitle.isNotBlank()) {
        Spacer(Modifier.height(7.dp))
        Text(spec.subtitle, color=Muted, fontSize=12.sp, lineHeight=17.sp, textAlign=TextAlign.Center, modifier=Modifier.fillMaxWidth())
    }
}
@Composable
private fun ChoiceRow(choice: Choice, selected: Boolean, onClick:()->Unit) {
    val shape=RoundedCornerShape(15.dp)
    Row(Modifier.fillMaxWidth().height(60.dp).clip(shape).background(Panel).border(if(selected)1.dp else .7.dp,if(selected)Violet else Color(0xFF2B2B35),shape).clickable(onClick=onClick).padding(horizontal=12.dp), verticalAlignment=Alignment.CenterVertically) {
        Box(Modifier.width(38.dp).height(24.dp), contentAlignment=Alignment.CenterStart) {
            when {
                choice.imageRes != null -> Image(
                    painter = painterResource(choice.imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp)
                )
                choice.vectorIcon != null -> Icon(choice.vectorIcon, contentDescription = null, tint = Violet, modifier = Modifier.size(22.dp))
                else -> Text(choice.icon, fontSize = 20.sp, maxLines = 1)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(choice.label,color=Color.White,fontSize=13.sp,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            if(choice.detail.isNotBlank()) Text(choice.detail,color=Muted,fontSize=10.sp,maxLines=1,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        Box(Modifier.size(17.dp).clip(CircleShape).border(1.dp,if(selected)Violet else Color(0xFF55545E),CircleShape).background(if(selected)Violet else Color.Transparent),contentAlignment=Alignment.Center) {
            if(selected) Icon(Icons.Default.Check,null,tint=Color.White,modifier=Modifier.size(12.dp))
        }
    }
}

@Composable
private fun AgeGrid(options:List<Choice>,selected:Set<String>,onToggle:(String)->Unit) {
    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.fillMaxWidth().height(310.dp),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(10.dp),userScrollEnabled=false) {
        items(options) { c -> Column(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp)).background(Panel).border(if(c.id in selected)1.dp else .5.dp,if(c.id in selected)Violet else Panel2,RoundedCornerShape(14.dp)).clickable{onToggle(c.id)}.padding(6.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            c.imageRes?.let { image ->
                Image(painterResource(image), contentDescription = c.label, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().weight(1f))
            }
            Text(c.label,color=Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,modifier=Modifier.padding(vertical=5.dp))
        } }
    }
}

@Composable
private fun LevelGrid(options:List<Choice>,selected:Set<String>,onToggle:(String)->Unit) {
    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.fillMaxWidth().height(494.dp),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(10.dp),userScrollEnabled=false) {
        items(options) { c ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color.White)
                    .border(if(c.id in selected) 2.dp else 1.dp, if(c.id in selected) Violet else Color(0xFFE1E1E1), RoundedCornerShape(13.dp))
                    .clickable { onToggle(c.id) }
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                c.imageRes?.let { image ->
                    Image(
                        painter = painterResource(image),
                        contentDescription = c.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(72.dp)
                    )
                }
                Text(c.label, color=Color(0xFF24212B), fontSize=11.sp, fontWeight=FontWeight.Bold, textAlign=TextAlign.Center, maxLines=2)
            }
        }
    }
}

@Composable
private fun LanguageRow(choice:Choice,selected:Boolean,onClick:()->Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .height(60.dp)
            .clip(shape)
            .background(Panel)
            .border(if (selected) 1.dp else 0.7.dp, if (selected) Violet else Panel2, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(40.dp), contentAlignment = Alignment.CenterStart) {
            Text(choice.icon, fontSize = 23.sp, maxLines = 1)
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = choice.label,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Text(
                text = choice.detail,
                color = Muted,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(12.dp))
        SelectionMark(selected)
    }
}

@Composable
private fun SearchField(value:String,onValue:(String)->Unit,hint:String){
    TextField(value=value,onValueChange=onValue,placeholder={Text(hint,color=Muted,fontSize=12.sp)},singleLine=true,modifier=Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(15.dp)),colors=TextFieldDefaults.colors(focusedContainerColor=Panel,unfocusedContainerColor=Panel,focusedTextColor=Color.White,unfocusedTextColor=Color.White,focusedIndicatorColor=Color.Transparent,unfocusedIndicatorColor=Color.Transparent,cursorColor=Violet))
}

@Composable
private fun SelectionMark(selected:Boolean){Box(Modifier.size(16.dp).clip(CircleShape).background(if(selected)Violet else Color.Transparent).border(1.dp,if(selected)Violet else Color(0xFF56555F),CircleShape),contentAlignment=Alignment.Center){if(selected)Icon(Icons.Default.Check,null,tint=Color.White,modifier=Modifier.size(11.dp))}}

@Composable
private fun SmallBadge(text:String){Box(Modifier.clip(CircleShape).background(Panel).padding(horizontal=12.dp,vertical=6.dp)){Text(text,color=Color.White,fontSize=10.sp)}}

@Composable
internal fun NameBody(spec:StepCopy,name:String,onName:(String)->Unit){
    Spacer(Modifier.height(50.dp)); Text(spec.title,color=Color.White,fontSize=26.sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center,lineHeight=32.sp,modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(25.dp)); SearchField(name,onName,"Your name")
}

@Composable
internal fun VocabularyBody(page:Int,spec:StepCopy,selected:Set<String>,onToggle:(String)->Unit){
    Text(spec.title,color=Color.White,fontSize=24.sp,fontWeight=FontWeight.ExtraBold,lineHeight=30.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(7.dp));Text(spec.subtitle,color=Muted,fontSize=14.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(18.dp));
    val words=when(page){17->vocabA1;18->vocabB1;else->vocabC1}
    VocabularyChips(words, selected, onToggle, purple = page >= 18)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VocabularyChips(words:List<Pair<String,String>>,selected:Set<String>,onToggle:(String)->Unit,purple:Boolean) {
    FlowRow(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalArrangement=Arrangement.spacedBy(8.dp), maxItemsInEachRow=4) {
        words.forEach { (hanzi,pinyin) ->
            val chosen=hanzi in selected
            Row(Modifier.padding(horizontal=3.dp).clip(CircleShape).background(if(chosen)if(purple)Violet else Color(0xFF17BF72) else Panel2).clickable{onToggle(hanzi)}.padding(horizontal=12.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
                Text(hanzi,color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Bold)
                Spacer(Modifier.width(4.dp))
                Text("($pinyin)",color=if(chosen)Color.White else Color(0xFFC6C5CC),fontSize=13.sp)
            }
        }
    }
}

@Composable
internal fun ResultBody(spec:StepCopy,email:String,onEmail:(String)->Unit){
    Spacer(Modifier.height(26.dp));Text(spec.title,color=Color.White,fontSize=24.sp,lineHeight=30.sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(7.dp));Text(spec.subtitle,color=Muted,fontSize=11.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(18.dp));SearchField(email,onEmail,"Email");Spacer(Modifier.height(7.dp));Text("The analysis helps you understand your current vocabulary",color=Muted,fontSize=9.sp);Spacer(Modifier.height(120.dp));Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).padding(12.dp),verticalAlignment=Alignment.CenterVertically){Text("⚡ 30M+",color=Color.White,fontWeight=FontWeight.Bold);Spacer(Modifier.width(8.dp));Text("Trusted by learners around the world",color=Muted,fontSize=10.sp)}
}

@Composable
internal fun PlanBody(spec:StepCopy,learnerName:String=""){
    val title=if(learnerName.isBlank()) spec.title else "${learnerName.lowercase()}, your personalized plan is ready!"
    var started by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 1400),
        label = "plan-growth"
    )
    LaunchedEffect(Unit) { started = true }

    Spacer(Modifier.height(38.dp))
    Text(title,color=Color.White,fontSize=22.sp,fontWeight=FontWeight.ExtraBold,lineHeight=28.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    Text(spec.subtitle,color=Muted,fontSize=11.sp,lineHeight=17.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
    Spacer(Modifier.height(28.dp))
    Box(
        Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF251A3C), Color(0xFF171421))))
            .padding(18.dp)
    ) {
        Canvas(Modifier.fillMaxSize().padding(top=24.dp,bottom=25.dp)) {
            val baseline = size.height * .90f
            listOf(.18f,.42f,.66f,.90f).forEach { y ->
                drawLine(Color(0x335E5968), androidx.compose.ui.geometry.Offset(0f,size.height*y), androidx.compose.ui.geometry.Offset(size.width,size.height*y), 1.5f)
            }
            fun animatedY(target: Float) = baseline + (target - baseline) * progress
            val meliya = listOf(
                androidx.compose.ui.geometry.Offset(0f, animatedY(size.height*.88f)),
                androidx.compose.ui.geometry.Offset(size.width*.32f, animatedY(size.height*.70f)),
                androidx.compose.ui.geometry.Offset(size.width*.65f, animatedY(size.height*.40f)),
                androidx.compose.ui.geometry.Offset(size.width, animatedY(size.height*.10f))
            )
            val traditional = listOf(
                androidx.compose.ui.geometry.Offset(0f, animatedY(size.height*.88f)),
                androidx.compose.ui.geometry.Offset(size.width*.32f, animatedY(size.height*.80f)),
                androidx.compose.ui.geometry.Offset(size.width*.65f, animatedY(size.height*.68f)),
                androidx.compose.ui.geometry.Offset(size.width, animatedY(size.height*.55f))
            )
            for(i in 0 until meliya.lastIndex) drawLine(Violet,meliya[i],meliya[i+1],6f,cap=androidx.compose.ui.graphics.StrokeCap.Round)
            for(i in 0 until traditional.lastIndex) drawLine(Color(0xFFFF5B7F),traditional[i],traditional[i+1],5f,cap=androidx.compose.ui.graphics.StrokeCap.Round)
            drawCircle(Violet,8f,meliya.last())
            drawCircle(Color(0xFFFF5B7F),7f,traditional.last())
        }
        Text("Meliya",color=Color.White,fontSize=11.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.TopEnd).clip(CircleShape).background(Violet).padding(horizontal=12.dp,vertical=6.dp))
        Text("Other apps",color=Color.White,fontSize=10.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.align(Alignment.CenterEnd).padding(top=36.dp).clip(CircleShape).background(Color(0xFFFF5B7F)).padding(horizontal=10.dp,vertical=5.dp))
        Text("Today",color=Muted,fontSize=10.sp,modifier=Modifier.align(Alignment.BottomStart))
        Text("Week 4",color=Muted,fontSize=10.sp,modifier=Modifier.align(Alignment.BottomEnd))
    }
}

@Composable
internal fun SuperiorBody(spec:StepCopy){
    Spacer(Modifier.height(24.dp))
    Text(spec.title,color=Color.White,fontSize=23.sp,fontWeight=FontWeight.ExtraBold,lineHeight=29.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    Text(spec.subtitle,color=Muted,fontSize=11.sp,lineHeight=17.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
    Spacer(Modifier.height(20.dp))
    Box(Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(24.dp)).background(Brush.verticalGradient(listOf(Color(0xFF251641),Ink))),contentAlignment=Alignment.BottomCenter){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.Bottom,horizontalArrangement=Arrangement.Center){
            Image(painterResource(R.drawable.tutor_leo),"Leo",contentScale=ContentScale.Crop,modifier=Modifier.weight(1f).height(300.dp).clip(RoundedCornerShape(topStart=90.dp,topEnd=32.dp)))
            Image(painterResource(R.drawable.tutor_girl),"Female tutor",contentScale=ContentScale.Crop,modifier=Modifier.weight(1f).height(300.dp).clip(RoundedCornerShape(topStart=32.dp,topEnd=90.dp)))
        }
    }
}


