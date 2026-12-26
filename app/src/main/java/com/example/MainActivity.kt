package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.auth.AuthState
import com.example.data.auth.findValidActivity
import com.example.ui.AuthViewModel
import com.example.ui.FeatureStartupState
import com.example.ui.NavigationDestination
import com.example.ui.NearGridViewModel
import com.example.ui.components.AuraMeshBackground
import com.example.ui.components.AuraVariant
import com.example.ui.components.CellPickerDialog
import com.example.ui.components.ConversationChatView
import com.example.ui.components.CreateIntentSheet
import com.example.ui.components.DarkGlassCard
import com.example.ui.components.GeohashQrInviteDialog
import com.example.ui.components.GlassSecondaryPillButton
import com.example.ui.components.LiquidGlassBottomBar
import com.example.ui.components.NearGridBrandMark
import com.example.ui.components.PillPrimaryButton
import com.example.ui.components.PostCommentsSheet
import com.example.ui.components.QrCodeScannerDialog
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.AppSettingsScreen
import com.example.ui.screens.ChatSettingsScreen
import com.example.ui.screens.GridQrInviteScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RealtimeMapScreen
import com.example.ui.screens.SignInScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.theme.BackgroundCanvas
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.FieryCoral
import com.example.ui.theme.FieryCoralGlow
import com.example.ui.theme.FieryCoralSoft
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NearGridTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

class MainActivity : ComponentActivity() {
    private var intentVersionState = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            )
        } catch (ignored: Exception) {
            // Edge-to-edge fallback for custom OEM ROMs
        }
        try {
            setContent {
                NearGridTheme {
                    NearGridApp(intentVersion = intentVersionState.intValue)
                }
            }
        } catch (t: Throwable) {
            android.util.Log.e("MainActivity", "Fatal error during Activity setContent", t)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intentVersionState.intValue += 1
    }
}

