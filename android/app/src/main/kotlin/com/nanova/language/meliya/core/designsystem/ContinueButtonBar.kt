package com.nanova.language.meliya.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nanova.language.meliya.R
import com.nanova.language.meliya.core.theme.PraktikaThemeAccessor

@Composable
fun ContinueButtonBar(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = PraktikaThemeAccessor.colors.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        background.copy(alpha = 0f),
                        background.copy(alpha = 0.94f),
                        background
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        PraktikaPrimaryButton(
            text = stringResource(R.string.action_continue),
            enabled = enabled,
            onClick = onClick,
            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
        )
    }
}
