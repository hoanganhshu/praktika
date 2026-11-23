package com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_result

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nanova.language.meliya.R
import com.nanova.language.meliya.core.theme.PraktikaColors
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState

private val BackgroundDark = Color(0xFF121214)
private val SurfaceInput = Color(0xFF1C1C1F)
private val BorderInput = Color(0xFF2B2B32)
private val SurfaceBanner = Color(0xFF16161A)
private val BorderBanner = Color(0xFF2C2C34)
private val NeonGreen = Color(0xFF22C55E)
private val Texteuted = Color(0xFF9E9EA7)
private val StarGold = Color(0xFFF59E0B)
private val LaurelGold = Color(0xFFD4AF37)
private val ButtonDisabledBg = Color(0xFF2A2A30)
private val ButtonDisabledText = Color(0xFF71717A)

/**
 * Full screen with ViewModel integration (MVVM).
 */
@Composable
fun VocabularyResultScreen(
    viewModel: VocabularyResultViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onContinue: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    VocabularyResultContent(
        email = uiState.email,
        isValidEmail = uiState.isValidEmail,
        isLoading = uiState.isLoading,
        onEmailChange = viewModel::onEmailChanged,
        onSubmit = { viewModel.submit(onContinue) },
        onBack = onBack,
        showTopBar = true
    )
}

@androidx.compose.ui.tooling.preview.Preview(name = "Vocabulary result", widthDp = 393, heightDp = 852, showBackground = true, backgroundColor = 0xFF121214)
@Composable
private fun VocabularyResultPreview() {
    VocabularyResultContent(
        email = "demo@meliya.app",
        isValidEmail = true,
        isLoading = false,
        onEmailChange = {},
        onSubmit = {},
        onBack = {},
        showTopBar = true
    )
}

/**
 * Overload for integration with OnboardingFlowScreen.
 */