@Composable
fun NearGridApp(
    authViewModel: AuthViewModel = viewModel(),
    intentVersion: Int = 0
) {
    val context = LocalContext.current
    val hostActivity = context.findValidActivity()
    val lifecycleOwner = LocalLifecycleOwner.current
    val authState by authViewModel.authState.collectAsStateWithLifecycle()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()

    LaunchedEffect(authState, hostActivity) {
        if (authState is AuthState.Initializing) {
            authViewModel.attemptStartupAutoSignIn(hostActivity)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                authViewModel.verifySessionOnForeground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    when (val currentAuth = authState) {
        is AuthState.Initializing -> {
            AuthInitializingScreen(subtitle = "Restoring your verified session...")
        }
        is AuthState.Unauthenticated,
        is AuthState.Authenticating,
        is AuthState.Error -> {
            SignInScreen(
                authState = currentAuth,
                onSignInClick = { activeActivity -> authViewModel.signInWithGoogle(activeActivity) },
                onDismissError = { authViewModel.clearAuthError() }
            )
        }
        is AuthState.Authenticated -> {
            key(currentAuth.uid) {
                val featureViewModel: NearGridViewModel = viewModel(key = currentAuth.uid)
                val startupState by featureViewModel.startupState.collectAsStateWithLifecycle()

                when (val state = startupState) {
                    is FeatureStartupState.Initializing -> {
                        AuthInitializingScreen(subtitle = "Preparing your neighborhood mesh...")
                    }
                    is FeatureStartupState.Error -> {
                        AuthenticatedRecoveryScreen(
                            errorMessage = state.message,
                            onRetry = { featureViewModel.retryStartup() },
                            onSignOut = {
                                authViewModel.signOut(context) {
                                    featureViewModel.prepareForSignOut()
                                }
                            }
                        )
                    }
                    is FeatureStartupState.Ready -> {
                        AuthenticatedNearGridContent(
                            viewModel = featureViewModel,
                            authViewModel = authViewModel,
                            userEmail = currentUser?.email ?: currentAuth.user?.email,
                            intentVersion = intentVersion
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedNearGridContent(
    viewModel: NearGridViewModel,
    authViewModel: AuthViewModel,
    userEmail: String?,
    intentVersion: Int
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cells by viewModel.cells.collectAsStateWithLifecycle()
    val currentLocation by viewModel.currentLocation.collectAsStateWithLifecycle()
    val posts by viewModel.filteredPosts.collectAsStateWithLifecycle()
    val topIntentMatches by viewModel.topIntentMatches.collectAsStateWithLifecycle()
    val issues by viewModel.issues.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val chatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val geohashMessages by viewModel.geohashMessages.collectAsStateWithLifecycle()
    val activeCommentsPost by viewModel.activePostForComments.collectAsStateWithLifecycle()
    val postComments by viewModel.activePostComments.collectAsStateWithLifecycle()
    val nearbyNeighbors by viewModel.nearbyNeighbors.collectAsStateWithLifecycle()
    val updateInfo by viewModel.updateInfo.collectAsStateWithLifecycle()
    val isUpdateBannerDismissed by viewModel.isUpdateBannerDismissed.collectAsStateWithLifecycle()

    var showCellPickerDialog by remember { mutableStateOf(false) }
    var showOnboarding by remember { mutableStateOf(false) }

    // GPS Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            viewModel.enableGpsAndRefresh()
        }
    }

    // Notification Permission Launcher (Android 13+)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Notification permission result */ }

    val activity = context.findValidActivity()

    LaunchedEffect(Unit) {
        val hasLocationPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasLocationPermission) {
            viewModel.refreshDeviceLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Handle deep link notification click to open corresponding conversation directly
    LaunchedEffect(intentVersion, activity?.intent, conversations) {
        val convId = activity?.intent?.getStringExtra(com.example.util.ChatNotificationManager.EXTRA_CONVERSATION_ID)
        if (!convId.isNullOrBlank()) {
            val matchingConv = conversations.find { it.id == convId }
            if (matchingConv != null) {
                viewModel.openConversation(matchingConv)
                activity.intent?.removeExtra(com.example.util.ChatNotificationManager.EXTRA_CONVERSATION_ID)
            }
        }
    }

    val onToggleGps = {
        if (uiState.gpsModeEnabled) {
            viewModel.toggleGpsMode()
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                viewModel.toggleGpsMode()
            } else {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    // Full-screen Onboarding experience if active
    if (showOnboarding) {
        OnboardingScreen(
            onFinish = { showOnboarding = false }
        )
        return
    }

    // Predictive Back Handling
    BackHandler(
        enabled = uiState.showChatSettingsScreen ||
            uiState.showAppSettingsScreen ||
            uiState.showGridQrScreen ||
            uiState.showUserProfileEditor ||
            uiState.showProfileScreen ||
            uiState.activeConversation != null ||
            uiState.currentDestination != NavigationDestination.NEARBY
    ) {
        if (uiState.showChatSettingsScreen) {
            viewModel.closeChatSettings()
        } else if (uiState.showAppSettingsScreen) {
            viewModel.closeAppSettings()
        } else if (uiState.showGridQrScreen) {
            viewModel.closeGridQrScreen()
        } else if (uiState.showUserProfileEditor) {
            viewModel.closeUserProfileEditor()
        } else if (uiState.showProfileScreen) {
            viewModel.closeProfileScreen()
        } else if (uiState.activeConversation != null) {
            viewModel.closeConversation()
        } else if (uiState.currentDestination != NavigationDestination.NEARBY) {
            viewModel.setDestination(NavigationDestination.NEARBY)
        }
    }

    // Full-screen Grid QR Code Pass & Invitation Screen
    if (uiState.showGridQrScreen) {
        GridQrInviteScreen(
            currentCell = uiState.selectedCell,
            currentGeohash = uiState.currentGeohash,
            userNickname = uiState.userNickname,
            onBackClick = { viewModel.closeGridQrScreen() },
            onOpenScanner = { viewModel.openQrScannerDialog() }
        )
        return
    }

    // Full-screen App Settings & Customization Hub
    if (uiState.showAppSettingsScreen) {
        AppSettingsScreen(
            appSettings = uiState.appSettings,
            storageUsage = uiState.storageUsage,
            supportTicketStatus = uiState.supportTicketStatus,
            onUpdateSettings = { viewModel.updateAppSettings(it) },
            onTrimCacheNow = { viewModel.trimCacheNow() },
            onSubmitSupportTicket = { cat, msg -> viewModel.submitSupportTicket(cat, msg) },
            onClearSupportStatus = { viewModel.clearSupportTicketStatus() },
            onBack = { viewModel.closeAppSettings() }
        )
        return
    }

    // Full-screen User Profile & Privacy settings editor
    if (uiState.showUserProfileEditor) {
        UserProfileScreen(
            currentNickname = uiState.userNickname,
            currentHandle = uiState.userHandle,
            currentBio = uiState.userBio,
            currentAvatarUri = uiState.avatarUri,
            currentPresetIndex = uiState.avatarPresetIndex,
            currentPrivacyRadius = uiState.neighborhoodPrivacyRadiusMeters,
            currentFuzzyCoords = uiState.fuzzyCoordinateOffset,
            currentIncognito = uiState.incognitoGridPresence,
            currentAllowDMs = uiState.allowProximityMessaging,
            currentLocationPrecision = uiState.locationPrecision,
            currentHideOnlineStatus = uiState.hideOnlineStatus,
            currentHideExactDistance = uiState.hideExactDistance,
            blockedUserIds = uiState.blockedUserIds,
            onUnblockUser = { viewModel.unblockUser(it) },
            currentCell = uiState.selectedCell,
            onSaveProfile = { nick, handle, bio, uri, preset, radius, fuzzy, incognito, allowDMs, precision, hideOnline, hideDist ->
                viewModel.updateUserProfile(
                    nickname = nick,
                    handle = handle,
                    bio = bio,
                    avatarUri = uri,
                    avatarPresetIndex = preset,
                    privacyRadiusMeters = radius,
                    fuzzyCoords = fuzzy,
                    incognito = incognito,
                    allowDMs = allowDMs,
                    locationPrecision = precision,
                    hideOnlineStatus = hideOnline,
                    hideExactDistance = hideDist
                )
            },
            onBack = { viewModel.closeUserProfileEditor() },
            onOpenSettings = { viewModel.openAppSettings() },
            updateInfo = updateInfo,
            onCheckForUpdates = { viewModel.checkForUpdates(isManual = true) }
        )
        return
    }

    // Full-screen Chat Settings, Privacy & Theme Screen
    if (uiState.showChatSettingsScreen) {
        ChatSettingsScreen(
            readReceiptsEnabled = uiState.readReceiptsEnabled,
            showLastSeen = uiState.showLastSeen,
            messageRequestPolicy = uiState.messageRequestPolicy,
            chatWallpaper = uiState.chatWallpaper,
            chatBubbleTheme = uiState.chatBubbleTheme,
            blockedUserIds = uiState.blockedUserIds,
            allUsers = allUsers,
            onToggleReadReceipts = { viewModel.updateChatPreferences(readReceiptsEnabled = it) },
            onToggleShowLastSeen = { viewModel.updateChatPreferences(showLastSeen = it) },
            onChangeRequestPolicy = { viewModel.updateChatPreferences(messageRequestPolicy = it) },
            onChangeWallpaper = { viewModel.updateChatPreferences(chatWallpaper = it) },
            onChangeBubbleTheme = { viewModel.updateChatPreferences(chatBubbleTheme = it) },
            onUnblockUser = { viewModel.unblockUser(it) },
            onBack = { viewModel.closeChatSettings() }
        )
        return
    }

    // Active conversation view
    val activeConv = uiState.activeConversation
    if (activeConv != null) {
        val otherUid = activeConv.participantIds.firstOrNull { it != viewModel.currentUserId }
        val otherProfile = otherUid?.let { uid -> allUsers.find { it.userId == uid } }
        ConversationChatView(
            conversation = activeConv,
            messages = chatMessages,
            onSendMessage = { text, isMeetingPoint, meetingPoint, replyTo ->
                viewModel.sendMessageToActive(
                    text = text,
                    isMeetingPoint = isMeetingPoint,
                    meetingPoint = meetingPoint,
                    replyTo = replyTo,
                    locationLabel = meetingPoint
                )
            },
            onEditMessage = { messageId, newText, isLatest ->
                viewModel.editChatMessage(activeConv.id, messageId, newText, isLatest)
            },
            onUnsendMessage = { messageId, isLatest ->
                viewModel.unsendChatMessage(activeConv.id, messageId, isLatest)
            },
            onDeleteMessage = { messageId ->
                viewModel.deleteChatMessage(activeConv.id, messageId)
            },
            onToggleReaction = { message, emoji ->
                viewModel.toggleMessageReaction(activeConv.id, message, emoji)
            },
            onToggleStar = { message ->
                viewModel.toggleMessageStar(activeConv.id, message)
            },
            onForwardMessage = { message, targetConv ->
                viewModel.forwardChatMessage(message, targetConv)
            },
            onSendPhoto = { uriString, caption, replyTo ->
                viewModel.sendPhotoToActive(uriString, caption, replyTo)
            },
            onSendVoiceNote = { filePath, durationSec, audioBase64, waveform, replyTo ->
                viewModel.sendVoiceNoteToActive(filePath, durationSec, audioBase64, waveform, replyTo)
            },
            onTypingChanged = { isTyping ->
                viewModel.updateActiveTypingStatus(isTyping)
            },
            onMarkRead = { unreadMessages ->
                viewModel.markActiveConversationRead(unreadMessages)
            },
            onTogglePin = { viewModel.togglePinConversation(activeConv) },
            onToggleMute = { viewModel.toggleMuteConversation(activeConv) },
            onToggleArchive = { viewModel.toggleArchiveConversation(activeConv) },
            onAcceptRequest = { viewModel.acceptMessageRequest(activeConv) },
            onDeclineRequest = { viewModel.declineMessageRequest(activeConv) },
            onChangeWallpaper = { wallpaperId ->
                viewModel.updateConversationWallpaper(activeConv.id, wallpaperId)
            },
            onBlockOrUnblock = { targetUid ->
                if (uiState.blockedUserIds.contains(targetUid)) {
                    viewModel.unblockUser(targetUid)
                } else {
                    viewModel.blockUser(targetUid)
                }
            },
            onReportUser = { targetUid, targetName, reason, notes ->
                viewModel.reportUser(targetUid, targetName, reason, notes)
            },
            allConversations = conversations,
            currentUserId = viewModel.currentUserId,
            otherUserProfile = otherProfile,
            blockedUserIds = uiState.blockedUserIds,
            readReceiptsEnabled = uiState.readReceiptsEnabled,
            defaultWallpaperId = uiState.chatWallpaper,
            bubbleThemeId = uiState.chatBubbleTheme,
            onBack = { viewModel.closeConversation() }
        )
        return
    }

    val userInitials = remember(uiState.userNickname) {
        uiState.userNickname
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "NG" }
    }

    // Full-screen Resident Profile & Privacy Hub accessed from top-bar resident avatar
    if (uiState.showProfileScreen) {
        ProfileScreen(
            currentCell = uiState.selectedCell,
            discoveryRadiusMeters = uiState.discoveryRadiusMeters,
            gpsEnabled = uiState.gpsModeEnabled,
            onRadiusChange = { viewModel.setDiscoveryRadius(it) },
            onGpsToggle = onToggleGps,
            onReplayOnboarding = {
                viewModel.closeProfileScreen()
                showOnboarding = true
            },
            userNickname = uiState.userNickname,
            userHandle = uiState.userHandle,
            userBio = uiState.userBio,
            avatarUri = uiState.avatarUri,
            avatarPresetIndex = uiState.avatarPresetIndex,
            incognitoGridPresence = uiState.incognitoGridPresence,
            allowProximityMessaging = uiState.allowProximityMessaging,
            hideExactDistance = uiState.hideExactDistance,
            locationPrecision = uiState.locationPrecision,
            blockedUserIds = uiState.blockedUserIds,
            onToggleIncognito = { viewModel.toggleIncognitoPresence() },
            onToggleAllowDMs = { viewModel.toggleAllowProximityMessaging() },
            onToggleHideExactDistance = { viewModel.toggleHideExactDistance() },
            onSetLocationPrecision = { viewModel.setLocationPrecision(it) },
            onSaveProfile = { nick, handle, bio, uri, preset, radius ->
                viewModel.updateUserProfile(
                    nickname = nick,
                    handle = handle,
                    bio = bio,
                    avatarUri = uri,
                    avatarPresetIndex = preset,
                    privacyRadiusMeters = radius,
                    fuzzyCoords = uiState.fuzzyCoordinateOffset,
                    incognito = uiState.incognitoGridPresence,
                    allowDMs = uiState.allowProximityMessaging,
                    locationPrecision = uiState.locationPrecision,
                    hideOnlineStatus = uiState.hideOnlineStatus,
                    hideExactDistance = uiState.hideExactDistance
                )
            },
            onUnblockUser = { viewModel.unblockUser(it) },
            onEditProfile = { viewModel.openUserProfileEditor() },
            onOpenGridQrScreen = { viewModel.openGridQrScreen() },
            onOpenSettings = { viewModel.openAppSettings() },
            onResetToFreshGrid = { viewModel.resetToFreshGrid() },
            userEmail = userEmail,
            onSignOut = {
                authViewModel.signOut(context) {
                    viewModel.prepareForSignOut()
                }
            },
            onBack = { viewModel.closeProfileScreen() }
        )
        return
    }

    val backdrop = rememberLayerBackdrop()

    // Edge-to-edge 4-tab host layered behind the floating Liquid Glass capsule dock
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundCanvas)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
        ) {
            when (uiState.currentDestination) {
                NavigationDestination.NEARBY -> {
                    HomeScreen(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = { viewModel.refreshGridData() },
                        currentCell = uiState.selectedCell,
                        discoveryRadiusMeters = uiState.discoveryRadiusMeters,
                        gpsEnabled = uiState.gpsModeEnabled,
                        isLocating = uiState.isLocating,
                        currentGeohash = uiState.currentGeohash,
                        latitude = uiState.currentLocation?.latitude ?: uiState.selectedCell?.centerLat ?: 0.0,
                        longitude = uiState.currentLocation?.longitude ?: uiState.selectedCell?.centerLng ?: 0.0,
                        localityName = uiState.currentLocation?.displayAreaName ?: uiState.selectedCell?.name ?: "",
                        isPostingGeohashMessage = uiState.isPostingGeohashMessage,
                        geohashPostStatus = uiState.geohashPostStatus,
                        geohashMessages = geohashMessages,
                        onRefreshLocation = { viewModel.refreshGridData() },
                        onPostGeohashMessage = { viewModel.postGeohashMessage(it) },
                        onDismissGeohashStatus = { viewModel.clearGeohashPostStatus() },
                        posts = posts,
                        notices = notices,
                        issues = issues,
                        topIntentMatches = topIntentMatches,
                        selectedFilterType = uiState.postFilterType,
                        selectedCategory = uiState.selectedCategory,
                        onCellClick = { showCellPickerDialog = true },
                        onGpsToggle = onToggleGps,
                        onOpenMapClick = { viewModel.setDestination(NavigationDestination.MAP) },
                        onOpenActivityClick = { viewModel.setDestination(NavigationDestination.ACTIVITY) },
                        onShowQrClick = { uiState.selectedCell?.let { viewModel.showCellQrDialog(it) } },
                        onScanQrClick = { viewModel.openQrScannerDialog() },
                        onProfileClick = { viewModel.openProfileScreen() },
                        userInitials = userInitials,
                        onRadiusChange = { viewModel.setDiscoveryRadius(it) },
                        onFilterChange = { viewModel.setPostFilter(it) },
                        onCategoryChange = { viewModel.setCategoryFilter(it) },
                        onConnectPost = { viewModel.connectFromPost(it) },
                        onToggleUpvote = { viewModel.togglePostUpvote(it) },
                        onOpenComments = { viewModel.openPostComments(it) },
                        onToggleIssueUpvote = { viewModel.toggleIssueUpvote(it) },
                        onUpdateIssueStatus = { id, status, volunteer ->
                            viewModel.updateIssueStatus(id, status, volunteer)
                        },
                        onAdvanceIssueStatus = { viewModel.claimAndAdvanceIssue(it) },
                        onContactIssueReporter = { viewModel.connectFromIssue(it) },
                        currentUserId = viewModel.currentUserId,
                        onEditPost = { post, title, desc, category, urgency ->
                            viewModel.editPost(post.id, title, desc, category, urgency)
                        },
                        onDeletePost = { post ->
                            viewModel.deletePost(post.id)
                        },
                        onOpenCreateDialog = { viewModel.openCreateDialog(it) },
                        updateInfo = updateInfo,
                        isUpdateBannerDismissed = isUpdateBannerDismissed,
                        onDismissUpdateBanner = { viewModel.dismissUpdateBanner() },
                        nearbyNeighborsCount = nearbyNeighbors.size
                    )
                }

                NavigationDestination.MAP -> {
                    RealtimeMapScreen(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = { viewModel.refreshGridData() },
                        userLocation = currentLocation,
                        currentCell = uiState.selectedCell,
                        discoveryRadiusMeters = uiState.discoveryRadiusMeters,
                        nearbyNeighbors = nearbyNeighbors,
                        posts = posts,
                        issues = issues,
                        onRadiusChange = { viewModel.setDiscoveryRadius(it) },
                        onStartChatWithNeighbor = { viewModel.connectWithNeighbor(it) },
                        onBlockNeighbor = { viewModel.blockUser(it) },
                        onReportNeighbor = { targetUid, name, reason, notes ->
                            viewModel.reportUser(targetUid, name, reason, notes)
                        },
                        onPostClick = { viewModel.connectFromPost(it) },
                        onIssueClick = {
                            viewModel.setDestination(NavigationDestination.ACTIVITY)
                        },
                        onToggleIssueUpvote = { viewModel.toggleIssueUpvote(it) },
                        onAdvanceIssueStatus = { viewModel.claimAndAdvanceIssue(it) },
                        onProfileClick = { viewModel.openProfileScreen() },
                        userInitials = userInitials
                    )
                }

                NavigationDestination.ACTIVITY -> {
                    ActivityScreen(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = { viewModel.refreshGridData() },
                        issues = issues,
                        posts = posts,
                        currentUserId = viewModel.currentUserId,
                        userInitials = userInitials,
                        onProfileClick = { viewModel.openProfileScreen() },
                        onToggleIssueUpvote = { viewModel.toggleIssueUpvote(it) },
                        onAdvanceIssueStatus = { viewModel.claimAndAdvanceIssue(it) },
                        onContactIssueReporter = { viewModel.connectFromIssue(it) },
                        onConnectPost = { viewModel.connectFromPost(it) },
                        onResolvePost = { viewModel.resolvePost(it) },
                        onReopenPost = { viewModel.reopenPost(it) },
                        onOpenCreateDialog = { viewModel.openCreateDialog(it) }
                    )
                }

                NavigationDestination.INBOX -> {
                    InboxScreen(
                        conversations = conversations,
                        onSelectConversation = { viewModel.openConversation(it) },
                        currentUserId = viewModel.currentUserId,
                        allUsers = allUsers,
                        blockedUserIds = uiState.blockedUserIds,
                        readReceiptsEnabled = uiState.readReceiptsEnabled,
                        onStartChatWithUser = { viewModel.startChatWithUser(it) },
                        onTogglePin = { viewModel.togglePinConversation(it) },
                        onToggleArchive = { viewModel.toggleArchiveConversation(it) },
                        onToggleMute = { viewModel.toggleMuteConversation(it) },
                        onMarkUnread = { viewModel.markConversationUnread(it) },
                        onAcceptRequest = { viewModel.acceptMessageRequest(it) },
                        onDeclineRequest = { viewModel.declineMessageRequest(it) },
                        onBlockUser = { viewModel.blockUser(it) },
                        onReportUser = { targetUid, targetName, reason, notes ->
                            viewModel.reportUser(targetUid, targetName, reason, notes)
                        },
                        onOpenChatSettings = { viewModel.openChatSettings() },
                        onProfileClick = { viewModel.openProfileScreen() },
                        userInitials = userInitials
                    )
                }
            }
        }

        val inboxUnreadCount = remember(conversations, viewModel.currentUserId, uiState.blockedUserIds) {
            val uid = viewModel.currentUserId
            conversations.sumOf { conv ->
                val isArchived = conv.archivedBy.contains(uid)
                val isDeclined = conv.requestStatus == "DECLINED"
                val otherUid = conv.participantIds.firstOrNull { it != uid }
                val isBlocked = otherUid != null && uiState.blockedUserIds.contains(otherUid)
                if (isArchived || isDeclined || isBlocked) {
                    0
                } else {
                    val unread = (conv.unreadCounts[uid] ?: 0).coerceAtLeast(0)
                    val isIncomingPending = conv.requestStatus == "PENDING" && conv.requestedBy != uid
                    if (isIncomingPending && unread == 0) 1 else unread
                }
            }
        }

        LiquidGlassBottomBar(
            backdrop = backdrop,
            destinations = listOf(
                NavigationDestination.NEARBY,
                NavigationDestination.MAP,
                NavigationDestination.ACTIVITY,
                NavigationDestination.INBOX
            ),
            currentDestination = uiState.currentDestination,
            onSelectDestination = { viewModel.setDestination(it) },
            inboxBadgeCount = inboxUnreadCount,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }

    // Modal Sheet for choosing neighborhood coordinate cells
    if (showCellPickerDialog) {
        CellPickerDialog(
            cells = cells,
            currentCell = uiState.selectedCell,
            onSelectCell = { viewModel.selectCell(it) },
            onShowCellQr = { cell ->
                viewModel.showCellQrDialog(cell)
            },
            onScanQrClick = {
                viewModel.openQrScannerDialog()
            },
            onDismiss = { showCellPickerDialog = false }
        )
    }

    // Modal Dialog for QR Code cell invitations
    val qrCell = uiState.selectedQrCell
    if (qrCell != null) {
        GeohashQrInviteDialog(
            cell = qrCell,
            onDismiss = { viewModel.dismissCellQrDialog() }
        )
    }

    // Modal Dialog for QR Code scanner
    if (uiState.showQrScannerDialog) {
        QrCodeScannerDialog(
            sampleCells = cells,
            onScannedGeohash = { geohash ->
                viewModel.joinGridCellByCode(geohash)
            },
            onDismiss = { viewModel.closeQrScannerDialog() }
        )
    }

    // Modal Sheet for 1-step Safety Alert, Civic Issue, or Neighbor Help dispatch
    if (uiState.showCreateDialog) {
        CreateIntentSheet(
            initialType = uiState.createDialogInitialType,
            defaultAreaName = currentLocation?.displayAreaName ?: uiState.selectedCell?.name ?: "",
            onDismiss = { viewModel.closeCreateDialog() },
            onCreateNeed = { title, desc, cat, urg, exp, uris, types ->
                viewModel.createNeed(title, desc, cat, urg, exp, uris, types)
            },
            onCreateOffer = { title, desc, cat, exp, uris, types ->
                viewModel.createOffer(title, desc, cat, exp, uris, types)
            },
            onCreateIssue = { title, desc, loc, cat, uris, types ->
                viewModel.createIssue(title, desc, loc, cat, uris, types)
            },
            onCreateMeetup = { title, desc, cat, hours, uris, types ->
                viewModel.createMeetup(title, desc, cat, hours, uris, types)
            }
        )
    }

    // Modal Sheet for Threaded Post Comments
    val activeCommentsPostVal = activeCommentsPost
    if (activeCommentsPostVal != null) {
        PostCommentsSheet(
            post = activeCommentsPostVal,
            comments = postComments,
            onSendComment = { text, parentId ->
                viewModel.sendPostComment(text, parentId)
            },
            onDismiss = { viewModel.closePostComments() }
        )
    }
}

@Composable
private fun AuthInitializingScreen(
    subtitle: String = "Restoring your verified session..."
) {
    AuraMeshBackground(
        variant = AuraVariant.COBALT,
        modifier = Modifier
            .fillMaxSize()
            .testTag("auth_initializing_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NearGridBrandMark(size = 56.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "NearGrid",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = PureWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 13.sp,
                color = MutedSlate
            )
            Spacer(modifier = Modifier.height(20.dp))
            CircularProgressIndicator(
                color = CobaltGlow,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
internal fun AuthenticatedRecoveryScreen(
    errorMessage: String,
    onRetry: () -> Unit,
    onSignOut: () -> Unit
) {
    AuraMeshBackground(
        variant = AuraVariant.COBALT,
        modifier = Modifier
            .fillMaxSize()
            .testTag("authenticated_recovery_screen")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            DarkGlassCard(
                cornerRadius = 26.dp,
                modifier = Modifier.widthIn(max = 520.dp)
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
                            .border(1.dp, FieryCoral.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Setup recovery alert",
                            tint = FieryCoralGlow,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Couldn't Open Your Block",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = PureWhite,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = errorMessage,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MutedSlate,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("recovery_error_message")
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    PillPrimaryButton(
                        text = "Retry Setup",
                        icon = Icons.Default.Refresh,
                        onClick = onRetry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("retry_startup_button")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GlassSecondaryPillButton(
                        text = "Sign Out",
                        icon = Icons.AutoMirrored.Filled.Logout,
                        onClick = onSignOut,
                        height = 48.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recovery_sign_out_button")
                    )
                }
            }
        }
    }
}
