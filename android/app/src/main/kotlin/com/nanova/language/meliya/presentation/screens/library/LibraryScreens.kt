package com.nanova.language.meliya.presentation.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanova.language.meliya.domain.model.PremiumPlan
import com.nanova.language.meliya.domain.usecase.GetPremiumPlansUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

private val ScreenBg = Color(0xFF0B0B0F)
private val CardBg = Color(0xFF191920)
private val SubText = Color(0xFF9B99A4)
private val Purple = Color(0xFF8B39F5)

@HiltViewModel
class PremiumViewModel @Inject constructor(
    getPlans: GetPremiumPlansUseCase
) : ViewModel() {
    val plans = getPlans().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

@Composable
fun PremiumScreen(
    onBack: () -> Unit,
    viewModel: PremiumViewModel = hiltViewModel()
) {
    val plans by viewModel.plans.collectAsState()
    PremiumContent(plans = plans, onBack = onBack)
}

@Composable
fun PremiumContent(
    plans: List<PremiumPlan>,
    onBack: () -> Unit
) {
    var selectedId by remember(plans) { mutableStateOf(plans.firstOrNull { it.isDefault }?.id ?: plans.firstOrNull()?.id.orEmpty()) }
    Column(Modifier.fillMaxSize().background(ScreenBg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("×", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Light, modifier = Modifier.clickable(onClick = onBack).padding(end = 12.dp))
            Text("50% special offer for you", color = SubText, fontSize = 10.sp)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 17.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(CircleShape).background(Color(0xFF221831)).padding(horizontal = 13.dp, vertical = 7.dp)) {
                Text("✦", color = Color(0xFFC28CFF), fontSize = 14.sp)
                Spacer(Modifier.width(6.dp))
                Text("Meliya Premium", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text("Unlock Susan's plan for you", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 26.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(5.dp))
            Text("Unlimited learning with your personalized AI tutor", color = SubText, fontSize = 10.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(15.dp))
            plans.forEach { plan ->
                PremiumPlanCard(plan = plan, selected = plan.id == selectedId, onClick = { selectedId = plan.id })
                Spacer(Modifier.height(8.dp))
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CardBg).padding(9.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                listOf("rayral", "mastercard", "VISA", "G ray").forEach {
                    Text(it, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("✓  7-day money-back guarantee", color = Color(0xFF64D9A5), fontSize = 9.sp)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().clip(CircleShape).background(Brush.horizontalGradient(listOf(Color(0xFF8D37F5), Color(0xFF5549F5)))).clickable { }.padding(vertical = 13.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Continue", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.height(9.dp))
            Text("Secure payment  ·  Cancel anytime", color = SubText, fontSize = 8.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PremiumPlanCard(plan: PremiumPlan, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Color(0xFF21152F) else CardBg)
            .border(if (selected) 1.4.dp else 0.7.dp, if (selected) Purple else Color(0xFF303039), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(17.dp).clip(CircleShape).border(1.3.dp, if (selected) Purple else Color(0xFF63626A), CircleShape), contentAlignment = Alignment.Center) {
            if (selected) Box(Modifier.size(9.dp).clip(CircleShape).background(Purple))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(plan.name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                plan.savingsBadge?.let {
                    Spacer(Modifier.width(6.dp))
                    Text(it, color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(CircleShape).background(Purple).padding(horizontal = 6.dp, vertical = 2.dp))
                }
                if (selected) {
                    Spacer(Modifier.width(5.dp))
                    Text("eOST rOrULAR", color = Color(0xFFC397FF), fontSize = 6.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(plan.billingCycle, color = SubText, fontSize = 8.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(plan.price, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("/month", color = SubText, fontSize = 7.sp)
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Premium", widthDp = 393, heightDp = 852)
@Composable
private fun PremiumScreenPreview() =
    com.nanova.language.meliya.presentation.preview.PremiumPreviewContent()