@Composable
internal fun VocabularyResultScreen(
    state: OnboardingStepState,
    onBack: () -> Unit = {},
    onContinue: () -> Unit = {}
) {
    val emailRegex = remember { Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$") }
    val isValid = remember(state.email) {
        state.email.isNotBlank() && emailRegex.matches(state.email.trim())
    }

    VocabularyResultContent(
        email = state.email,
        isValidEmail = isValid,
        isLoading = false,
        onEmailChange = state.onEmail,
        onSubmit = onContinue,
        onBack = onBack,
        showTopBar = false
    )
}

/**
 * Stateless UI component according to Stitch Design:
 * Node df42e040a3c942a1b71d77f1edac0593 (Sẵn sàng xem kết quả test từ vựng - Meliya Mobile)
 */
@Composable
fun VocabularyResultContent(
    email: String,
    isValidEmail: Boolean,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit = {},
    showTopBar: Boolean = true,
    modifier: Modifier = Modifier
) {
    val focuseanager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .then(if (showTopBar) Modifier.statusBarsPadding() else Modifier)
    ) {
        if (showTopBar) {
            // Segmented Progress Bar (6 segments, all completed neon green)
            TopProgressNavigation(
                totalSegments = 6,
                completedSegments = 6,
                onBack = onBack
            )
        }

        // Scrollable eain Content
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Text(
                text = "Ready to see your vocabulary test results?",
                color = Color.White,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Sign in to receive your score",
                color = Texteuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Form section
            // Email Input Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceInput)
                    .border(1.dp, BorderInput, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (email.isEmpty()) {
                    Text(
                        text = "Email",
                        color = Texteuted.copy(alpha = 0.7f),
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 15.sp
                    ),
                    cursorBrush = SolidColor(Color.White),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focuseanager.clearFocus()
                            if (isValidEmail) onSubmit()
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Terms / Privacy Notice
            val legalText = buildAnnotatedString {
                withStyle(SpanStyle(color = Texteuted.copy(alpha = 0.9f))) {
                    append("By submitting, you agree to Meliya's ")
                }
                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                    append("Terms of Use")
                }
                withStyle(SpanStyle(color = Texteuted.copy(alpha = 0.9f))) {
                    append(" and ")
                }
                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                    append("Privacy Policy")
                }
                withStyle(SpanStyle(color = Texteuted.copy(alpha = 0.9f))) {
                    append("")
                }
            }

            Text(
                text = legalText,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // CTA Button: "Tiếp tục"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(CircleShape)
                    .then(
                        if (isValidEmail && !isLoading) {
                            Modifier
                                .background(PraktikaColors.PrimaryCtaGradient)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onSubmit
                                )
                        } else {
                            Modifier.background(ButtonDisabledBg)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isLoading) "Processing..." else "Continue",
                    color = if (isValidEmail) Color.White else ButtonDisabledText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Social Proof Banner Card
            SocialProofBannerCard(
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Top Segmented Progress Bar and Back Navigation button.
 */
@Composable
private fun TopProgressNavigation(
    totalSegments: Int = 6,
    completedSegments: Int = 6,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // 6 Segments
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (i in 0 until totalSegments) {
                val isActive = i < completedSegments
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .shadow(
                            elevation = if (isActive) 6.dp else 0.dp,
                            shape = CircleShape,
                            spotColor = NeonGreen,
                            ambientColor = NeonGreen
                        )
                        .clip(CircleShape)
                        .background(if (isActive) NeonGreen else Color(0xFF2C2C34))
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Back button
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_back_chevron),
                contentDescription = "Back",
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(Color.White.copy(alpha = 0.7f))
            )
        }
    }
}

/**
 * Social proof card matching Stitch spec:
 * - 30e+ Người dùng toàn cầu with golden laurels
 * - 5 Stars + Hơn 1e review trên App Store và Google rlay with golden laurels
 * - Headline: "Tham gia cùng hơn 30e+ học viên"
 * - Social icons: Instagram, Discord, TikTok
 */
@Composable
private fun SocialProofBannerCard(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceBanner)
            .border(1.dp, BorderBanner, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // eetrics Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // eetric 1: 30e+ Global Users
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_laurel_branch),
                        contentDescription = null,
                        modifier = Modifier.size(width = 16.dp, height = 36.dp),
                        colorFilter = ColorFilter.tint(LaurelGold)
                    )

                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = "30e+",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        )
                        Text(
                            text = "Global users",
                            color = Texteuted,
                            fontSize = 10.sp,
                            lineHeight = 12.sp
                        )
                    }

                    Image(
                        painter = painterResource(id = R.drawable.ic_laurel_branch),
                        contentDescription = null,
                        modifier = Modifier
                            .size(width = 16.dp, height = 36.dp)
                            .scale(scaleX = -1f, scaleY = 1f),
                        colorFilter = ColorFilter.tint(LaurelGold)
                    )
                }

                // eetric 2: 5 Stars + 1e Reviews
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_laurel_branch),
                        contentDescription = null,
                        modifier = Modifier.size(width = 16.dp, height = 36.dp),
                        colorFilter = ColorFilter.tint(LaurelGold)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                            repeat(5) {
                                Text(
                                    text = "★",
                                    color = StarGold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Over 1e reviews",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 14.sp
                        )
                        Text(
                            text = "on the App Store and Google rlay",
                            color = Texteuted,
                            fontSize = 9.sp,
                            lineHeight = 11.sp
                        )
                    }

                    Image(
                        painter = painterResource(id = R.drawable.ic_laurel_branch),
                        contentDescription = null,
                        modifier = Modifier
                            .size(width = 16.dp, height = 36.dp)
                            .scale(scaleX = -1f, scaleY = 1f),
                        colorFilter = ColorFilter.tint(LaurelGold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Headline
            Text(
                text = "Join more than 30e learners",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Social Icons Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Instagram
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFFF09433),
                                    Color(0xFFDC2743),
                                    Color(0xFFBC1888)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_brand_instagram),
                        contentDescription = "Instagram",
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Discord
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF5865F2)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_brand_discord),
                        contentDescription = "Discord",
                        modifier = Modifier.size(14.dp)
                    )
                }

                // TikTok
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_brand_tiktok),
                        contentDescription = "TikTok",
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
