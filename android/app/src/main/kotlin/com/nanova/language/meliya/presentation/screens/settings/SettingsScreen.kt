package com.nanova.language.meliya.presentation.screens.settings

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanova.language.meliya.R
import com.nanova.language.meliya.core.theme.PraktikaTheme

private val BgDark = Color(0xFF000000)
private val CardDark = Color(0xFF161618)
private val CardBorder = Color(0x66222225)
private val DividerDark = Color(0xFF232326)
private val TextMuted = Color(0xFF8E8E93)
private val TextSubtle = Color(0xFF636366)
private val PillButtonPurpleBg = Color(0xFF27203B)
private val PillButtonPurpleText = Color(0xFFA78BFA)
private val DismissBtnBg = Color(0xFF1C1C1E)

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onNavigateToTutor: () -> Unit = {},
    onNavigateToPremium: () -> Unit = {},
    onNavigateToLanguage: () -> Unit = {},
    onNavigateToNativeLanguage: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(state.isSignedOut) {
        if (state.isSignedOut) onSignOut()
    }

    SettingsContent(
        state = state,
        onBack = onBack,
        onJoinDiscord = { /* Open Discord */ },
        onNavigateToTutor = onNavigateToTutor,
        onNavigateToPremium = onNavigateToPremium,
        onNavigateToLanguage = onNavigateToLanguage,
        onNavigateToNativeLanguage = onNavigateToNativeLanguage,
        onNavigateToNotifications = onNavigateToNotifications,
        onAddStreakWidget = viewModel::addStreakWidget,
        onCopyUserId = viewModel::copyUserId,
        onSignOut = viewModel::signOut
    )
}

@Composable
fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onJoinDiscord: () -> Unit,
    onNavigateToTutor: () -> Unit,
    onNavigateToPremium: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToNativeLanguage: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onAddStreakWidget: () -> Unit,
    onCopyUserId: () -> Unit,
    onSignOut: () -> Unit
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 24.dp)
        ) {
            // 1. Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(DismissBtnBg)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Settings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    letterSpacing = (-0.3).sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 44.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Discord Community Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF4E5FF0), Color(0xFF5865F2), Color(0xFF6875F5))
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_brand_discord),
                            contentDescription = "Discord",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                        Column {
                            Text(
                                text = "Discord community",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                lineHeight = 21.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Meet, learn and join events",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                            .clickable { onJoinDiscord() }
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Join",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Personal Section
            SectionHeader(title = "PERSONAL")
            Spacer(modifier = Modifier.height(8.dp))
            SettingsCardContainer {
                SettingsRowItem(
                    icon = Icons.Default.Person,
                    label = "Name",
                    value = state.userName,
                    onClick = { /* Edit name */ }
                )
                HorizontalDivider(color = DividerDark, thickness = 0.8.dp)
                SettingsRowItem(
                    icon = Icons.Default.Email,
                    label = "Email",
                    value = state.userEmail,
                    onClick = { /* Edit email */ }
                )
                HorizontalDivider(color = DividerDark, thickness = 0.8.dp)
                SettingsRowItemWithCustomValue(
                    icon = Icons.Default.Language,
                    label = "Native Language",
                    onClick = onNavigateToNativeLanguage
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = state.nativeLanguageFlagRes),
                            contentDescription = "Vietnam flag",
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = state.nativeLanguageName,
                            fontSize = 15.sp,
                            color = TextMuted
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = TextSubtle,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                HorizontalDivider(color = DividerDark, thickness = 0.8.dp)
                SettingsRowItemWithCustomValue(
                    icon = Icons.Default.Language,
                    label = "App language",
                    onClick = onNavigateToLanguage
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = state.appLanguageFlagRes),
                            contentDescription = "UK flag",
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = state.appLanguageName,
                            fontSize = 15.sp,
                            color = TextMuted
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = TextSubtle,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. General Section
            SectionHeader(title = "GENERAL")
            Spacer(modifier = Modifier.height(8.dp))
            SettingsCardContainer {
                SettingsRowItem(
                    icon = Icons.Default.Face,
                    label = "Tutor",
                    value = state.tutorName,
                    onClick = onNavigateToTutor
                )
                HorizontalDivider(color = DividerDark, thickness = 0.8.dp)
                SettingsRowItem(
                    icon = Icons.Default.Notifications,
                    label = "Notifications",
                    value = if (state.notificationsEnabled) "" else "Off",
                    onClick = onNavigateToNotifications
                )
                HorizontalDivider(color = DividerDark, thickness = 0.8.dp)
                SettingsRowItemWithCustomValue(
                    icon = Icons.Default.LocalFireDepartment,
                    label = "Streak widget",
                    onClick = onAddStreakWidget
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PillButtonPurpleBg)
                            .clickable { onAddStreakWidget() }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.streakWidgetAdded) "Added" else "Add",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PillButtonPurpleText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 5. Plan Section
            SectionHeader(title = "PLAN")
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = state.targetLanguageFlagRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = state.currentPlan,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF2C2242))
                            .clickable { onNavigateToPremium() }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Adjust",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PillButtonPurpleText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 6. Contact and Help Section
            SectionHeader(title = "CONTACT AND HELP")
            Spacer(modifier = Modifier.height(8.dp))
            SettingsCardContainer {
                SettingsRowItem(
                    icon = Icons.Default.Email,
                    label = "Contact via Email",
                    onClick = { /* Contact Email */ }
                )
                HorizontalDivider(color = DividerDark, thickness = 0.8.dp)
                SettingsRowItem(
                    icon = Icons.Default.Tune,
                    label = "Manage subscription",
                    onClick = onNavigateToPremium
                )
                HorizontalDivider(color = DividerDark, thickness = 0.8.dp)
                SettingsRowItemExternal(
                    icon = Icons.Default.Description,
                    label = "Terms & Conditions",
                    onClick = { /* Terms */ }
                )
                HorizontalDivider(color = DividerDark, thickness = 0.8.dp)
                SettingsRowItemExternal(
                    icon = Icons.Default.Description,
                    label = "Privacy Policy",
                    onClick = { /* Privacy */ }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 7. Sign Out Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                    .clickable { onSignOut() }
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Sign Out",
                        tint = Color(0xFFD1D5DB),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Sign Out",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextMuted,
        letterSpacing = 0.6.sp,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingsCardContainer(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardDark)
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    label: String,
    value: String = "",
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFD1D5DB),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (value.isNotBlank()) {
                Text(
                    text = value,
                    fontSize = 15.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 160.dp)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextSubtle,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SettingsRowItemWithCustomValue(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    valueContent: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFD1D5DB),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }

        valueContent()
    }
}

@Composable
private fun SettingsRowItemExternal(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFD1D5DB),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }

        Icon(
            painter = painterResource(id = R.drawable.ic_external_link),
            contentDescription = null,
            tint = TextSubtle,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Preview(name = "Settings Screen", showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    PraktikaTheme(darkTheme = true) {
        SettingsContent(
            state = SettingsUiState(),
            onBack = {},
            onJoinDiscord = {},
            onNavigateToTutor = {},
            onNavigateToPremium = {},
            onNavigateToLanguage = {},
            onAddStreakWidget = {},
            onCopyUserId = {},
            onSignOut = {}
        )
    }
}
