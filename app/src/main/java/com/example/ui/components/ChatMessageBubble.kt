package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.ui.theme.AmberLight
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.ElevatedGlassSurface
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.HairlineGlassBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.theme.SubtleSlate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatMessageBubble(
    message: ChatMessage,
    currentUserId: String,
    otherParticipantId: String?,
    bubbleTheme: ChatBubbleThemePreset,
    readReceiptsEnabled: Boolean,
    isHighlighted: Boolean,
    isPlayingVoice: Boolean,
    voiceProgress: Float,
    onToggleVoicePlayback: () -> Unit,
    onDoubleTapHeart: () -> Unit,
    onLongPress: () -> Unit,
    onTapReaction: (emoji: String) -> Unit,
    onTapReplyQuote: (messageId: String) -> Unit,
    onTapPhoto: () -> Unit,
    modifier: Modifier = Modifier,
    onSwipeToReply: () -> Unit = {}
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val currentOnSwipeToReply by rememberUpdatedState(onSwipeToReply)

    val isMe = message.isFromCurrentUser
    val isStarred = message.starredBy.contains(currentUserId)
    val isReadByOther = isMe && otherParticipantId != null && message.readBy.contains(otherParticipantId)
    var showHeartBurst by remember { mutableStateOf(false) }

    val swipeOffsetPx = remember(message.id) { Animatable(0f) }
    val triggerThresholdPx = with(density) { 52.dp.toPx() }
    val maxDragPx = with(density) { 78.dp.toPx() }
    val swipeProgress = (swipeOffsetPx.value / triggerThresholdPx).coerceIn(0f, 1f)
    val swipeArmed = swipeProgress >= 1f

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(650L)
            showHeartBurst = false
        }
    }

    val highlightBorder by animateColorAsState(
        targetValue = if (isHighlighted) AmberLight else if (isMe) Color.Transparent else HairlineGlassBorder,
        label = "reply_highlight"
    )

    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isMe) 20.dp else 6.dp,
        bottomEnd = if (isMe) 6.dp else 20.dp
    )

    val groupedReactions = remember(message.reactions) {
        message.reactions.values
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .toList()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (!message.isUnsent) {
                    Modifier.pointerInput(message.id, triggerThresholdPx) {
                        var crossedThreshold = false
                        detectHorizontalDragGestures(
                            onDragStart = { crossedThreshold = false },
                            onDragEnd = {
                                if (swipeOffsetPx.value >= triggerThresholdPx) {
                                    currentOnSwipeToReply()
                                }
                                crossedThreshold = false
                                scope.launch {
                                    swipeOffsetPx.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.72f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onDragCancel = {
                                crossedThreshold = false
                                scope.launch {
                                    swipeOffsetPx.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.78f,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                if (dragAmount > 0f || swipeOffsetPx.value > 0f) {
                                    change.consume()
                                    val damping = if (swipeOffsetPx.value >= triggerThresholdPx) 0.42f else 0.85f
                                    val next = (swipeOffsetPx.value + dragAmount * damping).coerceIn(0f, maxDragPx)
                                    scope.launch { swipeOffsetPx.snapTo(next) }
                                    if (next >= triggerThresholdPx && !crossedThreshold) {
                                        crossedThreshold = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    } else if (next < triggerThresholdPx * 0.85f) {
                                        crossedThreshold = false
                                    }
                                }
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
    ) {
        // Swipe-to-reply revealed icon behind bubble
        if (!message.isUnsent && swipeOffsetPx.value > 1f) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp)
                    .graphicsLayer {
                        alpha = swipeProgress
                        val s = 0.55f + 0.45f * swipeProgress + if (swipeArmed) 0.08f else 0f
                        scaleX = s
                        scaleY = s
                        translationX = (swipeOffsetPx.value * 0.22f) - 4.dp.toPx()
                    }
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (swipeArmed) bubbleTheme.primary.copy(alpha = 0.92f) else ElevatedGlassSurface)
                    .border(1.dp, if (swipeArmed) bubbleTheme.glow else HairlineGlassBorder, CircleShape)
                    .testTag("swipe_reply_indicator_${message.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Reply,
                    contentDescription = "Swipe to reply",
                    tint = if (swipeArmed) PureWhite else MutedSlate,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = swipeOffsetPx.value },
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
        ) {
        Box {
            Surface(
                shape = bubbleShape,
                color = if (message.isUnsent) {
                    DarkGlassCard.copy(alpha = 0.7f)
                } else if (isMe) {
                    Color.Transparent
                } else {
                    ElevatedGlassSurface.copy(alpha = 0.94f)
                },
                border = if (message.isUnsent) {
                    BorderStroke(1.dp, HairlineGlassBorder)
                } else if (isHighlighted || !isMe) {
                    BorderStroke(if (isHighlighted) 1.5.dp else 1.dp, highlightBorder)
                } else null,
                modifier = Modifier
                    .widthIn(max = 304.dp)
                    .clip(bubbleShape)
                    .pointerInput(message.id, message.isUnsent) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (!message.isUnsent) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showHeartBurst = true
                                    onDoubleTapHeart()
                                }
                            },
                            onLongPress = {
                                if (!message.isUnsent) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onLongPress()
                                }
                            },
                            onTap = {
                                if (!message.isUnsent && message.messageType == "PHOTO") {
                                    onTapPhoto()
                                }
                            }
                        )
                    }
                    .testTag("chat_bubble_${message.id}")
            ) {
                Box(
                    modifier = if (isMe && !message.isUnsent) {
                        Modifier.background(
                            brush = Brush.horizontalGradient(listOf(bubbleTheme.deep, bubbleTheme.primary))
                        )
                    } else {
                        Modifier
                    }
                ) {
                    if (message.isUnsent) {
                        Text(
                            text = "This message was unsent",
                            fontFamily = PlusJakartaFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.sp,
                            color = SubtleSlate,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = if (message.messageType == "PHOTO") 6.dp else 13.dp,
                                vertical = if (message.messageType == "PHOTO") 6.dp else 10.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Forwarded tag
                            if (message.isForwarded) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = if (message.messageType == "PHOTO") 6.dp else 0.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Forward,
                                        contentDescription = null,
                                        tint = if (isMe) PureWhite.copy(alpha = 0.78f) else MutedSlate,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Forwarded",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 10.sp,
                                        color = if (isMe) PureWhite.copy(alpha = 0.78f) else MutedSlate
                                    )
                                }
                            }

                            // Quoted reply preview
                            if (!message.replyToMessageId.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.Black.copy(alpha = 0.24f))
                                        .clickable { onTapReplyQuote(message.replyToMessageId) }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                        .testTag("reply_quote_${message.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(28.dp)
                                            .clip(CircleShape)
                                            .background(if (isMe) PureWhite.copy(alpha = 0.85f) else bubbleTheme.glow)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = message.replyToSenderName ?: "Reply",
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (isMe) PureWhite else bubbleTheme.glow,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = message.replyToPreview ?: "",
                                            fontFamily = PlusJakartaFontFamily,
                                            fontSize = 11.sp,
                                            color = PureWhite.copy(alpha = 0.78f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // Body by message type
                            when (message.messageType) {
                                "PHOTO" -> {
                                    ChatPhotoImage(
                                        mediaUri = message.mediaUri,
                                        thumbnailBase64 = message.mediaThumbnailBase64,
                                        contentDescription = "Photo message",
                                        modifier = Modifier
                                            .widthIn(min = 190.dp, max = 260.dp)
                                            .height(190.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    if (message.text.isNotBlank() && message.text != "Photo") {
                                        Text(
                                            text = message.text,
                                            fontFamily = PlusJakartaFontFamily,
                                            fontSize = 13.sp,
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                "VOICE" -> {
                                    VoiceNoteBubbleBody(
                                        durationSec = message.audioDurationSec.coerceAtLeast(1),
                                        waveform = message.audioWaveform,
                                        isPlaying = isPlayingVoice,
                                        progress = voiceProgress,
                                        isMe = isMe,
                                        accentColor = bubbleTheme.glow,
                                        onTogglePlay = onToggleVoicePlayback,
                                        testTag = "voice_play_${message.id}"
                                    )
                                }
                                "LOCATION" -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(if (isMe) Color.Black.copy(alpha = 0.25f) else CobaltSoft)
                                                .border(1.dp, EmeraldLight.copy(alpha = 0.55f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Place,
                                                contentDescription = null,
                                                tint = EmeraldLight,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = message.locationLabel ?: message.meetingPoint ?: "Shared Safe Spot",
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = PureWhite
                                            )
                                            Text(
                                                text = message.locationBand ?: "Approximate neighborhood pin",
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 11.sp,
                                                color = PureWhite.copy(alpha = 0.78f)
                                            )
                                        }
                                    }
                                    if (message.text.isNotBlank() && message.text != message.locationLabel) {
                                        Text(
                                            text = message.text,
                                            fontFamily = PlusJakartaFontFamily,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = if (isMe) PureWhite else ObsidianInk
                                        )
                                    }
                                }
                                else -> {
                                    Text(
                                        text = message.text,
                                        fontFamily = PlusJakartaFontFamily,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        color = if (isMe) bubbleTheme.textColor else ObsidianInk
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Instagram-style double-tap heart burst overlay
            androidx.compose.animation.AnimatedVisibility(
                visible = showHeartBurst,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(text = "❤️", fontSize = 36.sp)
            }
        }

        // Reaction pills directly under bubble
        if (groupedReactions.isNotEmpty() && !message.isUnsent) {
            Row(
                modifier = Modifier.padding(top = 3.dp, start = 6.dp, end = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                groupedReactions.forEach { (emoji, count) ->
                    val reactedByMe = message.reactions[currentUserId] == emoji
                    Surface(
                        shape = CircleShape,
                        color = if (reactedByMe) CobaltSoft else ElevatedGlassSurface,
                        border = BorderStroke(1.dp, if (reactedByMe) CobaltGlow else HairlineGlassBorder),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTapReaction(emoji)
                            }
                            .testTag("reaction_pill_${message.id}_$emoji")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(text = emoji, fontSize = 12.sp)
                            if (count > 1) {
                                Text(
                                    text = count.toString(),
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = ObsidianInk
                                )
                            }
                        }
                    }
                }
            }
        }

        // Metadata row: star, edited label, timestamp, read receipt ticks
        Row(
            modifier = Modifier.padding(top = 3.dp, start = 6.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isStarred && !message.isUnsent) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Starred",
                    tint = AmberLight,
                    modifier = Modifier.size(11.dp)
                )
            }
            if (message.isEdited && !message.isUnsent) {
                Text(
                    text = "Edited •",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 10.sp,
                    color = SubtleSlate
                )
            }
            Text(
                text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp)),
                fontFamily = PlusJakartaFontFamily,
                fontSize = 10.sp,
                color = SubtleSlate
            )
            if (isMe && !message.isUnsent && readReceiptsEnabled) {
                Icon(
                    imageVector = if (isReadByOther) Icons.Default.DoneAll else Icons.Default.Check,
                    contentDescription = if (isReadByOther) "Read" else "Sent",
                    tint = if (isReadByOther) bubbleTheme.glow else SubtleSlate,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        }
    }
}

@Composable
private fun VoiceNoteBubbleBody(
    durationSec: Int,
    waveform: List<Int>,
    isPlaying: Boolean,
    progress: Float,
    isMe: Boolean,
    accentColor: Color,
    onTogglePlay: () -> Unit,
    testTag: String
) {
    val bars = remember(waveform) {
        if (waveform.isNotEmpty()) waveform.take(24)
        else List(20) { i -> 28 + ((i * 19 + 11) % 58) }
    }
    Row(
        modifier = Modifier.widthIn(min = 195.dp, max = 250.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isMe) PureWhite.copy(alpha = 0.2f) else CobaltSoft)
                .clickable(onClick = onTogglePlay)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pause voice note" else "Play voice note",
                tint = PureWhite,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                bars.forEachIndexed { idx, amp ->
                    val frac = idx.toFloat() / bars.size.coerceAtLeast(1).toFloat()
                    val played = isPlaying && frac <= progress
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(((amp.coerceIn(15, 100) / 100f) * 24f).dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    played -> PureWhite
                                    isMe -> PureWhite.copy(alpha = 0.45f)
                                    else -> accentColor.copy(alpha = 0.55f)
                                }
                            )
                    )
                }
            }
            Text(
                text = formatDuration(durationSec),
                fontFamily = PlusJakartaFontFamily,
                fontSize = 10.sp,
                color = PureWhite.copy(alpha = 0.8f)
            )
        }
    }
}

private fun formatDuration(seconds: Int): String {
    val s = seconds.coerceAtLeast(0)
    val mins = s / 60
    val secs = s % 60
    return String.format(Locale.getDefault(), "%d:%02d", mins, secs)
}
