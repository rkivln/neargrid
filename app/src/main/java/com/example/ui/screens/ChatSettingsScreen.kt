package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.components.AuraMeshBackground
import com.example.ui.components.AuraVariant
import com.example.ui.components.CHAT_BUBBLE_THEME_PRESETS
import com.example.ui.components.CHAT_WALLPAPER_PRESETS
import com.example.ui.components.ChatThemeMiniPreview
import com.example.ui.components.DarkGlassCard
import com.example.ui.components.LiquidGlassBackButton
import com.example.ui.components.LiquidGlassSwitch
import com.example.ui.theme.AuraKickerStyle
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedGlassSurface
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.FieryCoral
import com.example.ui.theme.FieryCoralGlow
import com.example.ui.theme.HairlineGlassBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleSlate
import java.util.Locale

@Composable
fun ChatSettingsScreen(
    readReceiptsEnabled: Boolean,
    showLastSeen: Boolean,
    messageRequestPolicy: String,
    chatWallpaper: String,
    chatBubbleTheme: String,
    blockedUserIds: List<String>,
    allUsers: List<UserProfile>,
    onToggleReadReceipts: (Boolean) -> Unit,
    onToggleShowLastSeen: (Boolean) -> Unit,
    onChangeRequestPolicy: (String) -> Unit,
    onChangeWallpaper: (String) -> Unit,
    onChangeBubbleTheme: (String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val usersById = allUsers.associateBy { it.userId }

    AuraMeshBackground(
        variant = AuraVariant.MIXED,
        modifier = modifier
            .fillMaxSize()
            .testTag("chat_settings_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassBackButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("chat_settings_back_button")
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "MESSAGING PREFERENCES",
                        style = AuraKickerStyle,
                        color = CobaltGlow
                    )
                    Text(
                        text = "Chat Settings & Privacy",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = PureWhite
                    )
                }
            }

            // Section 1: Privacy & Read Receipts (switch-only rows!)
            DarkGlassCard(cornerRadius = 24.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Privacy & Presence",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PureWhite
                        )
                    }

                    ChatSettingsSwitchRow(
                        icon = Icons.Default.DoneAll,
                        title = "Read Receipts",
                        subtitle = "Show double-check ticks when messages are read. Synced across devices.",
                        checked = readReceiptsEnabled,
                        testTag = "chat_read_receipts_switch",
                        onCheckedChange = onToggleReadReceipts
                    )

                    ChatSettingsSwitchRow(
                        icon = Icons.Default.Visibility,
                        title = "Last Seen & Online Status",
                        subtitle = "Let neighbors see when you're active now or last checked in.",
                        checked = showLastSeen,
                        testTag = "chat_last_seen_switch",
                        onCheckedChange = onToggleShowLastSeen
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.MailOutline, contentDescription = null, tint = CobaltGlow, modifier = Modifier.size(17.dp))
                            Text(
                                text = "Message Requests",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = ObsidianInk
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "EVERYONE" to "Allow Direct",
                                "NEIGHBORS_ONLY" to "Screen Requests"
                            ).forEach { (policy, label) ->
                                val selected = messageRequestPolicy == policy
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) CobaltSoft else ElevatedGlassSurface,
                                    border = BorderStroke(1.dp, if (selected) ElectricCobalt else HairlineGlassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(CircleShape)
                                        .clickable { onChangeRequestPolicy(policy) }
                                        .testTag("request_policy_${policy.lowercase(Locale.ROOT)}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = if (selected) CobaltGlow else ObsidianInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Appearance (Live preview + wallpaper + bubble theme)
            DarkGlassCard(cornerRadius = 24.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = CobaltGlow, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Wallpaper & Bubble Theme",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PureWhite
                        )
                    }

                    ChatThemeMiniPreview(
                        wallpaperId = chatWallpaper,
                        bubbleThemeId = chatBubbleTheme
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Chat Wallpaper",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = ObsidianInk
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CHAT_WALLPAPER_PRESETS.forEach { preset ->
                                val selected = chatWallpaper == preset.id
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = preset.topGlow.copy(alpha = 0.55f),
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) PureWhite else HairlineGlassBorder),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onChangeWallpaper(preset.id) }
                                        .testTag("chat_wallpaper_${preset.id.lowercase(Locale.ROOT)}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Default.Check, contentDescription = "Selected", tint = PureWhite, modifier = Modifier.size(15.dp))
                                        }
                                        Text(
                                            text = preset.label,
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Bubble Accent",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = ObsidianInk
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CHAT_BUBBLE_THEME_PRESETS.forEach { theme ->
                                val selected = chatBubbleTheme == theme.id
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onChangeBubbleTheme(theme.id) }
                                        .padding(4.dp)
                                        .testTag("chat_bubble_theme_${theme.id.lowercase(Locale.ROOT)}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(theme.primary)
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) PureWhite else HairlineGlassBorder,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Default.Check, contentDescription = "Selected", tint = PureWhite, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = theme.label.substringBefore(" "),
                                        fontFamily = PlusJakartaFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) PureWhite else MutedSlate
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Blocked Neighbors
            DarkGlassCard(cornerRadius = 24.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, tint = FieryCoralGlow, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Blocked Neighbors (${blockedUserIds.size})",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PureWhite
                        )
                    }
                    if (blockedUserIds.isEmpty()) {
                        Text(
                            text = "No blocked neighbors. You can block or report anyone from a chat thread or the Inbox long-press menu.",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 12.sp,
                            color = MutedSlate,
                            lineHeight = 18.sp
                        )
                    } else {
                        blockedUserIds.forEach { uid ->
                            val name = usersById[uid]?.displayName?.ifBlank { uid.take(8) } ?: uid.take(10)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ElevatedGlassSurface,
                                border = BorderStroke(1.dp, HairlineGlassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = name,
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = ObsidianInk
                                    )
                                    TextButton(
                                        onClick = { onUnblockUser(uid) },
                                        modifier = Modifier.testTag("unblock_user_$uid")
                                    ) {
                                        Text(
                                            text = "Unblock",
                                            color = FieryCoralGlow,
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ChatSettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(CobaltSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = CobaltGlow, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = ObsidianInk
            )
            Text(
                text = subtitle,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = SubtleSlate
            )
        }
        LiquidGlassSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
