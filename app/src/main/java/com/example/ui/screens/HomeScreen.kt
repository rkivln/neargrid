package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CommunityIssue
import com.example.data.model.CommunityNotice
import com.example.data.model.GeohashMessage
import com.example.data.model.GridCell
import com.example.ui.components.IssueCard
import com.example.ui.components.NoticeCard
import com.example.data.model.IntentMatchResult
import com.example.data.model.NeighborPost
import com.example.data.update.AppUpdateInfo
import com.example.ui.components.AuraMeshBackground
import com.example.ui.components.AuraVariant
import com.example.ui.components.CircularOutlineIconButton
import com.example.ui.components.CobaltHeroCard
import com.example.ui.components.DarkGlassCard
import com.example.ui.components.FrostedGlassFilterSheet
import com.example.ui.components.FrostedMenuOptionPill
import com.example.ui.components.FrostedMenuSectionTitle
import com.example.ui.components.FrostedMenuWrapRow
import com.example.ui.components.GeohashMessageComposer
import com.example.ui.components.GlassSecondaryPillButton
import com.example.ui.components.IntentMatchCard
import com.example.ui.components.LiquidGlassBurgerMenuButton
import com.example.ui.components.LiquidGlassSectorBadge
import com.example.ui.components.PillPrimaryButton
import com.example.ui.components.PostCard
import com.example.ui.components.TopNeighborhoodBar
import com.example.ui.components.UpdateBanner
import com.example.ui.theme.CobaltGlow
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
import com.example.ui.theme.SubtleGlassDivider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    currentCell: GridCell?,
    discoveryRadiusMeters: Int,
    gpsEnabled: Boolean,
    isLocating: Boolean = false,
    currentGeohash: String = "",
    latitude: Double = 0.0,
    longitude: Double = 0.0,
    localityName: String = "",
    isPostingGeohashMessage: Boolean = false,
    geohashPostStatus: String? = null,
    geohashMessages: List<GeohashMessage> = emptyList(),
    onRefreshLocation: () -> Unit = {},
    onPostGeohashMessage: (String) -> Unit = {},
    onDismissGeohashStatus: () -> Unit = {},
    posts: List<NeighborPost>,
    notices: List<CommunityNotice> = emptyList(),
    issues: List<CommunityIssue> = emptyList(),
    topIntentMatches: List<IntentMatchResult>,
    selectedFilterType: String,
    selectedCategory: String,
    onCellClick: () -> Unit,
    onGpsToggle: () -> Unit,
    onOpenMapClick: (() -> Unit)? = null,
    onOpenActivityClick: (() -> Unit)? = null,
    onShowQrClick: (() -> Unit)? = null,
    onScanQrClick: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null,
    userInitials: String = "NG",
    onRadiusChange: (Int) -> Unit,
    onFilterChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onConnectPost: (NeighborPost) -> Unit,
    onToggleUpvote: (NeighborPost) -> Unit = {},
    onOpenComments: (NeighborPost) -> Unit = {},
    onToggleIssueUpvote: (CommunityIssue) -> Unit = {},
    onUpdateIssueStatus: (issueId: String, newStatus: String, volunteer: String?) -> Unit = { _, _, _ -> },
    onAdvanceIssueStatus: ((CommunityIssue) -> Unit)? = null,
    onContactIssueReporter: ((CommunityIssue) -> Unit)? = null,
    currentUserId: String? = null,
    onEditPost: ((NeighborPost, String, String, String, String) -> Unit)? = null,
    onDeletePost: ((NeighborPost) -> Unit)? = null,
    onOpenCreateDialog: (String) -> Unit,
    updateInfo: AppUpdateInfo? = null,
    isUpdateBannerDismissed: Boolean = false,
    onDismissUpdateBanner: () -> Unit = {},
    nearbyNeighborsCount: Int = 0,
    modifier: Modifier = Modifier
) {
    var isNearbyFeedMode by remember { mutableStateOf(false) }
    var showRadarDrawer by remember { mutableStateOf(false) }
    var showFilterMenu by remember { mutableStateOf(false) }

    val activeIssuesCount = remember(issues) { issues.count { it.status != "RESOLVED" } }
    val inProgressCount = remember(issues) {
        issues.count { it.status == "ACKNOWLEDGED" || it.status == "IN_PROGRESS" }
    }
    val resolvedCount = remember(issues, posts) {
        issues.count { it.status == "RESOLVED" } + posts.count { it.status == "RESOLVED" }
    }

    val radiusSummary = remember(discoveryRadiusMeters) {
        if (discoveryRadiusMeters >= 1000) "${discoveryRadiusMeters / 1000} km" else "${discoveryRadiusMeters}m"
    }

    val visibleNotices = remember(notices, selectedFilterType) {
        when (selectedFilterType) {
            "ALL", "CIVIC" -> notices.sortedByDescending { it.isUrgent || it.isPinned }
            "SAFETY" -> notices.filter { it.isUrgent || it.isPinned }
            else -> emptyList()
        }
    }

    val visibleIssues = remember(issues, selectedFilterType) {
        val scoped = when (selectedFilterType) {
            "SAFETY" -> issues.filter { it.category.equals("SAFETY", ignoreCase = true) }
            "CIVIC", "ALL" -> issues
            "HELP" -> emptyList()
            else -> issues
        }
        scoped.sortedWith(
            compareBy<CommunityIssue> { it.status == "RESOLVED" }
                .thenByDescending { it.category.equals("SAFETY", ignoreCase = true) }
                .thenByDescending { it.createdAt }
        )
    }

    val visiblePosts = remember(posts, selectedFilterType) {
        when (selectedFilterType) {
            "SAFETY" -> posts.filter { it.urgency == "URGENT" || it.urgency == "TIME_SENSITIVE" }
            "CIVIC" -> emptyList()
            else -> posts
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier
            .fillMaxSize()
            .testTag("home_pull_to_refresh")
    ) {
        AuraMeshBackground(variant = AuraVariant.MIXED) {
            if (isNearbyFeedMode) {
                Column(modifier = Modifier.fillMaxSize()) {
                    TopNeighborhoodBar(
                        currentCell = currentCell,
                        discoveryRadiusMeters = discoveryRadiusMeters,
                        gpsEnabled = gpsEnabled,
                        isLocating = isLocating,
                        onCellClick = onCellClick,
                        onGpsToggle = onGpsToggle,
                        onOpenMapClick = onOpenMapClick,
                        onShowQrClick = onShowQrClick,
                        onScanQrClick = onScanQrClick,
                        onProfileClick = onProfileClick,
                        userInitials = userInitials
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Closest Alerts & Help",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = PureWhite
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassSecondaryPillButton(
                                text = "Radar",
                                onClick = { showRadarDrawer = true },
                                contentColor = CobaltGlow,
                                height = 40.dp,
                                modifier = Modifier.testTag("home_radar_drawer_button")
                            )
                            PillPrimaryButton(
                                text = "Block Watch",
                                onClick = { isNearbyFeedMode = false },
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("feed_mode_grid")
                            )
                        }
                    }

                    NearbyFeedComponent(
                        userLatitude = latitude,
                        userLongitude = longitude,
                        initialRadiusMeters = discoveryRadiusMeters,
                        onConnectPost = onConnectPost,
                        onOpenComments = onOpenComments,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TopNeighborhoodBar(
                            currentCell = currentCell,
                            discoveryRadiusMeters = discoveryRadiusMeters,
                            gpsEnabled = gpsEnabled,
                            isLocating = isLocating,
                            onCellClick = onCellClick,
                            onGpsToggle = onGpsToggle,
                            onOpenMapClick = onOpenMapClick,
                            onShowQrClick = onShowQrClick,
                            onScanQrClick = onScanQrClick,
                            onProfileClick = onProfileClick,
                            userInitials = userInitials
                        )
                    }

                    item(key = "app_update_banner") {
                        UpdateBanner(
                            updateInfoOverride = updateInfo,
                            isDismissedOverride = isUpdateBannerDismissed,
                            onDismissOverride = onDismissUpdateBanner
                        )
                    }

                    // Priority Safety Watch & Civic Updates Hero Card
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            val sectorName = currentCell?.name ?: localityName.ifBlank { "Local Sector" }
                            CobaltHeroCard(
                                eyebrowText = "$sectorName · $activeIssuesCount Active Alerts",
                                titleText = "Nearby Watch",
                                subtitleText = "$nearbyNeighborsCount neighbors within $radiusSummary · Safety & civic updates",
                                trailingIcon = Icons.Default.Radar,
                                trailingIconDescription = "Open Sector Broadcast Drawer",
                                onTrailingIconClick = { showRadarDrawer = true },
                                trailingIconTestTag = "home_radar_drawer_button",
                                primaryCtaText = "Report Alert or Issue",
                                primaryCtaIcon = Icons.Default.Add,
                                onPrimaryCtaClick = { onOpenCreateDialog("ISSUE") },
                                primaryCtaTestTag = "hero_new_dispatch_button"
                            )
                        }
                    }

                    // 3 Compact Live Status Strip Pills
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WatchMetricStripPill(
                                count = activeIssuesCount,
                                label = "Active",
                                accent = FieryCoralGlow,
                                background = FieryCoralSoft,
                                border = FieryCoral.copy(alpha = 0.45f),
                                onClick = { onFilterChange("CIVIC") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("watch_metric_active")
                            )
                            WatchMetricStripPill(
                                count = inProgressCount,
                                label = "In Progress",
                                accent = CobaltGlow,
                                background = CobaltSoft,
                                border = ElectricCobalt.copy(alpha = 0.45f),
                                onClick = { onOpenActivityClick?.invoke() ?: onFilterChange("CIVIC") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("watch_metric_in_progress")
                            )
                            WatchMetricStripPill(
                                count = resolvedCount,
                                label = "Resolved",
                                accent = EmeraldLight,
                                background = EmeraldSoft,
                                border = EmeraldMint.copy(alpha = 0.45f),
                                onClick = { onOpenActivityClick?.invoke() ?: onFilterChange("ALL") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("watch_metric_resolved")
                            )
                        }
                    }

                    // Streamlined Watch Filter Header + Burger Sort/Filter Menu
                    item {
                        val activeFilterCount = (if (selectedFilterType != "ALL") 1 else 0) +
                            (if (selectedCategory != "ALL") 1 else 0) +
                            (if (discoveryRadiusMeters != 800 && discoveryRadiusMeters != 1000) 1 else 0)
                        val typeSummary = when (selectedFilterType) {
                            "SAFETY" -> "Safety Watch"
                            "CIVIC" -> "Civic & Utilities"
                            "HELP" -> "Urgent Help"
                            else -> "All Watch"
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Neighborhood Feed",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$typeSummary · $radiusSummary",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = if (activeFilterCount > 0) CobaltGlow else MutedSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            LiquidGlassBurgerMenuButton(
                                activeFilterCount = activeFilterCount,
                                onClick = { showFilterMenu = true },
                                contentDescription = "Open feed sort and filter menu",
                                modifier = Modifier.testTag("home_filter_menu_button")
                            )
                        }
                    }

                    // 1-Tap Watch Scope Capsules
                    item {
                        val watchTabs = listOf(
                            "ALL" to "All Watch",
                            "SAFETY" to "Safety",
                            "CIVIC" to "Civic",
                            "HELP" to "Help"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(watchTabs) { (key, label) ->
                                val isSelected = selectedFilterType == key
                                val activeColor = when (key) {
                                    "SAFETY" -> FieryCoral
                                    "CIVIC" -> ElectricCobalt
                                    "HELP" -> EmeraldMint
                                    else -> ElectricCobalt
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) activeColor else ElevatedGlassSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) PureWhite.copy(alpha = 0.35f) else HairlineGlassBorder
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(CircleShape)
                                        .clickable { onFilterChange(key) }
                                        .testTag("watch_chip_${key.lowercase()}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = if (isSelected) PureWhite else MutedSlate
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Pinned & Urgent Community Advisories
                    if (visibleNotices.isNotEmpty()) {
                        item {
                            Text(
                                text = "PINNED ADVISORIES",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = FieryCoralGlow,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                            )
                        }
                        items(visibleNotices, key = { "notice_${it.id}" }) { notice ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                NoticeCard(notice = notice)
                            }
                        }
                    }

                    // Live Safety & Civic Issues (Lifecycle-Tracked)
                    if (visibleIssues.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LIVE ALERTS & CIVIC ISSUES (${visibleIssues.size})",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = CobaltGlow
                                )
                                if (onOpenActivityClick != null) {
                                    Text(
                                        text = "Track all ->",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = EmeraldLight,
                                        modifier = Modifier
                                            .clickable { onOpenActivityClick() }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        items(visibleIssues, key = { "issue_${it.id}" }) { issue ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                IssueCard(
                                    issue = issue,
                                    onUpvote = { onToggleIssueUpvote(issue) },
                                    onAdvanceStatus = {
                                        if (onAdvanceIssueStatus != null) {
                                            onAdvanceIssueStatus(issue)
                                        } else {
                                            val nextStatus = when (issue.status) {
                                                "REPORTED" -> "ACKNOWLEDGED"
                                                "ACKNOWLEDGED" -> "IN_PROGRESS"
                                                "IN_PROGRESS" -> "RESOLVED"
                                                else -> "RESOLVED"
                                            }
                                            onUpdateIssueStatus(issue.id, nextStatus, "Neighbor Watch")
                                        }
                                    },
                                    onContactReporter = onContactIssueReporter?.let { cb -> { cb(issue) } },
                                    currentUserId = currentUserId
                                )
                            }
                        }
                    }

                    // Mutual Help Intent Match & Urgent Neighbor Requests
                    if (topIntentMatches.isNotEmpty() && (selectedFilterType == "ALL" || selectedFilterType == "HELP")) {
                        item {
                            IntentMatchCard(
                                match = topIntentMatches.first(),
                                onConnect = onConnectPost
                            )
                        }
                    }

                    if (visiblePosts.isNotEmpty()) {
                        item {
                            Text(
                                text = "NEIGHBOR HELP & OFFERS (${visiblePosts.size})",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = EmeraldLight,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                            )
                        }
                        items(visiblePosts, key = { it.id }) { post ->
                            PostCard(
                                post = post,
                                onConnect = onConnectPost,
                                onToggleUpvote = onToggleUpvote,
                                onOpenComments = onOpenComments,
                                currentUserId = currentUserId,
                                onEditPost = onEditPost,
                                onDeletePost = onDeletePost
                            )
                        }
                    }

                    // Empty / GPS Prompt Cards
                    if (visibleNotices.isEmpty() && visibleIssues.isEmpty() && visiblePosts.isEmpty()) {
                        item {
                            if (!gpsEnabled || (latitude == 0.0 && longitude == 0.0)) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    DarkGlassCard(
                                        modifier = Modifier.testTag("location_required_card"),
                                        cornerRadius = 24.dp
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(CircleShape)
                                                    .background(FieryCoralSoft)
                                                    .border(1.dp, FieryCoral.copy(alpha = 0.5f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.LocationOff,
                                                    contentDescription = null,
                                                    tint = FieryCoralGlow,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Text(
                                                text = "Location Required for Local Watch",
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = PureWhite,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Enable location access to receive live safety alerts and civic updates in your block.",
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 13.sp,
                                                color = MutedSlate,
                                                textAlign = TextAlign.Center,
                                                lineHeight = 19.sp
                                            )
                                            Spacer(modifier = Modifier.height(18.dp))
                                            PillPrimaryButton(
                                                text = "Enable Location",
                                                onClick = onGpsToggle,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("enable_gps_button")
                                            )
                                        }
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    DarkGlassCard(
                                        modifier = Modifier.testTag("fresh_grid_empty_card"),
                                        cornerRadius = 24.dp
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(CircleShape)
                                                    .background(EmeraldSoft)
                                                    .border(1.dp, EmeraldMint.copy(alpha = 0.5f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Shield,
                                                    contentDescription = null,
                                                    tint = EmeraldLight,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Text(
                                                text = "All Clear in ${localityName.ifBlank { "Your Block" }}",
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = PureWhite,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "No active alerts or hazards right now. Report a street issue, safety notice, or request neighbor help anytime.",
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 13.sp,
                                                color = MutedSlate,
                                                textAlign = TextAlign.Center,
                                                lineHeight = 19.sp
                                            )
                                            Spacer(modifier = Modifier.height(18.dp))
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                PillPrimaryButton(
                                                    text = "Report Alert",
                                                    useCoral = true,
                                                    onClick = { onOpenCreateDialog("ISSUE") },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("fresh_report_issue_button")
                                                )
                                                GlassSecondaryPillButton(
                                                    text = "Ask Help",
                                                    onClick = { onOpenCreateDialog("NEED") },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("fresh_ask_help_button")
                                                )
                                            }
                                        }
                                    }
                                }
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

            // 1-Tap Quick Dispatch FAB above 4-tab Liquid Glass Dock
            PillPrimaryButton(
                text = "Report",
                icon = Icons.Default.Add,
                useCoral = true,
                onClick = { onOpenCreateDialog("ISSUE") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 18.dp, bottom = 92.dp)
                    .height(50.dp)
                    .testTag("fab_create_post")
            )
        }
    }

    // Quick Radar & Geohash Sector Broadcast Drawer
    if (showRadarDrawer) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showRadarDrawer = false },
            sheetState = sheetState,
            containerColor = ObsidianCanvas,
            contentColor = PureWhite,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "LIVE SECTOR BROADCAST",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = CobaltGlow
                        )
                        Text(
                            text = "Radar & Quick Alert",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = PureWhite
                        )
                    }
                    CircularOutlineIconButton(
                        icon = Icons.Default.Close,
                        contentDescription = "Close Radar Drawer",
                        onClick = { showRadarDrawer = false },
                        size = 44.dp
                    )
                }

                LiquidGlassSectorBadge(
                    sectorName = currentCell?.name ?: localityName.ifBlank { "Local Sector" },
                    geohash = currentGeohash,
                    radiusMeters = discoveryRadiusMeters,
                    neighborCount = nearbyNeighborsCount,
                    dispatchCount = geohashMessages.size,
                    isScanning = isLocating,
                    compact = true
                )

                HorizontalDivider(thickness = 1.dp, color = SubtleGlassDivider)

                GeohashMessageComposer(
                    currentGeohash = currentGeohash,
                    latitude = latitude,
                    longitude = longitude,
                    localityName = localityName,
                    isLocating = isLocating,
                    isPosting = isPostingGeohashMessage,
                    postStatus = geohashPostStatus,
                    messages = geohashMessages,
                    onRefreshLocation = onRefreshLocation,
                    onPostMessage = onPostGeohashMessage,
                    onDismissStatus = onDismissGeohashStatus
                )
            }
        }
    }

    val activeHomeFilterCount = (if (selectedFilterType != "ALL") 1 else 0) +
        (if (selectedCategory != "ALL") 1 else 0) +
        (if (discoveryRadiusMeters != 800 && discoveryRadiusMeters != 1000) 1 else 0)

    FrostedGlassFilterSheet(
        expanded = showFilterMenu,
        onDismissRequest = { showFilterMenu = false },
        eyebrow = "Watch Controls",
        title = "Sort & Filter",
        sheetTestTag = "home_filter_sheet",
        closeButtonDescription = "Close Sort & Filter sheet",
        headerTrailingContent = if (activeHomeFilterCount > 0) {
            {
                FrostedMenuOptionPill(
                    label = "Reset",
                    selected = false,
                    onClick = {
                        onFilterChange("ALL")
                        onCategoryChange("ALL")
                        onRadiusChange(1000)
                        showFilterMenu = false
                    },
                    modifier = Modifier.testTag("filter_reset_button")
                )
            }
        } else null
    ) {
        FrostedMenuSectionTitle("View & Sort")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FrostedMenuOptionPill(
                label = "Block Watch",
                selected = !isNearbyFeedMode,
                onClick = {
                    isNearbyFeedMode = false
                    showFilterMenu = false
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("feed_mode_block")
            )
            FrostedMenuOptionPill(
                label = "Closest First",
                selected = isNearbyFeedMode,
                onClick = {
                    isNearbyFeedMode = true
                    showFilterMenu = false
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("feed_mode_nearby")
            )
        }

        FrostedMenuSectionTitle("Watch Scope")
        val filterTypes = listOf(
            "ALL" to "All Watch",
            "SAFETY" to "Safety",
            "CIVIC" to "Civic",
            "HELP" to "Help"
        )
        FrostedMenuWrapRow(
            horizontalSpacing = 8.dp,
            verticalSpacing = 8.dp
        ) {
            filterTypes.forEach { (type, label) ->
                val activeBg = when (type) {
                    "SAFETY" -> FieryCoral
                    "HELP" -> EmeraldMint
                    else -> ElectricCobalt
                }
                FrostedMenuOptionPill(
                    label = label,
                    selected = selectedFilterType == type,
                    selectedColor = activeBg,
                    onClick = {
                        onFilterChange(type)
                        showFilterMenu = false
                    },
                    modifier = Modifier.testTag("filter_pill_${type.lowercase()}")
                )
            }
        }

        FrostedMenuSectionTitle("Discovery Radius")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val radii = listOf(500 to "500m", 1000 to "1 km", 3000 to "3 km")
            radii.forEach { (radius, label) ->
                FrostedMenuOptionPill(
                    label = label,
                    selected = discoveryRadiusMeters == radius,
                    onClick = {
                        onRadiusChange(radius)
                        showFilterMenu = false
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("radius_chip_$radius")
                )
            }
        }
    }
}

