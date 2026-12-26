package com.example.ui.screens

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CommunityIssue
import com.example.data.model.NeighborPost
import com.example.ui.components.AuraMeshBackground
import com.example.ui.components.AuraVariant
import com.example.ui.components.DarkGlassCard
import com.example.ui.components.GlassSecondaryPillButton
import com.example.ui.components.IssueCard
import com.example.ui.components.PillPrimaryButton
import com.example.ui.components.TopProfileAvatarButton
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CobaltPillGradient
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    issues: List<CommunityIssue>,
    posts: List<NeighborPost>,
    currentUserId: String,
    userInitials: String = "NG",
    onProfileClick: () -> Unit = {},
    onToggleIssueUpvote: (CommunityIssue) -> Unit,
    onAdvanceIssueStatus: (CommunityIssue) -> Unit,
    onContactIssueReporter: (CommunityIssue) -> Unit = {},
    onConnectPost: (NeighborPost) -> Unit,
    onResolvePost: (String) -> Unit = {},
    onReopenPost: (String) -> Unit = {},
    onOpenCreateDialog: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by remember { mutableStateOf("ALL") } // ALL, MINE, RESPONDING, RESOLVED

    val openIssuesCount = remember(issues) { issues.count { it.status == "REPORTED" } }
    val inProgressIssuesCount = remember(issues) {
        issues.count { it.status == "ACKNOWLEDGED" || it.status == "IN_PROGRESS" }
    }
    val resolvedTotalCount = remember(issues, posts) {
        issues.count { it.status == "RESOLVED" } + posts.count { it.status == "RESOLVED" }
    }

    val filteredIssues = remember(issues, selectedSegment, currentUserId) {
        when (selectedSegment) {
            "MINE" -> issues.filter { currentUserId.isNotBlank() && it.reporterId == currentUserId }
            "RESPONDING" -> issues.filter {
                it.status == "ACKNOWLEDGED" ||
                    it.status == "IN_PROGRESS" ||
                    (it.hasUserUpvoted && it.status != "RESOLVED")
            }
            "RESOLVED" -> issues.filter { it.status == "RESOLVED" }
            else -> issues
        }
    }

    val filteredPosts = remember(posts, selectedSegment, currentUserId) {
        when (selectedSegment) {
            "MINE" -> posts.filter { currentUserId.isNotBlank() && it.userId == currentUserId }
            "RESPONDING" -> posts.filter { it.status == "ACTIVE" && (it.hasUserUpvoted || it.urgency == "URGENT") }
            "RESOLVED" -> posts.filter { it.status == "RESOLVED" }
            else -> posts
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier
            .fillMaxSize()
            .testTag("activity_pull_to_refresh")
    ) {
        AuraMeshBackground(variant = AuraVariant.MIXED) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LIFECYCLE TRACKER",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = CobaltGlow
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Activity",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                lineHeight = 30.sp,
                                color = PureWhite
                            )
                            Text(
                                text = "Track alert progression, claims & resolutions",
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 12.sp,
                                color = MutedSlate
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(CircleShape)
                                    .background(CobaltPillGradient)
                                    .border(1.dp, CobaltGlow.copy(alpha = 0.5f), CircleShape)
                                    .clickable { onOpenCreateDialog("ISSUE") }
                                    .padding(horizontal = 14.dp)
                                    .testTag("activity_dispatch_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "New alert or report",
                                        tint = PureWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Report",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = PureWhite
                                    )
                                }
                            }

                            TopProfileAvatarButton(
                                initials = userInitials,
                                onClick = onProfileClick
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3 Lifecycle Summary Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LifecycleSummaryPill(
                            count = openIssuesCount,
                            label = "Reported",
                            accent = FieryCoralGlow,
                            bg = FieryCoralSoft,
                            border = FieryCoral.copy(alpha = 0.45f),
                            onClick = { selectedSegment = "ALL" },
                            modifier = Modifier.weight(1f)
                        )
                        LifecycleSummaryPill(
                            count = inProgressIssuesCount,
                            label = "In Progress",
                            accent = CobaltGlow,
                            bg = CobaltSoft,
                            border = ElectricCobalt.copy(alpha = 0.45f),
                            onClick = { selectedSegment = "RESPONDING" },
                            modifier = Modifier.weight(1f)
                        )
                        LifecycleSummaryPill(
                            count = resolvedTotalCount,
                            label = "Resolved",
                            accent = EmeraldLight,
                            bg = EmeraldSoft,
                            border = EmeraldMint.copy(alpha = 0.45f),
                            onClick = { selectedSegment = "RESOLVED" },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 4 Segmented Filter Tabs
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CircleShape,
                        color = DarkGlassCard,
                        border = BorderStroke(1.dp, HairlineGlassBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val tabs = listOf(
                                "ALL" to "All",
                                "MINE" to "Mine",
                                "RESPONDING" to "Responding",
                                "RESOLVED" to "Resolved"
                            )
                            tabs.forEach { (key, label) ->
                                val isSelected = selectedSegment == key
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) ElectricCobalt else Color.Transparent)
                                        .clickable { selectedSegment = key }
                                        .testTag("activity_tab_${key.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = if (isSelected) PureWhite else MutedSlate,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filteredIssues.isEmpty() && filteredPosts.isEmpty()) {
                        item {
                            DarkGlassCard(
                                modifier = Modifier.testTag("activity_empty_card"),
                                cornerRadius = 24.dp
                            ) {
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
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            tint = CobaltGlow,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "No Tracked Items Yet",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = PureWhite
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Reports you submit, safety confirmations, and community responses appear here with live stage tracking.",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontSize = 13.sp,
                                        color = MutedSlate,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 19.sp
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    PillPrimaryButton(
                                        text = "Report Safety Alert or Issue",
                                        onClick = { onOpenCreateDialog("ISSUE") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("activity_empty_report_button")
                                    )
                                }
                            }
                        }
                    } else {
                        if (filteredIssues.isNotEmpty()) {
                            item {
                                Text(
                                    text = "SAFETY & CIVIC LIFECYCLE (${filteredIssues.size})",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = CobaltGlow,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            items(filteredIssues, key = { "activity_issue_${it.id}" }) { issue ->
                                IssueCard(
                                    issue = issue,
                                    onUpvote = { onToggleIssueUpvote(issue) },
                                    onAdvanceStatus = { onAdvanceIssueStatus(issue) },
                                    onContactReporter = { onContactIssueReporter(issue) },
                                    currentUserId = currentUserId
                                )
                            }
                        }

                        if (filteredPosts.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "NEIGHBOR HELP REQUESTS (${filteredPosts.size})",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = AmberLight,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            items(filteredPosts, key = { "activity_post_${it.id}" }) { post ->
                                ActivityPostTrackerCard(
                                    post = post,
                                    isOwner = currentUserId.isNotBlank() && post.userId == currentUserId,
                                    onConnect = { onConnectPost(post) },
                                    onResolve = { onResolvePost(post.id) },
                                    onReopen = { onReopenPost(post.id) }
                                )
                            }
                        }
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
}

@Composable
private fun LifecycleSummaryPill(
    count: Int,
    label: String,
    accent: Color,
    bg: Color,
    border: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = accent
            )
            Text(
                text = label,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = ObsidianInk,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ActivityPostTrackerCard(
    post: NeighborPost,
    isOwner: Boolean,
    onConnect: () -> Unit,
    onResolve: () -> Unit,
    onReopen: () -> Unit
) {
    val isResolved = post.status == "RESOLVED"
    val isNeed = post.type == "NEED"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("activity_post_card_${post.id}"),
        shape = RoundedCornerShape(22.dp),
        color = DarkGlassCard,
        border = BorderStroke(1.dp, HairlineGlassBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isNeed) FieryCoralSoft else CobaltSoft,
                    border = BorderStroke(
                        1.dp,
                        (if (isNeed) FieryCoral else ElectricCobalt).copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = if (isNeed) "Help Request" else post.type.lowercase().replaceFirstChar { it.uppercase() },
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (isNeed) FieryCoralGlow else CobaltGlow,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = if (isResolved) EmeraldSoft else AmberSoft,
                    border = BorderStroke(
                        1.dp,
                        (if (isResolved) EmeraldMint else AmberGlow).copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = if (isResolved) "Resolved" else "Active",
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (isResolved) EmeraldLight else AmberLight,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = post.title,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = PureWhite
            )

            if (post.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = post.description,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 13.sp,
                    color = MutedSlate,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassSecondaryPillButton(
                    text = "Open Chat",
                    onClick = onConnect,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )

                if (isOwner) {
                    if (!isResolved) {
                        PillPrimaryButton(
                            text = "Mark Resolved",
                            icon = Icons.Default.CheckCircle,
                            onClick = onResolve,
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("resolve_post_${post.id}")
                        )
                    } else {
                        GlassSecondaryPillButton(
                            text = "Reopen",
                            onClick = onReopen,
                            height = 48.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reopen_post_${post.id}")
                        )
                    }
                }
            }
        }
    }
}
