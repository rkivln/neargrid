package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CommunityIssue
import com.example.data.model.CommunityNotice
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedGlassSurface
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.FieryCoralGlow
import com.example.ui.theme.FieryCoralSoft
import com.example.ui.theme.HairlineGlassBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleSlate

@Composable
fun NoticeCard(
    notice: CommunityNotice,
    modifier: Modifier = Modifier
) {
    val accent = if (notice.isUrgent) FieryCoralGlow else AmberLight
    val accentSoft = if (notice.isUrgent) FieryCoralSoft else AmberSoft

    DarkGlassCard(
        cornerRadius = 22.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("notice_card_${notice.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(accentSoft)
                            .border(1.dp, accent.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (notice.isPinned) Icons.Default.PushPin else Icons.Default.Campaign,
                            contentDescription = if (notice.isPinned) "Pinned notice" else "Neighborhood notice",
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = notice.authorityName.ifBlank { "Community Watch" },
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = accent
                    )
                }
                if (notice.dateLabel.isNotBlank()) {
                    Text(
                        text = notice.dateLabel,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 11.sp,
                        color = SubtleSlate
                    )
                }
            }

            Text(
                text = notice.title,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = PureWhite
            )

            if (notice.content.isNotBlank()) {
                Text(
                    text = notice.content,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MutedSlate
                )
            }
        }
    }
}

@Composable
fun IssueCard(
    issue: CommunityIssue,
    onUpvote: () -> Unit,
    onAdvanceStatus: () -> Unit,
    modifier: Modifier = Modifier,
    onContactReporter: (() -> Unit)? = null,
    currentUserId: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val hasUpvoted = issue.hasUserUpvoted || (!currentUserId.isNullOrBlank() && issue.upvoterIds.contains(currentUserId))
    val isResolved = issue.status == "RESOLVED"

    val (statusLabel, statusColor, statusBg) = when (issue.status) {
        "ACKNOWLEDGED" -> Triple("Acknowledged", CobaltGlow, CobaltSoft)
        "IN_PROGRESS" -> Triple("In Progress", AmberLight, AmberSoft)
        "RESOLVED" -> Triple("Resolved", EmeraldLight, EmeraldSoft)
        else -> Triple("Reported", FieryCoralGlow, FieryCoralSoft)
    }

    val nextActionLabel = when (issue.status) {
        "REPORTED" -> "Acknowledge"
        "ACKNOWLEDGED" -> "Start Fix"
        "IN_PROGRESS" -> "Mark Resolved"
        else -> "Resolved"
    }

    DarkGlassCard(
        cornerRadius = 22.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("issue_card_${issue.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = ElevatedGlassSurface,
                    border = BorderStroke(1.dp, HairlineGlassBorder)
                ) {
                    Text(
                        text = issue.category.replace("_", " "),
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = ObsidianInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = statusBg,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isResolved) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = statusLabel,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = statusColor
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = issue.title,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = PureWhite
                )
                if (issue.description.isNotBlank()) {
                    Text(
                        text = issue.description,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MutedSlate,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (issue.locationSnippet.isNotBlank() || issue.reporterName.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (issue.locationSnippet.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "Location",
                            tint = CobaltGlow,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = issue.locationSnippet,
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 11.sp,
                            color = ObsidianInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!issue.assignedVolunteer.isNullOrBlank()) {
                        Text(
                            text = "• ${issue.assignedVolunteer}",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 11.sp,
                            color = EmeraldLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (issue.mediaUris.isNotEmpty()) {
                PostMediaCarousel(
                    mediaUris = issue.mediaUris,
                    mediaTypes = issue.mediaTypes,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Lifecycle progress bar
            val stepIndex = when (issue.status) {
                "REPORTED" -> 0
                "ACKNOWLEDGED" -> 1
                "IN_PROGRESS" -> 2
                "RESOLVED" -> 3
                else -> 0
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (i <= stepIndex) statusColor else HairlineGlassBorder)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (hasUpvoted) CobaltSoft else ElevatedGlassSurface,
                    border = BorderStroke(1.dp, if (hasUpvoted) ElectricCobalt else HairlineGlassBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpvote()
                        }
                        .testTag("upvote_issue_${issue.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "Upvote issue",
                            tint = if (hasUpvoted) CobaltGlow else MutedSlate,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = issue.upvotesCount.coerceAtLeast(0).toString(),
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (hasUpvoted) PureWhite else ObsidianInk
                        )
                    }
                }

                if (!isResolved) {
                    Surface(
                        shape = CircleShape,
                        color = statusBg,
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAdvanceStatus()
                            }
                            .testTag("advance_issue_${issue.id}")
                    ) {
                        Text(
                            text = nextActionLabel,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (onContactReporter != null && issue.reporterId.isNotBlank() && issue.reporterId != currentUserId.orEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, HairlineGlassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { onContactReporter() }
                            .testTag("contact_issue_${issue.id}")
                    ) {
                        Text(
                            text = "Message",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = CobaltGlow,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
    }
}
