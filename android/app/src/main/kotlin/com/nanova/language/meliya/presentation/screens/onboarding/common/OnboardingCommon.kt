package com.nanova.language.meliya.presentation.screens.onboarding.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val OnboardingInk = Color(0xFF0D0D12)
val OnboardingPanel = Color(0xFF1A1A22)
val OnboardingPanel2 = Color(0xFF22222C)
val OnboardingMuted = Color(0xFFA6A5B0)
val OnboardingViolet = Color(0xFF8739F5)
val OnboardingViolet2 = Color(0xFF544DF4)
val OnboardingMint = Color(0xFF10D6A1)

// Backward compatibility aliases
val Ink = OnboardingInk
val Panel = OnboardingPanel
val Panel2 = OnboardingPanel2
val Muted = OnboardingMuted
val Violet = OnboardingViolet
val Violet2 = OnboardingViolet2
val Mint = OnboardingMint

data class OnboardingStepState(
    val selected: Set<String> = emptySet(),
    val onToggle: (String) -> Unit = {},
    val search: String = "",
    val onSearch: (String) -> Unit = {},
    val name: String = "",
    val onName: (String) -> Unit = {},
    val email: String = "",
    val onEmail: (String) -> Unit = {}
)

@Composable
fun QuestionHeading(
    title: String,
    subtitle: String = "",
    isLargeTitle: Boolean = false,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        color = Color.White,
        fontSize = if (isLargeTitle) 23.sp else 24.sp,
        lineHeight = if (isLargeTitle) 29.sp else 30.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.45).sp,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
    if (subtitle.isNotBlank()) {
        Spacer(Modifier.height(7.dp))
        Text(
            text = subtitle,
            color = OnboardingMuted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            textAlign = TextAlign.Center,
            modifier = modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ChoiceRow(
    label: String,
    detail: String = "",
    icon: String = "",
    imageRes: Int? = null,
    vectorIcon: ImageVector? = null,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(15.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(shape)
            .background(OnboardingPanel)
            .border(
                width = 0 .dp,
                color = if (selected) OnboardingViolet else Color(0xFF2B2B35),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.width(38.dp).height(24.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            when {
                imageRes != null -> Image(
                    painter = painterResource(imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp)
                )
                vectorIcon != null -> Icon(
                    imageVector = vectorIcon,
                    contentDescription = null,
                    tint = OnboardingViolet,
                    modifier = Modifier.size(22.dp)
                )
                icon.isNotBlank() -> Text(icon, fontSize = 20.sp, maxLines = 1)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (detail.isNotBlank()) {
                Text(
                    text = detail,
                    color = OnboardingMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        SelectionCheckmark(selected = selected)
    }
}

@Composable
fun SelectionCheckmark(selected: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(17.dp)
            .clip(CircleShape)
            .border(1.dp, if (selected) OnboardingViolet else Color(0xFF55545E), CircleShape)
            .background(if (selected) OnboardingViolet else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
fun OnboardingSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(hint, color = OnboardingMuted, fontSize = 12.sp) },
        singleLine = true,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(15.dp)),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = OnboardingPanel,
            unfocusedContainerColor = OnboardingPanel,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = OnboardingViolet
        )
    )
}

@Composable
fun SmallBadge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(OnboardingPanel)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text, color = Color.White, fontSize = 10.sp)
    }
}
