package com.nanova.language.meliya.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.nanova.language.meliya.R
import com.nanova.language.meliya.core.theme.PraktikaColors
import com.nanova.language.meliya.core.theme.PraktikaThemeAccessor

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val index: Int
)

@Composable
fun PraktikaBottomNav(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    items: List<BottomNavItem>? = null
) {
    val colors = PraktikaThemeAccessor.colors
    val resolvedItems = items ?: listOf(
        BottomNavItem(stringResource(R.string.nav_lessons), Icons.Default.School, 0),
        BottomNavItem(stringResource(R.string.nav_practice), Icons.Default.ChatBubble, 1),
        BottomNavItem(stringResource(R.string.nav_vocabulary), Icons.Default.Book, 2),
        BottomNavItem(stringResource(R.string.nav_profile), Icons.Default.Person, 3)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black)
            .border(width = 0.5.dp, color = colors.border)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            resolvedItems.forEach { item ->
                val isSelected = item.index == selectedIndex
                val tint = if (isSelected) PraktikaColors.LavenderMain else colors.textMuted
                val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(item.index) }
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.title,
                        fontSize = 11.sp,
                        fontWeight = fontWeight,
                        color = tint
                    )
                }
            }
        }

    }
}
