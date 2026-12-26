package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.ChatMessage
import com.example.data.model.Conversation
import com.example.data.model.UserProfile
import com.example.data.remote.FirebaseBootstrap
import com.example.ui.NavigationDestination
import com.example.ui.components.CHAT_WALLPAPER_PRESETS
import com.example.ui.components.ChatThemeMiniPreview
import com.example.ui.components.ConversationChatView
import com.example.ui.components.LiquidGlassBottomBar
import com.example.ui.screens.ChatSettingsScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.theme.NearGridTheme
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
class MessagingUpgradeComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        FirebaseBootstrap.ensureInitialized(context)
    }

    @Test
    fun inboxScreen_filtersTabsSearchAndAcceptsRequest() {
        val pinnedConv = Conversation(
            id = "conv_pinned",
            participantIds = listOf("me", "u1"),
            participantNames = listOf("Me", "Maya Chen"),
            participantName = "Maya Chen",
            relatedPostTitle = "Power outage check",
            relatedPostType = "NEED",
            lastMessage = "Still dark on Maple St",
            lastMessageTime = System.currentTimeMillis() - 60_000L,
            pinnedBy = listOf("me"),
            unreadCounts = mapOf("me" to 2)
        )
        val archivedConv = Conversation(
            id = "conv_archived",
            participantIds = listOf("me", "u2"),
            participantNames = listOf("Me", "Leo Park"),
            participantName = "Leo Park",
            relatedPostTitle = "Ladder return",
            relatedPostType = "OFFER",
            lastMessage = "All sorted, thanks!",
            lastMessageTime = System.currentTimeMillis() - 120_000L,
            archivedBy = listOf("me")
        )
        val requestConv = Conversation(
            id = "conv_request",
            participantIds = listOf("me", "u3"),
            participantNames = listOf("Me", "Sam Rivera"),
            participantName = "Sam Rivera",
            relatedPostTitle = "Direct Message",
            relatedPostType = "DM",
            lastMessage = "Hi neighbor, new to block B",
            lastMessageTime = System.currentTimeMillis() - 30_000L,
            requestStatus = "PENDING",
            requestedBy = "u3"
        )
        var acceptedId: String? = null
        var declinedId: String? = null
        var settingsOpened = false

        composeTestRule.setContent {
            NearGridTheme {
                InboxScreen(
                    conversations = listOf(pinnedConv, archivedConv, requestConv),
                    currentUserId = "me",
                    allUsers = listOf(
                        UserProfile(
                            userId = "u1",
                            displayName = "Maya Chen",
                            isOnline = true
                        )
                    ),
                    onSelectConversation = {},
                    onAcceptRequest = { acceptedId = it.id },
                    onDeclineRequest = { declinedId = it.id },
                    onOpenChatSettings = { settingsOpened = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Default All tab shows active non-archived non-request thread
        composeTestRule.onNodeWithTag("conversation_item_conv_pinned").assertIsDisplayed()
        composeTestRule.onNodeWithTag("conversation_item_conv_archived").assertDoesNotExist()
        composeTestRule.onNodeWithTag("conversation_item_conv_request").assertDoesNotExist()

        // Pinned tab shows pinned conversation
        composeTestRule.onNodeWithTag("inbox_filter_pinned").performClick()
        composeTestRule.onNodeWithTag("conversation_item_conv_pinned").assertIsDisplayed()

        // Archived tab shows archived conversation
        composeTestRule.onNodeWithTag("inbox_filter_archived").performClick()
        composeTestRule.onNodeWithTag("conversation_item_conv_archived").assertIsDisplayed()

        // Requests tab supports inline Accept & Decline
        composeTestRule.onNodeWithTag("inbox_filter_requests").performClick()
        composeTestRule.onNodeWithTag("conversation_item_conv_request").assertIsDisplayed()
        composeTestRule.onNodeWithTag("accept_request_conv_request").performClick()
        assertEquals("conv_request", acceptedId)
        composeTestRule.onNodeWithTag("decline_request_conv_request").performClick()
        assertEquals("conv_request", declinedId)

        // Search expands and filters threads
        composeTestRule.onNodeWithTag("inbox_filter_all").performClick()
        composeTestRule.onNodeWithTag("inbox_search_toggle").performClick()
        composeTestRule.onNodeWithTag("inbox_search_input").performTextInput("NoMatchQuery")
        composeTestRule.onNodeWithTag("conversation_item_conv_pinned").assertDoesNotExist()

        // Chat Settings button fires callback
        composeTestRule.onNodeWithTag("inbox_chat_settings_button").performClick()
        assertTrue(settingsOpened)
    }

    @Test
    fun conversationChatView_rendersRichMessagesTypingAndAcceptsRequest() {
        val now = System.currentTimeMillis()
        val conv = Conversation(
            id = "conv_rich",
            participantIds = listOf("me", "u1"),
            participantNames = listOf("Me", "Maya Chen"),
            participantName = "Maya Chen",
            relatedPostTitle = "Streetlight Outage",
            relatedPostType = "ISSUE",
            lastMessage = "Checking now",
            typingAtBy = mapOf("u1" to now),
            requestStatus = "PENDING",
            requestedBy = "u1"
        )
        val msgs = listOf(
            ChatMessage(
                id = "m1",
                conversationId = "conv_rich",
                senderId = "u1",
                senderName = "Maya Chen",
                text = "Is the lamp near Oak Park still out?",
                timestamp = now - 60_000L,
                isFromCurrentUser = false,
                reactions = mapOf("me" to "👍"),
                starredBy = listOf("me")
            ),
            ChatMessage(
                id = "m2",
                conversationId = "conv_rich",
                senderId = "me",
                senderName = "Me",
                text = "Yes, I logged an update!",
                timestamp = now - 30_000L,
                isFromCurrentUser = true,
                replyToMessageId = "m1",
                replyToSenderName = "Maya Chen",
                replyToPreview = "Is the lamp near Oak Park still out?",
                isEdited = true,
                readBy = listOf("u1")
            ),
            ChatMessage(
                id = "m3",
                conversationId = "conv_rich",
                senderId = "u1",
                senderName = "Maya Chen",
                text = "",
                timestamp = now - 10_000L,
                isFromCurrentUser = false,
                isUnsent = true
            )
        )
        var reactedEmoji: String? = null
        var acceptedRequest = false

        composeTestRule.setContent {
            NearGridTheme {
                ConversationChatView(
                    conversation = conv,
                    messages = msgs,
                    currentUserId = "me",
                    onSendMessage = { _, _, _, _ -> },
                    onToggleReaction = { _, emoji -> reactedEmoji = emoji },
                    onAcceptRequest = { acceptedRequest = true },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("chat_bubble_m1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reply_quote_m2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reaction_pill_m1_👍").assertIsDisplayed()
        composeTestRule.onNodeWithText("Edited •").assertIsDisplayed()
        composeTestRule.onNodeWithText("This message was unsent").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_typing_indicator").assertIsDisplayed()

        // Tapping reaction pill toggles reaction
        composeTestRule.onNodeWithTag("reaction_pill_m1_👍").performClick()
        assertEquals("👍", reactedEmoji)

        // Message request banner accept action works
        composeTestRule.onNodeWithTag("chat_accept_request_button").performClick()
        assertTrue(acceptedRequest)
    }

    @Test
    fun chatSettingsScreen_togglesSwitchesIndependentlyAndSelectsThemes() {
        var readReceipts by mutableStateOf(true)
        var showLastSeen by mutableStateOf(true)
        var requestPolicy by mutableStateOf("EVERYONE")
        var wallpaper by mutableStateOf("OBSIDIAN_MESH")
        var bubbleTheme by mutableStateOf("ELECTRIC_COBALT")
        var unblockedUid: String? = null

        composeTestRule.setContent {
            NearGridTheme {
                ChatSettingsScreen(
                    readReceiptsEnabled = readReceipts,
                    showLastSeen = showLastSeen,
                    messageRequestPolicy = requestPolicy,
                    chatWallpaper = wallpaper,
                    chatBubbleTheme = bubbleTheme,
                    blockedUserIds = listOf("blocked_1"),
                    allUsers = listOf(UserProfile(userId = "blocked_1", displayName = "Blocked Neighbor")),
                    onToggleReadReceipts = { readReceipts = it },
                    onToggleShowLastSeen = { showLastSeen = it },
                    onChangeRequestPolicy = { requestPolicy = it },
                    onChangeWallpaper = { wallpaper = it },
                    onChangeBubbleTheme = { bubbleTheme = it },
                    onUnblockUser = { unblockedUid = it },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Only tapping the switch itself toggles it (clicking label text does nothing)
        composeTestRule.onNodeWithText("Read Receipts").performClick()
        assertTrue(readReceipts)
        composeTestRule.onNodeWithTag("chat_read_receipts_switch").assertIsOn().performClick()
        assertFalse(readReceipts)
        composeTestRule.onNodeWithTag("chat_read_receipts_switch").assertIsOff()

        composeTestRule.onNodeWithTag("chat_last_seen_switch").assertIsOn().performClick()
        assertFalse(showLastSeen)

        // Switch message request policy
        composeTestRule.onNodeWithTag("request_policy_neighbors_only").performClick()
        assertEquals("NEIGHBORS_ONLY", requestPolicy)

        // Select wallpaper & bubble theme presets
        composeTestRule.onNodeWithTag("chat_wallpaper_emerald_night").performScrollTo().performClick()
        assertEquals("EMERALD_NIGHT", wallpaper)

        composeTestRule.onNodeWithTag("chat_bubble_theme_emerald_mint").performScrollTo().performClick()
        assertEquals("EMERALD_MINT", bubbleTheme)

        // Unblock neighbor action
        composeTestRule.onNodeWithTag("unblock_user_blocked_1").performScrollTo().performClick()
        assertEquals("blocked_1", unblockedUid)
    }

    @Test
    fun chatDoodleBackground_rendersAcrossAllWallpapersAndMiniPreview() {
        var activeWallpaper by mutableStateOf(CHAT_WALLPAPER_PRESETS.first().id)

        composeTestRule.setContent {
            NearGridTheme {
                ChatThemeMiniPreview(
                    wallpaperId = activeWallpaper,
                    bubbleThemeId = "ELECTRIC_COBALT"
                )
            }
        }

        CHAT_WALLPAPER_PRESETS.forEach { preset ->
            activeWallpaper = preset.id
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("chat_doodle_background").assertIsDisplayed()
        }
    }

    @Test
    fun conversationChatView_swipeRightTriggersReplyBar() {
        val now = System.currentTimeMillis()
        val conv = Conversation(
            id = "conv_swipe",
            participantIds = listOf("me", "u1"),
            participantNames = listOf("Me", "Maya Chen"),
            participantName = "Maya Chen",
            relatedPostTitle = "Park Gate",
            relatedPostType = "NEED",
            lastMessage = "Meet at 5?"
        )
        val msg = ChatMessage(
            id = "ms1",
            conversationId = "conv_swipe",
            senderId = "u1",
            senderName = "Maya Chen",
            text = "Meet at the north park gate at 5pm?",
            timestamp = now,
            isFromCurrentUser = false
        )

        composeTestRule.setContent {
            NearGridTheme {
                ConversationChatView(
                    conversation = conv,
                    messages = listOf(msg),
                    currentUserId = "me",
                    onSendMessage = { _, _, _, _ -> },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("composer_context_bar").assertDoesNotExist()

        composeTestRule.onNodeWithTag("chat_bubble_ms1").performTouchInput {
            swipeRight(startX = left + 20f, endX = left + 360f, durationMillis = 250L)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("composer_context_bar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Replying to Maya Chen").assertIsDisplayed()
    }

    @Test
    fun liquidGlassBottomBar_showsLiveUnreadBadgeAndCapsAt99Plus() {
        var unreadCount by mutableStateOf(0)

        composeTestRule.setContent {
            NearGridTheme {
                val backdrop = rememberLayerBackdrop()
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(backdrop)
                            .background(Color.Black)
                    )
                    LiquidGlassBottomBar(
                        backdrop = backdrop,
                        destinations = listOf(
                            NavigationDestination.NEARBY,
                            NavigationDestination.MAP,
                            NavigationDestination.ACTIVITY,
                            NavigationDestination.INBOX
                        ),
                        currentDestination = NavigationDestination.NEARBY,
                        onSelectDestination = {},
                        inboxBadgeCount = unreadCount,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("inbox_dock_badge").assertDoesNotExist()

        unreadCount = 4
        composeTestRule.mainClock.advanceTimeBy(450L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("inbox_dock_badge", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("4", useUnmergedTree = true).assertIsDisplayed()

        unreadCount = 142
        composeTestRule.mainClock.advanceTimeBy(200L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("99+", useUnmergedTree = true).assertIsDisplayed()

        unreadCount = 0
        composeTestRule.mainClock.advanceTimeBy(450L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("inbox_dock_badge", useUnmergedTree = true).assertDoesNotExist()
    }
}
