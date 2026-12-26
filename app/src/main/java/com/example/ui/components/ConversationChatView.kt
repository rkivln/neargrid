package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.ChatMessage
import com.example.data.model.Conversation
import com.example.data.model.UserProfile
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
import com.example.ui.theme.EmeraldSoft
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
import com.example.util.VoiceNoteManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val QUICK_REACTIONS = listOf("❤️", "👍", "😂", "😮", "😢", "🙏")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationChatView(
    conversation: Conversation,
    messages: List<ChatMessage>,
    onSendMessage: (text: String, isMeetingPoint: Boolean, meetingPoint: String?, replyTo: ChatMessage?) -> Unit,
    onEditMessage: ((messageId: String, newText: String, isLatest: Boolean) -> Unit)? = null,
    onUnsendMessage: ((messageId: String, isLatest: Boolean) -> Unit)? = null,
    onDeleteMessage: ((messageId: String) -> Unit)? = null,
    onToggleReaction: ((message: ChatMessage, emoji: String) -> Unit)? = null,
    onToggleStar: ((message: ChatMessage) -> Unit)? = null,
    onForwardMessage: ((message: ChatMessage, targetConversation: Conversation) -> Unit)? = null,
    onSendPhoto: ((uriString: String, caption: String, replyTo: ChatMessage?) -> Unit)? = null,
    onSendVoiceNote: ((filePath: String, durationSec: Int, audioBase64: String?, waveform: List<Int>, replyTo: ChatMessage?) -> Unit)? = null,
    onTypingChanged: ((isTyping: Boolean) -> Unit)? = null,
    onMarkRead: ((messages: List<ChatMessage>) -> Unit)? = null,
    onTogglePin: (() -> Unit)? = null,
    onToggleMute: (() -> Unit)? = null,
    onToggleArchive: (() -> Unit)? = null,
    onAcceptRequest: (() -> Unit)? = null,
    onDeclineRequest: (() -> Unit)? = null,
    onChangeWallpaper: ((String?) -> Unit)? = null,
    onBlockOrUnblock: ((targetUid: String) -> Unit)? = null,
    onReportUser: ((targetUid: String, targetName: String, reason: String, notes: String) -> Unit)? = null,
    allConversations: List<Conversation> = emptyList(),
    currentUserId: String = "",
    otherUserProfile: UserProfile? = null,
    blockedUserIds: List<String> = emptyList(),
    readReceiptsEnabled: Boolean = true,
    defaultWallpaperId: String = "OBSIDIAN_MESH",
    bubbleThemeId: String = "ELECTRIC_COBALT",
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showAttachments by remember { mutableStateOf(false) }
    var showLocationSheet by remember { mutableStateOf(false) }
    var showThreadInfo by remember { mutableStateOf(false) }
    var threadInfoOpenStarred by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var activeMessageForAction by remember { mutableStateOf<ChatMessage?>(null) }
    var replyingTo by remember { mutableStateOf<ChatMessage?>(null) }
    var editingMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var messageToUnsend by remember { mutableStateOf<ChatMessage?>(null) }
    var forwardingMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var viewingPhotoMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var highlightedMessageId by remember { mutableStateOf<String?>(null) }
    var micPermissionNotice by remember { mutableStateOf<String?>(null) }

    // Voice note recorder & playback state
    val voiceManager = remember(context) { VoiceNoteManager(context) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    val liveLevels = remember { mutableStateListOf<Int>() }
    var playingMessageId by remember { mutableStateOf<String?>(null) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        onDispose {
            onTypingChanged?.invoke(false)
            voiceManager.release()
        }
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSendPhoto?.invoke(uri.toString(), "", replyingTo)
            replyingTo = null
            showAttachments = false
        }
    }

    val beginRecording = {
        micPermissionNotice = null
        val result = voiceManager.startRecording()
        if (result.isSuccess) {
            isRecording = true
            recordingSeconds = 0
            liveLevels.clear()
            showAttachments = false
        } else {
            micPermissionNotice = "Microphone unavailable on this device."
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            beginRecording()
        } else {
            micPermissionNotice = "Allow microphone access to record voice notes."
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            var tick = 0
            while (isRecording) {
                liveLevels.add(voiceManager.sampleAmplitude())
                if (liveLevels.size > 26) liveLevels.removeAt(0)
                delay(200L)
                tick += 200
                if (tick % 1000 == 0) {
                    recordingSeconds = (tick / 1000).coerceAtMost(60)
                    if (recordingSeconds >= 60) {
                        val note = voiceManager.stopRecording()
                        isRecording = false
                        if (note != null) {
                            onSendVoiceNote?.invoke(note.filePath, note.durationSec, note.audioBase64, note.waveform, replyingTo)
                            replyingTo = null
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(playingMessageId) {
        while (playingMessageId != null && voiceManager.isPlaying()) {
            playbackProgress = voiceManager.currentPlaybackProgress()
            delay(120L)
        }
    }

    // Typing heartbeat
    LaunchedEffect(inputText) {
        if (editingMessage != null) return@LaunchedEffect
        if (inputText.isNotBlank()) {
            onTypingChanged?.invoke(true)
            delay(3500L)
            onTypingChanged?.invoke(false)
        } else {
            onTypingChanged?.invoke(false)
        }
    }

    // Clear highlight pulse
    LaunchedEffect(highlightedMessageId) {
        if (highlightedMessageId != null) {
            delay(1400L)
            highlightedMessageId = null
        }
    }

    // Auto-scroll and mark incoming read
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
            onMarkRead?.invoke(messages)
        }
    }

    BackHandler {
        when {
            searchExpanded -> {
                searchExpanded = false
                searchQuery = ""
            }
            showAttachments -> showAttachments = false
            replyingTo != null -> replyingTo = null
            editingMessage != null -> {
                editingMessage = null
                inputText = ""
            }
            else -> onBack()
        }
    }

    val otherUid = remember(conversation.participantIds, currentUserId) {
        conversation.participantIds.firstOrNull { it != currentUserId }
    }
    val isBlocked = otherUid != null && blockedUserIds.contains(otherUid)
    val isIncomingRequest = conversation.requestStatus == "PENDING" && conversation.requestedBy != currentUserId
    val otherTypingTs = otherUid?.let { conversation.typingAtBy[it] ?: 0L } ?: 0L
    val isOtherTyping = otherTypingTs > 0L && (System.currentTimeMillis() - otherTypingTs) < 8_000L

    val activeWallpaper = conversation.wallpaperOverride ?: defaultWallpaperId
    val bubbleTheme = remember(bubbleThemeId) { resolveBubbleThemePreset(bubbleThemeId) }

    val subtitleText = remember(isOtherTyping, otherUserProfile, conversation.distanceBand) {
        when {
            isOtherTyping -> "typing..."
            otherUserProfile != null && otherUserProfile.showLastSeen && !otherUserProfile.hideOnlineStatus -> {
                if (otherUserProfile.isOnline) "Online"
                else if (otherUserProfile.lastActiveAt > 0L) "Last seen ${formatLastSeen(otherUserProfile.lastActiveAt)}"
                else conversation.distanceBand
            }
            else -> conversation.distanceBand.ifBlank { "Encrypted thread" }
        }
    }
    val showOnlineDot = otherUserProfile != null &&
        otherUserProfile.isOnline &&
        otherUserProfile.showLastSeen &&
        !otherUserProfile.hideOnlineStatus

    val filteredMessages = remember(messages, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) messages
        else messages.filter {
            !it.isUnsent && (
                it.text.contains(q, ignoreCase = true) ||
                    (it.locationLabel?.contains(q, ignoreCase = true) == true)
                )
        }
    }

    val latestMessageId = messages.lastOrNull()?.id

    ChatWallpaperBackground(wallpaperId = activeWallpaper) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianCanvas.copy(alpha = 0.78f))
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassBackButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chat_back_button")
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    threadInfoOpenStarred = false
                                    showThreadInfo = true
                                }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("chat_header_info_trigger")
                        ) {
                            Box(modifier = Modifier.size(40.dp)) {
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
                                        fontSize = 13.sp,
                                        color = PureWhite
                                    )
                                }
                                if (showOnlineDot) {
                                    Box(
                                        modifier = Modifier
                                            .size(11.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(EmeraldMint)
                                            .border(2.dp, ObsidianCanvas, CircleShape)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = conversation.participantName.ifBlank { "Neighbor" },
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = subtitleText,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontStyle = if (isOtherTyping) FontStyle.Italic else FontStyle.Normal,
                                    fontWeight = if (isOtherTyping || subtitleText == "Online") FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 11.sp,
                                    color = if (isOtherTyping || subtitleText == "Online") EmeraldLight else MutedSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                searchExpanded = !searchExpanded
                                if (!searchExpanded) searchQuery = ""
                            },
                            modifier = Modifier.testTag("chat_search_toggle")
                        ) {
                            Icon(
                                imageVector = if (searchExpanded) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "Search in chat",
                                tint = if (searchExpanded) CobaltGlow else PureWhite,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                threadInfoOpenStarred = true
                                showThreadInfo = true
                            },
                            modifier = Modifier.testTag("chat_starred_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Starred messages",
                                tint = AmberLight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                threadInfoOpenStarred = false
                                showThreadInfo = true
                            },
                            modifier = Modifier.testTag("chat_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Thread info",
                                tint = PureWhite,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = searchExpanded) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Search in conversation...",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontSize = 13.sp,
                                    color = MutedSlate
                                )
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
                                .testTag("chat_search_input")
                        )
                    }

                    // Incoming Message Request Banner
                    if (isIncomingRequest) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = DarkGlassCard.copy(alpha = 0.95f),
                            border = BorderStroke(1.dp, FieryCoral.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Message Request from ${conversation.participantName}",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Accept to reply, or decline/block if you don't recognize this neighbor.",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontSize = 12.sp,
                                    color = MutedSlate
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = EmeraldSoft,
                                        border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(CircleShape)
                                            .clickable { onAcceptRequest?.invoke() }
                                            .testTag("chat_accept_request_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("Accept", color = EmeraldLight, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = PlusJakartaFontFamily)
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
                                            .testTag("chat_decline_request_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("Decline", color = FieryCoralGlow, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = PlusJakartaFontFamily)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    ObsidianCanvas.copy(alpha = 0.90f),
                                    ObsidianCanvas
                                )
                            )
                        )
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    if (isBlocked && otherUid != null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = FieryCoralSoft,
                            border = BorderStroke(1.dp, FieryCoral.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Block, contentDescription = null, tint = FieryCoralGlow, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "You blocked this neighbor",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontSize = 13.sp,
                                        color = FieryCoralGlow
                                    )
                                }
                                TextButton(
                                    onClick = { onBlockOrUnblock?.invoke(otherUid) },
                                    modifier = Modifier.testTag("chat_unblock_button")
                                ) {
                                    Text("Unblock", color = PureWhite, fontWeight = FontWeight.Bold, fontFamily = PlusJakartaFontFamily)
                                }
                            }
                        }
                    } else {
                        // Mic permission denied / error banner
                        AnimatedVisibility(visible = micPermissionNotice != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = FieryCoralSoft,
                                border = BorderStroke(1.dp, FieryCoral.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = micPermissionNotice.orEmpty(),
                                        fontFamily = PlusJakartaFontFamily,
                                        fontSize = 12.sp,
                                        color = FieryCoralGlow,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { micPermissionNotice = null }) {
                                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = FieryCoralGlow, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        // Expandable Attachment Tray
                        AnimatedVisibility(visible = showAttachments) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AttachmentChip(
                                    icon = Icons.Default.Photo,
                                    label = "Photo",
                                    tint = CobaltGlow,
                                    testTag = "attach_photo_button",
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                AttachmentChip(
                                    icon = Icons.Default.Place,
                                    label = "Location",
                                    tint = EmeraldLight,
                                    testTag = "attach_location_button",
                                    onClick = {
                                        showAttachments = false
                                        showLocationSheet = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                AttachmentChip(
                                    icon = Icons.Default.Mic,
                                    label = "Voice",
                                    tint = AmberLight,
                                    testTag = "attach_voice_button",
                                    onClick = {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) beginRecording()
                                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Reply / Edit preview bar
                        val activeReply = replyingTo
                        val activeEdit = editingMessage
                        AnimatedVisibility(
                            visible = activeReply != null || activeEdit != null,
                            enter = expandVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium)) + fadeIn(),
                            exit = shrinkVertically(tween(150)) + fadeOut(tween(120))
                        ) {
                            val accentBarColor = if (activeEdit != null) AmberLight else bubbleTheme.glow
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ElevatedGlassSurface,
                                border = BorderStroke(1.dp, accentBarColor.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                                    .testTag("composer_context_bar")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(30.dp)
                                            .clip(CircleShape)
                                            .background(accentBarColor)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (activeEdit != null) "Editing message" else "Replying to ${activeReply?.senderName}",
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (activeEdit != null) AmberLight else bubbleTheme.glow
                                        )
                                        Text(
                                            text = activeEdit?.text ?: activeReply?.let {
                                                when (it.messageType) {
                                                    "PHOTO" -> "Photo"
                                                    "VOICE" -> "Voice note (${it.audioDurationSec}s)"
                                                    "LOCATION" -> it.locationLabel ?: "Location pin"
                                                    else -> it.text
                                                }
                                            }.orEmpty(),
                                            fontFamily = PlusJakartaFontFamily,
                                            fontSize = 12.sp,
                                            color = MutedSlate,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            replyingTo = null
                                            if (editingMessage != null) {
                                                editingMessage = null
                                                inputText = ""
                                            }
                                        },
                                        modifier = Modifier.testTag("cancel_composer_context_button")
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Cancel", tint = MutedSlate, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        // Voice Recording Bar OR Normal Composer Row
                        if (isRecording) {
                            Surface(
                                shape = CircleShape,
                                color = DarkGlassCard,
                                border = BorderStroke(1.dp, FieryCoral.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            voiceManager.cancelRecording()
                                            isRecording = false
                                        },
                                        modifier = Modifier.testTag("cancel_voice_recording_button")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Cancel recording", tint = FieryCoralGlow)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(FieryCoral)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = String.format(Locale.getDefault(), "%d:%02d", recordingSeconds / 60, recordingSeconds % 60),
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = PureWhite
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(24.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        liveLevels.forEach { level ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(((level / 100f) * 22f).dp.coerceAtLeast(4.dp))
                                                    .clip(CircleShape)
                                                    .background(FieryCoralGlow)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = {
                                            val note = voiceManager.stopRecording()
                                            isRecording = false
                                            if (note != null) {
                                                onSendVoiceNote?.invoke(note.filePath, note.durationSec, note.audioBase64, note.waveform, replyingTo)
                                                replyingTo = null
                                            }
                                        },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(bubbleTheme.primary)
                                            .testTag("send_voice_recording_button")
                                    ) {
                                        Icon(Icons.Default.Stop, contentDescription = "Stop and send", tint = PureWhite)
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(
                                    onClick = { showAttachments = !showAttachments },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (showAttachments) CobaltSoft else DarkGlassCard)
                                        .border(1.dp, HairlineGlassBorder, CircleShape)
                                        .testTag("chat_attach_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (showAttachments) Icons.Default.Close else Icons.Default.Add,
                                        contentDescription = "Attachments",
                                        tint = if (showAttachments) CobaltGlow else PureWhite,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                OutlinedTextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    placeholder = {
                                        Text(
                                            text = if (editingMessage != null) "Update message..." else "Message",
                                            color = MutedSlate,
                                            fontFamily = PlusJakartaFontFamily,
                                            fontSize = 14.sp
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("chat_message_input"),
                                    shape = CircleShape,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = bubbleTheme.primary,
                                        unfocusedBorderColor = HairlineGlassBorder,
                                        focusedTextColor = PureWhite,
                                        unfocusedTextColor = ObsidianInk,
                                        focusedContainerColor = DarkGlassCard,
                                        unfocusedContainerColor = DarkGlassCard
                                    ),
                                    singleLine = true
                                )

                                val showSendButton = inputText.isNotBlank() || editingMessage != null
                                AnimatedContent(
                                    targetState = showSendButton,
                                    transitionSpec = {
                                        (scaleIn(spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium)) + fadeIn(tween(120))) togetherWith
                                            (scaleOut(tween(100)) + fadeOut(tween(90)))
                                    },
                                    label = "composer_action_swap"
                                ) { isSend ->
                                    if (isSend) {
                                        CircularOutlineIconButton(
                                            icon = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Send",
                                            onClick = {
                                                val trimmed = inputText.trim()
                                                if (trimmed.isNotEmpty()) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    val targetEdit = editingMessage
                                                    if (targetEdit != null) {
                                                        onEditMessage?.invoke(
                                                            targetEdit.id,
                                                            trimmed,
                                                            targetEdit.id == latestMessageId
                                                        )
                                                        editingMessage = null
                                                    } else {
                                                        onSendMessage(trimmed, false, null, replyingTo)
                                                        replyingTo = null
                                                    }
                                                    inputText = ""
                                                    onTypingChanged?.invoke(false)
                                                }
                                            },
                                            size = 48.dp,
                                            containerColor = bubbleTheme.primary,
                                            borderColor = bubbleTheme.glow.copy(alpha = 0.65f),
                                            iconTint = PureWhite,
                                            modifier = Modifier.testTag("chat_send_button")
                                        )
                                    } else {
                                        CircularOutlineIconButton(
                                            icon = Icons.Default.Mic,
                                            contentDescription = "Record voice note",
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                val granted = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (granted) beginRecording()
                                                else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            },
                                            size = 48.dp,
                                            containerColor = DarkGlassCard,
                                            borderColor = HairlineGlassBorder,
                                            iconTint = CobaltGlow,
                                            modifier = Modifier.testTag("chat_mic_button")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = DarkGlassCard.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, HairlineGlassBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Encrypted thread • ${conversation.relatedPostTitle.ifBlank { conversation.distanceBand }}. Exact home coordinates stay private.",
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 11.sp,
                                color = MutedSlate,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                itemsIndexed(filteredMessages, key = { _, msg -> msg.id }) { index, msg ->
                    val prevMsg = filteredMessages.getOrNull(index - 1)
                    val showDateHeader = prevMsg == null || !isSameDay(prevMsg.timestamp, msg.timestamp)
                    if (showDateHeader) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = DarkGlassCard.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, HairlineGlassBorder)
                            ) {
                                Text(
                                    text = formatDayLabel(msg.timestamp),
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = MutedSlate,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    ChatMessageBubble(
                        message = msg,
                        currentUserId = currentUserId,
                        otherParticipantId = otherUid,
                        bubbleTheme = bubbleTheme,
                        readReceiptsEnabled = readReceiptsEnabled,
                        isHighlighted = highlightedMessageId == msg.id,
                        isPlayingVoice = playingMessageId == msg.id,
                        voiceProgress = if (playingMessageId == msg.id) playbackProgress else 0f,
                        onToggleVoicePlayback = {
                            if (playingMessageId == msg.id) {
                                voiceManager.stopPlayback()
                                playingMessageId = null
                                playbackProgress = 0f
                            } else {
                                val res = voiceManager.playVoiceNote(
                                    messageId = msg.id,
                                    localUri = msg.mediaUri,
                                    audioBase64 = msg.audioBase64,
                                    onProgress = { playbackProgress = it },
                                    onComplete = {
                                        playingMessageId = null
                                        playbackProgress = 0f
                                    }
                                )
                                if (res.isSuccess) {
                                    playingMessageId = msg.id
                                    playbackProgress = 0f
                                }
                            }
                        },
                        onDoubleTapHeart = { onToggleReaction?.invoke(msg, "❤️") },
                        onLongPress = { activeMessageForAction = msg },
                        onTapReaction = { emoji -> onToggleReaction?.invoke(msg, emoji) },
                        onTapReplyQuote = { targetId ->
                            val targetIdx = filteredMessages.indexOfFirst { it.id == targetId }
                            if (targetIdx >= 0) {
                                highlightedMessageId = targetId
                                scope.launch { listState.animateScrollToItem(targetIdx + 1) }
                            }
                        },
                        onTapPhoto = { viewingPhotoMessage = msg },
                        onSwipeToReply = {
                            editingMessage = null
                            replyingTo = msg
                        }
                    )
                }

                // Live animated pulsing typing indicator bubble
                if (isOtherTyping) {
                    item(key = "typing_indicator") {
                        val infiniteTransition = rememberInfiniteTransition(label = "typing_dots")
                        val phase by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 3f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 900, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "typing_phase"
                        )
                        Surface(
                            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 6.dp),
                            color = ElevatedGlassSurface.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, HairlineGlassBorder),
                            modifier = Modifier.testTag("chat_typing_indicator")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                repeat(3) { dotIndex ->
                                    val distance = kotlin.math.abs(phase - dotIndex).coerceAtMost(1f)
                                    val pulse = 1f - distance
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .graphicsLayer {
                                                alpha = 0.35f + 0.65f * pulse
                                                translationY = -3.dp.toPx() * pulse
                                            }
                                            .clip(CircleShape)
                                            .background(EmeraldLight)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${conversation.participantName.substringBefore(" ")} is typing",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 12.sp,
                                    color = EmeraldLight
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Long-press Reaction Bar & Message Actions Sheet
    val actionMsg = activeMessageForAction
    if (actionMsg != null) {
        val isMe = actionMsg.isFromCurrentUser
        val isStarred = actionMsg.starredBy.contains(currentUserId)
        ModalBottomSheet(
            onDismissRequest = { activeMessageForAction = null },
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
                // Quick Emoji Reaction Bar
                Surface(
                    shape = CircleShape,
                    color = ElevatedGlassSurface,
                    border = BorderStroke(1.dp, HairlineGlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QUICK_REACTIONS.forEach { emoji ->
                            val isSelected = actionMsg.reactions[currentUserId] == emoji
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) CobaltSoft else Color.Transparent)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleReaction?.invoke(actionMsg, emoji)
                                        activeMessageForAction = null
                                    }
                                    .testTag("reaction_picker_$emoji")
                            ) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }

                SheetActionItem(
                    icon = Icons.AutoMirrored.Filled.Reply,
                    label = "Reply",
                    tint = CobaltGlow,
                    testTag = "chat_action_reply",
                    onClick = {
                        replyingTo = actionMsg
                        editingMessage = null
                        activeMessageForAction = null
                    }
                )
                SheetActionItem(
                    icon = if (isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                    label = if (isStarred) "Unstar message" else "Star message",
                    tint = AmberLight,
                    testTag = "chat_action_star",
                    onClick = {
                        onToggleStar?.invoke(actionMsg)
                        activeMessageForAction = null
                    }
                )
                SheetActionItem(
                    icon = Icons.AutoMirrored.Filled.Forward,
                    label = "Forward",
                    tint = EmeraldLight,
                    testTag = "chat_action_forward",
                    onClick = {
                        forwardingMessage = actionMsg
                        activeMessageForAction = null
                    }
                )
                SheetActionItem(
                    icon = Icons.Default.ContentCopy,
                    label = "Copy text",
                    tint = ObsidianInk,
                    testTag = "chat_action_copy",
                    onClick = {
                        clipboardManager.setText(AnnotatedString(actionMsg.text))
                        activeMessageForAction = null
                    }
                )
                if (isMe && actionMsg.messageType == "TEXT") {
                    SheetActionItem(
                        icon = Icons.Default.Edit,
                        label = "Edit message",
                        tint = CobaltGlow,
                        testTag = "chat_action_edit",
                        onClick = {
                            editingMessage = actionMsg
                            replyingTo = null
                            inputText = actionMsg.text
                            activeMessageForAction = null
                        }
                    )
                }
                if (isMe) {
                    SheetActionItem(
                        icon = Icons.Default.Delete,
                        label = "Unsend for everyone",
                        tint = FieryCoralGlow,
                        testTag = "chat_action_unsend",
                        onClick = {
                            messageToUnsend = actionMsg
                            activeMessageForAction = null
                        }
                    )
                }
            }
        }
    }

    // Confirm Unsend Dialog
    val pendingUnsend = messageToUnsend
    if (pendingUnsend != null) {
        AlertDialog(
            onDismissRequest = { messageToUnsend = null },
            containerColor = DarkGlassCard,
            shape = RoundedCornerShape(26.dp),
            title = {
                Text("Unsend Message?", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PureWhite)
            },
            text = {
                Text(
                    text = "This removes the message content for both participants and leaves a quiet notice in the thread.",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 13.sp,
                    color = MutedSlate
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = pendingUnsend.id
                        messageToUnsend = null
                        if (onUnsendMessage != null) {
                            onUnsendMessage(id, id == latestMessageId)
                        } else {
                            onDeleteMessage?.invoke(id)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FieryCoral),
                    shape = CircleShape,
                    modifier = Modifier.testTag("confirm_unsend_button")
                ) {
                    Text("Unsend", color = PureWhite, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToUnsend = null }) {
                    Text("Cancel", color = MutedSlate, fontFamily = PlusJakartaFontFamily)
                }
            }
        )
    }

    val pendingForward = forwardingMessage
    if (pendingForward != null) {
        ForwardMessageSheet(
            conversations = allConversations,
            currentConversationId = conversation.id,
            currentUserId = currentUserId,
            blockedUserIds = blockedUserIds,
            onSelectTarget = { target ->
                onForwardMessage?.invoke(pendingForward, target)
                forwardingMessage = null
            },
            onDismiss = { forwardingMessage = null }
        )
    }

    if (showLocationSheet) {
        LocationPinPickerSheet(
            distanceBand = conversation.distanceBand.ifBlank { "nearby" },
            onShareLocation = { label, band ->
                onSendMessage(label, true, label, replyingTo)
                replyingTo = null
                showLocationSheet = false
            },
            onDismiss = { showLocationSheet = false }
        )
    }

    if (showThreadInfo) {
        ThreadInfoSheet(
            conversation = conversation,
            messages = messages,
            currentUserId = currentUserId,
            activeWallpaperId = activeWallpaper,
            isBlocked = isBlocked,
            initialShowStarredOnly = threadInfoOpenStarred,
            onTogglePin = { onTogglePin?.invoke() },
            onToggleMute = { onToggleMute?.invoke() },
            onToggleArchive = { onToggleArchive?.invoke() },
            onChangeWallpaper = { onChangeWallpaper?.invoke(it) },
            onJumpToMessage = { targetId ->
                val idx = filteredMessages.indexOfFirst { it.id == targetId }
                if (idx >= 0) {
                    highlightedMessageId = targetId
                    scope.launch { listState.animateScrollToItem(idx + 1) }
                }
            },
            onOpenPhoto = { viewingPhotoMessage = it },
            onBlockOrUnblock = {
                if (otherUid != null) onBlockOrUnblock?.invoke(otherUid)
                showThreadInfo = false
            },
            onReport = {
                showThreadInfo = false
                showReportDialog = true
            },
            onDismiss = { showThreadInfo = false }
        )
    }

    if (showReportDialog && otherUid != null) {
        ReportNeighborDialog(
            targetName = conversation.participantName.ifBlank { "Neighbor" },
            onDismiss = { showReportDialog = false },
            onSubmit = { reason, notes, alsoBlock ->
                onReportUser?.invoke(otherUid, conversation.participantName, reason, notes)
                if (alsoBlock && !isBlocked) {
                    onBlockOrUnblock?.invoke(otherUid)
                }
                showReportDialog = false
            }
        )
    }

    val photoMsg = viewingPhotoMessage
    if (photoMsg != null) {
        FullScreenPhotoViewerDialog(
            message = photoMsg,
            onDismiss = { viewingPhotoMessage = null }
        )
    }
}

@Composable
private fun AttachmentChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkGlassCard,
        border = BorderStroke(1.dp, HairlineGlassBorder),
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ObsidianInk
            )
        }
    }
}

@Composable
private fun SheetActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
            .height(50.dp)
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
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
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

private fun isSameDay(a: Long, b: Long): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = a }
    val c2 = Calendar.getInstance().apply { timeInMillis = b }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
        c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}

private fun formatDayLabel(timestamp: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestamp }
    return when {
        isSameDay(now.timeInMillis, timestamp) -> "Today"
        now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR) == 1 -> "Yesterday"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}

private fun formatLastSeen(lastActiveAt: Long): String {
    val diffMin = ((System.currentTimeMillis() - lastActiveAt) / 60_000L).coerceAtLeast(1L)
    return when {
        diffMin < 60 -> "${diffMin}m ago"
        diffMin < 1440 -> "${diffMin / 60}h ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(lastActiveAt))
    }
}