@Composable
private fun WatchMetricStripPill(
    count: Int,
    label: String,
    accent: Color,
    background: Color,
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
        color = background,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$count",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = accent
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = ObsidianInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AppUpdateBanner(
    updateInfo: AppUpdateInfo,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("app_update_banner"),
        shape = RoundedCornerShape(24.dp),
        color = DarkGlassCard,
        border = BorderStroke(1.dp, ElectricCobalt.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CobaltSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = "New App Version",
                            tint = CobaltGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "New Version Available: v${updateInfo.latestVersion}",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PureWhite
                        )
                        Text(
                            text = "Tap to update to the latest release",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 12.sp,
                            color = MutedSlate
                        )
                    }
                }

                CircularOutlineIconButton(
                    icon = Icons.Default.Close,
                    contentDescription = "Dismiss Banner",
                    onClick = onDismiss,
                    size = 44.dp,
                    modifier = Modifier.testTag("dismiss_update_banner_button")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillPrimaryButton(
                    text = "Update (v${updateInfo.latestVersion})",
                    icon = Icons.Default.Download,
                    onClick = {
                        val targetUrl = updateInfo.apkDownloadUrl.ifBlank { updateInfo.releaseHtmlUrl }
                        if (targetUrl.isNotBlank()) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                            context.startActivity(intent)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("download_update_button")
                )

                if (updateInfo.releaseHtmlUrl.isNotBlank()) {
                    GlassSecondaryPillButton(
                        text = "Release Notes",
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(updateInfo.releaseHtmlUrl))
                            context.startActivity(intent)
                        },
                        height = 48.dp,
                        modifier = Modifier.testTag("view_release_notes_button")
                    )
                }
            }
        }
    }
}
