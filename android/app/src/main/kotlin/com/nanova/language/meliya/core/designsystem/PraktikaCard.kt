package com.nanova.language.meliya.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanova.language.meliya.core.theme.PraktikaThemeAccessor

@Composable
fun PraktikaSelectableCard(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    val colors = PraktikaThemeAccessor.colors

    val backgroundColor = if (isSelected) {
        colors.cardSelectedBackground
    } else {
        colors.card
    }

    val borderColor = if (isSelected) {
        colors.cardSelectedBorder
    } else {
        colors.border
    }

    val borderWidth = if (isSelected) 2.dp else 1.dp

    Box(
        modifier = modifier
            .shadow(
                elevation = if (isSelected) 6.dp else 2.dp,
                shape = RoundedCornerShape(cornerRadius),
                spotColor = if (isSelected) colors.cardSelectedBorder.copy(alpha = 0.25f) else colors.border.copy(alpha = 0.1f)
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = RoundedCornerShape(cornerRadius)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = colors.cardSelectedBorder.copy(alpha = 0.15f)),
                onClick = onClick
            )
            .padding(14.dp)
    ) {
        content()
    }
}
