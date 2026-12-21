package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.ChatMessage
import com.example.data.model.Conversation
import com.example.ui.screens.initialsForName
import com.example.ui.theme.AmberLight
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CobaltHeroGradient
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedGlassSurface
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.FieryCoral
import com.example.ui.theme.FieryCoralGlow
import com.example.ui.theme.FieryCoralSoft
import com.example.ui.theme.HairlineGlassBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleSlate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val REPORT_REASONS = listOf("SPAM", "HARASSMENT", "SCAM", "UNSAFE", "OTHER")

@Composable
fun ReportNeighborDialog(
    targetName: String,
    onDismiss: () -> Unit,
    onSubmit: (reason: String, notes: String, alsoBlock: Boolean) -> Unit
) {
    var selectedReason by remember { mutableStateOf("SPAM") }
    var notes by remember { mutableStateOf("") }
    var alsoBlock by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkGlassCard,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = "Report $targetName",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = PureWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Select a reason for moderation review.",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 12.sp,
                    color = MutedSlate
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    REPORT_REASONS.forEach { reason ->
                        val active = selectedReason == reason
                        Surface(
                            shape = CircleShape,
                            color = if (active) FieryCoralSoft else ElevatedGlassSurface,
                            border = BorderStroke(1.dp, if (active) FieryCoral else HairlineGlassBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedReason = reason }
                                .testTag("report_reason_${reason.lowercase(Locale.ROOT)}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = reason,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp,
                                    color = if (active) FieryCoralGlow else ObsidianInk
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(500) },
                    label = { Text("Details (optional)", fontFamily = PlusJakartaFontFamily) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FieryCoral,
                        unfocusedBorderColor = HairlineGlassBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = ObsidianInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_notes_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Also block this neighbor",
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 13.sp,
                        color = ObsidianInk,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassSwitch(
                        checked = alsoBlock,
                        onCheckedChange = { alsoBlock = it },
                        modifier = Modifier.testTag("report_also_block_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedReason, notes.trim(), alsoBlock) },
                colors = ButtonDefaults.buttonColors(containerColor = FieryCoral),
                shape = CircleShape,
                modifier = Modifier.testTag("submit_report_button")
            ) {
                Text("Submit", color = PureWhite, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedSlate, fontFamily = PlusJakartaFontFamily)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForwardMessageSheet(
    conversations: List<Conversation>,
    currentConversationId: String,
    currentUserId: String,
    blockedUserIds: List<String>,
    onSelectTarget: (Conversation) -> Unit,
    onDismiss: () -> Unit
) {
    val blockedSet = remember(blockedUserIds) { blockedUserIds.toSet() }
    val targets = remember(conversations, currentConversationId, blockedSet, currentUserId) {
        conversations.filter { conv ->
            val otherUid = conv.participantIds.firstOrNull { it != currentUserId }
            conv.id != currentConversationId &&
                conv.requestStatus != "DECLINED" &&
                (otherUid == null || !blockedSet.contains(otherUid))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DarkGlassCard,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Forward, contentDescription = null, tint = CobaltGlow, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Forward To",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = PureWhite
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = MutedSlate)
                }
            }

            if (targets.isEmpty()) {
                Text(
                    text = "No other active conversations available to forward to.",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 13.sp,
                    color = MutedSlate,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(targets, key = { it.id }) { target ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ElevatedGlassSurface,
                            border = BorderStroke(1.dp, HairlineGlassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectTarget(target) }
                                .testTag("forward_target_${target.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(CobaltHeroGradient),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initialsForName(target.participantName),
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = PureWhite
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = target.participantName.ifBlank { "Neighbor" },
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = target.relatedPostTitle.ifBlank { target.distanceBand },
                                        fontFamily = PlusJakartaFontFamily,
                                        fontSize = 11.sp,
                                        color = MutedSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Send",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = CobaltGlow
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPinPickerSheet(
    distanceBand: String,
    onShareLocation: (label: String, band: String) -> Unit,
    onDismiss: () -> Unit
) {
    val safeSpots = remember(distanceBand) {
        listOf(
            "Oakwood Community Pavilion" to "Public well-lit spot",
            "Main Library Entrance" to "Verified civic landmark",
            "Neighborhood Park Bench" to "Open daytime handoff",
            "Current Area ($distanceBand)" to "Fuzzy neighborhood band only"
        )
    }
    var customSpot by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DarkGlassCard,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Share Safe Location Pin",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = PureWhite
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = MutedSlate)
                }
            }

            safeSpots.forEach { (label, subtitle) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedGlassSurface,
                    border = BorderStroke(1.dp, HairlineGlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onShareLocation(label, subtitle) }
                        .testTag("location_pin_option_${label.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_")}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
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
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = CobaltGlow, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PureWhite
                            )
                            Text(
                                text = subtitle,
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 11.sp,
                                color = MutedSlate
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customSpot,
                    onValueChange = { customSpot = it.take(120) },
                    placeholder = { Text("Custom public landmark...", fontFamily = PlusJakartaFontFamily, fontSize = 13.sp, color = MutedSlate) },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCobalt,
                        unfocusedBorderColor = HairlineGlassBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = ObsidianInk
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_location_pin_input")
                )
                Button(
                    onClick = {
                        if (customSpot.isNotBlank()) {
                            onShareLocation(customSpot.trim(), "Shared public landmark")
                        }
                    },
                    enabled = customSpot.isNotBlank(),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("send_custom_location_pin_button")
                ) {
                    Text("Pin", color = PureWhite, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadInfoSheet(
    conversation: Conversation,
    messages: List<ChatMessage>,
    currentUserId: String,
    activeWallpaperId: String,
    isBlocked: Boolean,
    initialShowStarredOnly: Boolean = false,
    onTogglePin: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleArchive: () -> Unit,
    onChangeWallpaper: (String?) -> Unit,
    onJumpToMessage: (String) -> Unit,
    onOpenPhoto: (ChatMessage) -> Unit,
    onBlockOrUnblock: () -> Unit,
    onReport: () -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember(initialShowStarredOnly) { mutableStateOf(if (initialShowStarredOnly) 1 else 0) }
    val starredMessages = remember(messages, currentUserId) {
        messages.filter { it.starredBy.contains(currentUserId) && !it.isUnsent }
    }
    val mediaMessages = remember(messages) {
        messages.filter { !it.isUnsent && (it.messageType == "PHOTO" || it.messageType == "LOCATION") }
    }
    val isPinned = conversation.pinnedBy.contains(currentUserId)
    val isMuted = conversation.mutedBy.contains(currentUserId)
    val isArchived = conversation.archivedBy.contains(currentUserId)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DarkGlassCard,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CobaltHeroGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initialsForName(conversation.participantName),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PureWhite
                        )
                    }
                    Column {
                        Text(
                            text = conversation.participantName.ifBlank { "Neighbor" },
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = PureWhite
                        )
                        Text(
                            text = conversation.relatedPostTitle.ifBlank { conversation.distanceBand },
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 12.sp,
                            color = CobaltGlow,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close thread info", tint = MutedSlate)
                }
            }

            // Section pills: Details / Starred / Media
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    0 to "Options",
                    1 to "Starred (${starredMessages.size})",
                    2 to "Media (${mediaMessages.size})"
                ).forEach { (idx, label) ->
                    val selected = activeTab == idx
                    Surface(
                        shape = CircleShape,
                        color = if (selected) CobaltSoft else ElevatedGlassSurface,
                        border = BorderStroke(1.dp, if (selected) ElectricCobalt else HairlineGlassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable { activeTab = idx }
                            .testTag("thread_info_tab_$idx")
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

            when (activeTab) {
                0 -> {
                    // Switch-only controls respecting user's sliding-switch preference
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoSwitchRow(
                            icon = Icons.Default.PushPin,
                            title = "Pin conversation",
                            checked = isPinned,
                            testTag = "thread_info_pin_switch",
                            onCheckedChange = { onTogglePin() }
                        )
                        InfoSwitchRow(
                            icon = Icons.AutoMirrored.Filled.VolumeOff,
                            title = "Mute notifications",
                            checked = isMuted,
                            testTag = "thread_info_mute_switch",
                            onCheckedChange = { onToggleMute() }
                        )
                        InfoSwitchRow(
                            icon = Icons.Default.Archive,
                            title = "Archive chat",
                            checked = isArchived,
                            testTag = "thread_info_archive_switch",
                            onCheckedChange = { onToggleArchive() }
                        )
                    }

                    // Per-thread Wallpaper Override
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = CobaltGlow, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Thread Wallpaper",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = ObsidianInk
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CHAT_WALLPAPER_PRESETS.forEach { preset ->
                            val selected = activeWallpaperId == preset.id
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = preset.topGlow.copy(alpha = 0.55f),
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) PureWhite else HairlineGlassBorder),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onChangeWallpaper(preset.id) }
                                    .testTag("thread_wallpaper_${preset.id.lowercase(Locale.ROOT)}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = preset.label.substringBefore(" "),
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = FieryCoralSoft,
                            border = BorderStroke(1.dp, FieryCoral.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(CircleShape)
                                .clickable { onBlockOrUnblock() }
                                .testTag("thread_info_block_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Block, contentDescription = null, tint = FieryCoralGlow, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBlocked) "Unblock" else "Block",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = FieryCoralGlow
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = ElevatedGlassSurface,
                            border = BorderStroke(1.dp, HairlineGlassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(CircleShape)
                                .clickable { onReport() }
                                .testTag("thread_info_report_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Flag, contentDescription = null, tint = AmberLight, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Report",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = ObsidianInk
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (starredMessages.isEmpty()) {
                        Text(
                            text = "No starred messages in this thread yet. Long-press any message to star it.",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 13.sp,
                            color = MutedSlate,
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(260.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(starredMessages, key = { it.id }) { msg ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ElevatedGlassSurface,
                                    border = BorderStroke(1.dp, HairlineGlassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            onJumpToMessage(msg.id)
                                            onDismiss()
                                        }
                                        .testTag("starred_msg_${msg.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = AmberLight, modifier = Modifier.size(18.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${msg.senderName} • ${SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(msg.timestamp))}",
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 10.sp,
                                                color = SubtleSlate
                                            )
                                            Text(
                                                text = msg.text,
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 13.sp,
                                                color = ObsidianInk,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (mediaMessages.isEmpty()) {
                        Text(
                            text = "Shared photos and location pins will appear here.",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 13.sp,
                            color = MutedSlate,
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.height(260.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(mediaMessages, key = { it.id }) { msg ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ElevatedGlassSurface,
                                    border = BorderStroke(1.dp, HairlineGlassBorder),
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (msg.messageType == "PHOTO") onOpenPhoto(msg) else {
                                                onJumpToMessage(msg.id)
                                                onDismiss()
                                            }
                                        }
                                ) {
                                    if (msg.messageType == "PHOTO") {
                                        ChatPhotoImage(
                                            mediaUri = msg.mediaUri,
                                            thumbnailBase64 = msg.mediaThumbnailBase64,
                                            contentDescription = "Shared photo",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(8.dp),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(22.dp))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = msg.locationLabel ?: msg.meetingPoint ?: "Pin",
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 10.sp,
                                                color = ObsidianInk,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ElevatedGlassSurface,
        border = BorderStroke(1.dp, HairlineGlassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(icon, contentDescription = null, tint = CobaltGlow, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = ObsidianInk
                )
            }
            LiquidGlassSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}

@Composable
fun FullScreenPhotoViewerDialog(
    message: ChatMessage,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { onDismiss() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianCanvas.copy(alpha = 0.96f))
        ) {
            ChatPhotoImage(
                mediaUri = message.mediaUri,
                thumbnailBase64 = message.mediaThumbnailBase64,
                contentDescription = "Full photo preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = message.senderName,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = PureWhite
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close photo", tint = PureWhite)
                }
            }
        }
    }
}

@Composable
fun ChatPhotoImage(
    mediaUri: String?,
    thumbnailBase64: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val decodedBitmap = remember(thumbnailBase64) {
        if (thumbnailBase64.isNullOrBlank()) null
        else try {
            val clean = thumbnailBase64.substringAfter("base64,", thumbnailBase64)
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    when {
        decodedBitmap != null -> {
            Image(
                bitmap = decodedBitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        !mediaUri.isNullOrBlank() -> {
            AsyncImage(
                model = mediaUri,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        else -> {
            Box(
                modifier = modifier.background(ElevatedGlassSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Photo, contentDescription = contentDescription, tint = MutedSlate)
            }
        }
    }
}
