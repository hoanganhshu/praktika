package com.nanova.language.meliya.presentation.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.nanova.language.meliya.presentation.screens.onboarding.OnboardingPage
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState

internal data class OnboardingPreviewCase(val page: Int, val label: String)

internal class OnboardingPreviewProvider : PreviewParameterProvider<OnboardingPreviewCase> {
    override val values = sequenceOf(
        OnboardingPreviewCase(2, "Native language"),
        OnboardingPreviewCase(3, "Age"),
        OnboardingPreviewCase(4, "Gender"),
        OnboardingPreviewCase(5, "Learning goal"),
        OnboardingPreviewCase(6, "Current level"),
        OnboardingPreviewCase(7, "Target level"),
        OnboardingPreviewCase(8, "Learning experience"),
        OnboardingPreviewCase(9, "Study method"),
        OnboardingPreviewCase(10, "Last studied"),
        OnboardingPreviewCase(11, "Usage context"),
        OnboardingPreviewCase(12, "Interests"),
        OnboardingPreviewCase(13, "Upcoming event"),
        OnboardingPreviewCase(15, "Learner name"),
        OnboardingPreviewCase(17, "Vocabulary A1"),
        OnboardingPreviewCase(18, "Vocabulary B1"),
        OnboardingPreviewCase(19, "Vocabulary C1"),
        OnboardingPreviewCase(20, "Vocabulary result"),
        OnboardingPreviewCase(21, "Social proof"),
        OnboardingPreviewCase(22, "Personalized plan"),
        OnboardingPreviewCase(23, "Superior experience")
    )
}

@Preview(
    name = "Onboarding pages",
    group = "Onboarding",
    showBackground = true,
    backgroundColor = 0xFF0D0D12,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun OnboardingPagePreview(
    @PreviewParameter(OnboardingPreviewProvider::class) previewCase: OnboardingPreviewCase
) {
    OnboardingPreviewContent(previewCase.page)
}

@Composable
internal fun OnboardingPreviewContent(page: Int) {
    val state = OnboardingStepState(
        selected = emptySet(),
        onToggle = {},
        search = "",
        onSearch = {},
        name = "Hoàng Anh",
        onName = {},
        email = "demo@meliya.app",
        onEmail = {}
    )
    if (page in 20..22) {
        Box(Modifier.fillMaxSize().background(Color(0xFF0D0D12))) {
            OnboardingPage(page = page, state = state)
        }
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFF0D0D12))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            OnboardingPage(page = page, state = state)
        }
    }
}
