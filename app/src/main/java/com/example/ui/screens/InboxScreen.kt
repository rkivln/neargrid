package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Conversation
import com.example.data.model.UserProfile
import com.example.ui.components.AuraMeshBackground
import com.example.ui.components.AuraVariant
import com.example.ui.components.DarkGlassCard
import com.example.ui.components.ReportNeighborDialog
import com.example.ui.components.TopProfileAvatarButton
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AmberLight
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CobaltHeroGradient
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedGlassSurface
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.FieryCoral
import com.example.ui.theme.FieryCoralGlow
import com.example.ui.theme.FieryCoralSoft
import com.example.ui.theme.HairlineGlassBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleSlate
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class InboxFilterTab(val label: String) {
    ALL("All"),
    UNREAD("Unread"),
    PINNED("Pinned"),
    REQUESTS("Requests"),
    ARCHIVED("Archived")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    conversations: List<Conversation>,
    onSelectConversation: (Conversation) -> Unit,
    currentUserId: String = "",
    allUsers: List<UserProfile> = emptyList(),
    blockedUserIds: List<String> = emptyList(),
    readReceiptsEnabled: Boolean = true,
    onStartChatWithUser: ((UserProfile) -> Unit)? = null,
    onTogglePin: ((Conversation) -> Unit)? = null,
    onToggleArchive: ((Conversation) -> Unit)? = null,
    onToggleMute: ((Conversation) -> Unit)? = null,
    onMarkUnread: ((Conversation) -> Unit)? = null,
    onAcceptRequest: ((Conversation) -> Unit)? = null,
    onDeclineRequest: ((Conversation) -> Unit)? = null,
    onBlockUser: ((String) -> Unit)? = null,
    onReportUser: ((targetUserId: String, targetName: String, reason: String, notes: String) -> Unit)? = null,
    onOpenChatSettings: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null,
    userInitials: String = "NG",
    modifier: Modifier = Modifier
) {
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(InboxFilterTab.ALL) }
    var actionConversation by remember { mutableStateOf<Conversation?>(null) }
    var reportTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val usersById = remember(allUsers) { allUsers.associateBy { it.userId } }
    val blockedSet = remember(blockedUserIds) { blockedUserIds.toSet() }
    val nowMs = remember(conversations) { System.currentTimeMillis() }

    val activeOnlineUsers = remember(allUsers, currentUserId, blockedSet) {
        allUsers.filter { u ->
            u.userId.isNotBlank() &&
                u.userId != currentUserId &&
                !blockedSet.contains(u.userId) &&
                u.isOnline &&
                u.showLastSeen &&
                !u.hideOnlineStatus &&
                !u.incognito
        }.take(16)
    }

    val visibleBase = remember(conversations, currentUserId, blockedSet) {
        conversations.filter { conv ->
            val otherUid = conv.participantIds.firstOrNull { it != currentUserId }
            val isBlocked = otherUid != null && blockedSet.contains(otherUid)
            !isBlocked && conv.requestStatus != "DECLINED"
        }
    }

    val requestConversations = remember(visibleBase, currentUserId) {
        visibleBase.filter { it.requestStatus == "PENDING" && it.requestedBy != currentUserId }
    }
    val archivedConversations = remember(visibleBase, currentUserId) {
        visibleBase.filter { it.archivedBy.contains(currentUserId) && it.requestStatus != "PENDING" }
    }
    val mainConversations = remember(visibleBase, currentUserId) {
        visibleBase.filter {
            !it.archivedBy.contains(currentUserId) &&
                (it.requestStatus != "PENDING" || it.requestedBy == currentUserId)
        }
    }
    val unreadTotalCount = remember(mainConversations, currentUserId) {
        mainConversations.count { (it.unreadCounts[currentUserId] ?: 0) > 0 }
    }
    val pinnedCount = remember(mainConversations, currentUserId) {
        mainConversations.count { it.pinnedBy.contains(currentUserId) }
    }

    val displayedConversations = remember(
        selectedTab,
        searchQuery,
        mainConversations,
        requestConversations,
        archivedConversations,
        currentUserId
    ) {
        val tabList = when (selectedTab) {
            InboxFilterTab.ALL -> mainConversations
            InboxFilterTab.UNREAD -> mainConversations.filter { (it.unreadCounts[currentUserId] ?: 0) > 0 }
            InboxFilterTab.PINNED -> mainConversations.filter { it.pinnedBy.contains(currentUserId) }
            InboxFilterTab.REQUESTS -> requestConversations
            InboxFilterTab.ARCHIVED -> archivedConversations
        }
        val q = searchQuery.trim()
        val filtered = if (q.isEmpty()) {
            tabList
        } else {
            tabList.filter {
                it.participantName.contains(q, ignoreCase = true) ||
                    it.relatedPostTitle.contains(q, ignoreCase = true) ||
                    it.lastMessage.contains(q, ignoreCase = true)
            }
        }
        filtered.sortedWith(
            compareByDescending<Conversation> { it.pinnedBy.contains(currentUserId) }
                .thenByDescending { it.lastMessageTime }
        )
    }

    AuraMeshBackground(
        variant = AuraVariant.MIXED,
        modifier = modifier.testTag("inbox_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header (WhatsApp & IG hybrid)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = EmeraldLight,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Encrypted",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = EmeraldLight
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Messages",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                        color = PureWhite
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            searchExpanded = !searchExpanded
                            if (!searchExpanded) searchQuery = ""
                        },
                        modifier = Modifier.testTag("inbox_search_toggle")
                    ) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (searchExpanded) "Close search" else "Search messages",
                            tint = if (searchExpanded) CobaltGlow else PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    if (onOpenChatSettings != null) {
                        IconButton(
                            onClick = onOpenChatSettings,
                            modifier = Modifier.testTag("inbox_chat_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Chat settings",
                                tint = PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    if (onProfileClick != null) {
                        TopProfileAvatarButton(
                            initials = userInitials,
                            onClick = onProfileClick
                        )
                    }
                }
            }

            // Expandable Search Bar
            AnimatedVisibility(visible = searchExpanded) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search neighbors, alerts, or messages",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 13.sp,
                            color = MutedSlate
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = CobaltGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = MutedSlate,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCobalt,
                        unfocusedBorderColor = HairlineGlassBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = ObsidianInk,
                        focusedContainerColor = DarkGlassCard,
                        unfocusedContainerColor = DarkGlassCard
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("inbox_search_input")
                )
            }

            // Active Now Horizontal Strip (Instagram-style)
            if (activeOnlineUsers.isNotEmpty() && !searchExpanded && selectedTab == InboxFilterTab.ALL) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(activeOnlineUsers, key = { it.userId }) { user ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onStartChatWithUser?.invoke(user) }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("active_neighbor_${user.userId}")
                        ) {
                            Box(modifier = Modifier.size(54.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(CobaltHeroGradient)
                                        .border(1.5.dp, EmeraldMint.copy(alpha = 0.75f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initialsForName(user.displayName),
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = PureWhite
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(EmeraldMint)
                                        .border(2.dp, Color(0xFF090B10), CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = user.displayName.substringBefore(" ").ifBlank { "Neighbor" },
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                color = ObsidianInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Filter Pills (WhatsApp-style inbox segments)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InboxFilterTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    val badgeCount = when (tab) {
                        InboxFilterTab.UNREAD -> unreadTotalCount
                        InboxFilterTab.PINNED -> pinnedCount
                        InboxFilterTab.REQUESTS -> requestConversations.size
                        InboxFilterTab.ARCHIVED -> archivedConversations.size
                        InboxFilterTab.ALL -> 0
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) CobaltSoft else DarkGlassCard.copy(alpha = 0.85f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) ElectricCobalt else HairlineGlassBorder
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable { selectedTab = tab }
                            .testTag("inbox_filter_${tab.name.lowercase(Locale.ROOT)}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tab.label,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                                color = if (isSelected) CobaltGlow else ObsidianInk
                            )
                            if (badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (tab == InboxFilterTab.REQUESTS) FieryCoral
                                            else if (isSelected) ElectricCobalt
                                            else ElevatedGlassSurface
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = badgeCount.toString(),
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Thread List or Empty State
            if (displayedConversations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(start = 24.dp, end = 24.dp, bottom = 92.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val (emptyTitle, emptySubtitle) = when {
                        searchQuery.isNotBlank() -> "No Matches Found" to "Try searching another neighbor name, alert title, or keyword."
                        selectedTab == InboxFilterTab.UNREAD -> "All Caught Up" to "You have no unread messages right now."
                        selectedTab == InboxFilterTab.PINNED -> "No Pinned Threads" to "Long-press any conversation to pin it at the top."
                        selectedTab == InboxFilterTab.REQUESTS -> "No Message Requests" to "First-time messages from neighbors outside your threads will show here."
                        selectedTab == InboxFilterTab.ARCHIVED -> "No Archived Chats" to "Long-press any conversation to tuck it away in your archive."
                        else -> "No Active Conversations" to "When you connect with a neighbor about a safety alert, issue, or item, your encrypted chat will appear here."
                    }
                    DarkGlassCard(cornerRadius = 24.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(CobaltSoft)
                                    .border(1.dp, ElectricCobalt.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = CobaltGlow
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = emptyTitle,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = emptySubtitle,
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 13.sp,
                                color = MutedSlate,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    items(displayedConversations, key = { it.id }) { conv ->
                        val otherUid = conv.participantIds.firstOrNull { it != currentUserId }
                        val otherUser = otherUid?.let { usersById[it] }
                        val isOnlineVisible = otherUser != null &&
                            otherUser.isOnline &&
                            otherUser.showLastSeen &&
                            !otherUser.hideOnlineStatus
                        val typingTs = otherUid?.let { conv.typingAtBy[it] ?: 0L } ?: 0L
                        val isOtherTyping = typingTs > 0L && (nowMs - typingTs) < 8_000L
                        val isPinned = conv.pinnedBy.contains(currentUserId)
                        val isMuted = conv.mutedBy.contains(currentUserId)
                        val unreadCount = conv.unreadCounts[currentUserId] ?: 0
                        val otherReadAt = otherUid?.let { conv.lastReadAtBy[it] ?: 0L } ?: 0L
                        val isLastFromMe = currentUserId.isNotBlank() && conv.lastMessageSenderId == currentUserId
                        val isLastReadByOther = isLastFromMe &&
                            readReceiptsEnabled &&
                            (otherUser?.readReceiptsEnabled != false) &&
                            otherReadAt >= conv.lastMessageTime - 1000L &&
                            conv.lastMessageTime > 0L
                        val isPendingIncoming = conv.requestStatus == "PENDING" && conv.requestedBy != currentUserId

                        ConversationItemCard(
                            conversation = conv,
                            isOnline = isOnlineVisible,
                            isOtherTyping = isOtherTyping,
                            isPinned = isPinned,
                            isMuted = isMuted,
                            unreadCount = unreadCount,
                            showOutgoingTicks = isLastFromMe && readReceiptsEnabled,
                            isReadByOther = isLastReadByOther,
                            isPendingIncoming = isPendingIncoming,
                            onClick = { onSelectConversation(conv) },
                            onLongClick = { actionConversation = conv },
                            onAcceptRequest = { onAcceptRequest?.invoke(conv) },
                            onDeclineRequest = { onDeclineRequest?.invoke(conv) }
                        )
                    }

                    item {
                        Spacer(
                            modifier = Modifier
                                .height(118.dp)
                                .navigationBarsPadding()
                        )
                    }
                }
            }
        }
    }

    // Long-press Thread Action Sheet
    val targetConv = actionConversation
    if (targetConv != null) {
        val isPinned = targetConv.pinnedBy.contains(currentUserId)
        val isArchived = targetConv.archivedBy.contains(currentUserId)
        val isMuted = targetConv.mutedBy.contains(currentUserId)
        val hasUnread = (targetConv.unreadCounts[currentUserId] ?: 0) > 0
        val otherUid = targetConv.participantIds.firstOrNull { it != currentUserId }.orEmpty()

        ModalBottomSheet(
            onDismissRequest = { actionConversation = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DarkGlassCard,
            dragHandle = null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = targetConv.participantName.ifBlank { "Conversation" },
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = PureWhite
                )
                if (targetConv.relatedPostTitle.isNotBlank()) {
                    Text(
                        text = targetConv.relatedPostTitle,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 12.sp,
                        color = CobaltGlow
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))

                ThreadActionRow(
                    icon = Icons.Default.PushPin,
                    label = if (isPinned) "Unpin chat" else "Pin to top",
                    tint = CobaltGlow,
                    testTag = "thread_action_pin",
                    onClick = {
                        onTogglePin?.invoke(targetConv)
                        actionConversation = null
                    }
                )
                ThreadActionRow(
                    icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    label = if (isMuted) "Unmute notifications" else "Mute notifications",
                    tint = AmberLight,
                    testTag = "thread_action_mute",
                    onClick = {
                        onToggleMute?.invoke(targetConv)
                        actionConversation = null
                    }
                )
                ThreadActionRow(
                    icon = if (hasUnread) Icons.Default.MarkChatRead else Icons.Default.MarkChatUnread,
                    label = if (hasUnread) "Open & mark read" else "Mark as unread",
                    tint = EmeraldLight,
                    testTag = "thread_action_unread",
                    onClick = {
                        if (hasUnread) {
                            onSelectConversation(targetConv)
                        } else {
                            onMarkUnread?.invoke(targetConv)
                        }
                        actionConversation = null
                    }
                )
                ThreadActionRow(
                    icon = if (isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                    label = if (isArchived) "Unarchive chat" else "Archive chat",
                    tint = ObsidianInk,
                    testTag = "thread_action_archive",
                    onClick = {
                        onToggleArchive?.invoke(targetConv)
                        actionConversation = null
                    }
                )
                if (otherUid.isNotBlank() && onBlockUser != null) {
                    ThreadActionRow(
                        icon = Icons.Default.Block,
                        label = "Block neighbor",
                        tint = FieryCoralGlow,
                        testTag = "thread_action_block",
                        onClick = {
                            onBlockUser(otherUid)
                            actionConversation = null
                        }
                    )
                }
                if (otherUid.isNotBlank() && onReportUser != null) {
                    ThreadActionRow(
                        icon = Icons.Default.Flag,
                        label = "Report neighbor",
                        tint = FieryCoralGlow,
                        testTag = "thread_action_report",
                        onClick = {
                            reportTarget = otherUid to targetConv.participantName
                            actionConversation = null
                        }
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    val pendingReport = reportTarget
    if (pendingReport != null) {
        ReportNeighborDialog(
            targetName = pendingReport.second.ifBlank { "Neighbor" },
            onDismiss = { reportTarget = null },
            onSubmit = { reason, notes, alsoBlock ->
                onReportUser?.invoke(pendingReport.first, pendingReport.second, reason, notes)
                if (alsoBlock) {
                    onBlockUser?.invoke(pendingReport.first)
                }
                reportTarget = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationItemCard(
    conversation: Conversation,
    isOnline: Boolean = false,
    isOtherTyping: Boolean = false,
    isPinned: Boolean = false,
    isMuted: Boolean = false,
    unreadCount: Int = 0,
    showOutgoingTicks: Boolean = false,
    isReadByOther: Boolean = false,
    isPendingIncoming: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onAcceptRequest: (() -> Unit)? = null,
    onDeclineRequest: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("conversation_item_${conversation.id}"),
        shape = RoundedCornerShape(22.dp),
        color = if (unreadCount > 0 || isPinned) ElevatedGlassSurface.copy(alpha = 0.88f) else DarkGlassCard,
        border = BorderStroke(
            1.dp,
            when {
                isPendingIncoming -> FieryCoral.copy(alpha = 0.45f)
                unreadCount > 0 -> ElectricCobalt.copy(alpha = 0.55f)
                isPinned -> CobaltGlow.copy(alpha = 0.35f)
                else -> HairlineGlassBorder
            }
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(50.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(CobaltHeroGradient)
                            .border(1.dp, PureWhite.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initialsForName(conversation.participantName),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PureWhite
                        )
                    }
                    if (isOnline) {
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(EmeraldMint)
                                .border(2.dp, DarkGlassCard, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = conversation.participantName.ifBlank { "Neighbor" },
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isMuted) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeOff,
                                    contentDescription = "Muted",
                                    tint = SubtleSlate,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            if (isPinned) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = "Pinned",
                                    tint = CobaltGlow,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatRelativeThreadTime(conversation.lastMessageTime),
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = if (unreadCount > 0) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp,
                            color = if (unreadCount > 0) CobaltGlow else SubtleSlate
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (conversation.relatedPostTitle.isNotBlank()) {
                            Text(
                                text = conversation.relatedPostTitle,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = CobaltGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        if (conversation.distanceBand.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = SubtleSlate,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = conversation.distanceBand,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontSize = 10.sp,
                                    color = SubtleSlate,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (isOtherTyping) {
                                Text(
                                    text = "typing...",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 13.sp,
                                    color = EmeraldLight
                                )
                            } else {
                                if (showOutgoingTicks) {
                                    Icon(
                                        imageVector = if (isReadByOther) Icons.Default.DoneAll else Icons.Default.Check,
                                        contentDescription = if (isReadByOther) "Read" else "Sent",
                                        tint = if (isReadByOther) CobaltGlow else SubtleSlate,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                when (conversation.lastMessageType) {
                                    "PHOTO" -> {
                                        Icon(
                                            imageVector = Icons.Default.Photo,
                                            contentDescription = null,
                                            tint = MutedSlate,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    "VOICE" -> {
                                        Icon(
                                            imageVector = Icons.Default.Mic,
                                            contentDescription = null,
                                            tint = MutedSlate,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                }
                                Text(
                                    text = conversation.lastMessage.ifBlank { "No messages yet" },
                                    fontFamily = PlusJakartaFontFamily,
                                    fontStyle = if (conversation.lastMessageType == "UNSENT") FontStyle.Italic else FontStyle.Normal,
                                    fontWeight = if (unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = if (unreadCount > 0) ObsidianInk else MutedSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (unreadCount > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isMuted) SubtleSlate else ElectricCobalt)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
            }

            // Inline Request Actions for incoming pending threads
            if (isPendingIncoming && (onAcceptRequest != null || onDeclineRequest != null)) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = EmeraldSoft,
                        border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable { onAcceptRequest?.invoke() }
                            .testTag("accept_request_${conversation.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Accept",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = EmeraldLight
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = FieryCoralSoft,
                        border = BorderStroke(1.dp, FieryCoral.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable { onDeclineRequest?.invoke() }
                            .testTag("decline_request_${conversation.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Decline",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = FieryCoralGlow
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreadActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ElevatedGlassSurface,
        border = BorderStroke(1.dp, HairlineGlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = if (tint == FieryCoralGlow) FieryCoralGlow else ObsidianInk
            )
        }
    }
}

internal fun initialsForName(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "NG"
        parts.size == 1 -> parts.first().take(2).uppercase(Locale.ROOT)
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase(Locale.ROOT)
    }
}

private fun formatRelativeThreadTime(timestampMs: Long): String {
    if (timestampMs <= 0L) return ""
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestampMs }
    val diffMs = (now.timeInMillis - timestampMs).coerceAtLeast(0L)
    val diffMin = diffMs / 60_000L
    return when {
        diffMin < 1 -> "Now"
        diffMin < 60 -> "${diffMin}m"
        now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR) ->
            SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestampMs))
        diffMs < 7 * 86_400_000L ->
            SimpleDateFormat("EEE", Locale.getDefault()).format(Date(timestampMs))
        else ->
            SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestampMs))
    }
}
