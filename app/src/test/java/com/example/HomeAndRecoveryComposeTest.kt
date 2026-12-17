package com.example

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CommunityIssue
import com.example.data.model.GridCell
import com.example.data.model.NeighborPost
import com.example.data.remote.FirebaseBootstrap
import com.example.ui.NavigationDestination
import com.example.ui.components.CreateIntentSheet
import com.example.ui.components.LiquidGlassBottomBar
import com.example.ui.components.LiquidGlassSwitch
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NearbyControlsBar
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.NearGridTheme
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
class HomeAndRecoveryComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        FirebaseBootstrap.ensureInitialized(context)
    }

    @Test
    fun homeScreen_composesWithoutSelfReferentialBackdropCrash() {
        composeTestRule.setContent {
            NearGridTheme {
                HomeScreen(
                    currentCell = GridCell(
                        id = "cell_test",
                        name = "Downtown Sector",
                        code = "#GPS-11.93,79.83",
                        activeNeighborsCount = 3,
                        openNeedsCount = 1,
                        openOffersCount = 1,
                        centerLat = 11.93,
                        centerLng = 79.83
                    ),
                    discoveryRadiusMeters = 1000,
                    gpsEnabled = true,
                    latitude = 11.93,
                    longitude = 79.83,
                    localityName = "Downtown Sector",
                    posts = emptyList(),
                    topIntentMatches = emptyList(),
                    selectedFilterType = "ALL",
                    selectedCategory = "ALL",
                    onCellClick = {},
                    onGpsToggle = {},
                    onProfileClick = {},
                    onRadiusChange = {},
                    onFilterChange = {},
                    onCategoryChange = {},
                    onConnectPost = {},
                    onOpenCreateDialog = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_filter_menu_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_profile_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("watch_chip_safety").assertIsDisplayed()
        composeTestRule.onNodeWithTag("fab_create_post").assertIsDisplayed()
    }

    @Test
    fun homeScreen_burgerSortAndFilterSheetOpensAndSwitchesModesWithoutCrash() {
        var selectedFilter by mutableStateOf("ALL")
        var selectedCategory by mutableStateOf("ALL")
        var selectedRadius by mutableIntStateOf(1000)

        composeTestRule.setContent {
            NearGridTheme {
                HomeScreen(
                    currentCell = GridCell(
                        id = "cell_test",
                        name = "Downtown Sector",
                        code = "#GPS-11.93,79.83",
                        activeNeighborsCount = 3,
                        openNeedsCount = 1,
                        openOffersCount = 1,
                        centerLat = 11.93,
                        centerLng = 79.83
                    ),
                    discoveryRadiusMeters = selectedRadius,
                    gpsEnabled = true,
                    latitude = 11.93,
                    longitude = 79.83,
                    localityName = "Downtown Sector",
                    posts = emptyList(),
                    topIntentMatches = emptyList(),
                    selectedFilterType = selectedFilter,
                    selectedCategory = selectedCategory,
                    onCellClick = {},
                    onGpsToggle = {},
                    onRadiusChange = { selectedRadius = it },
                    onFilterChange = { selectedFilter = it },
                    onCategoryChange = { selectedCategory = it },
                    onConnectPost = {},
                    onOpenCreateDialog = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_filter_menu_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_filter_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sort & Filter").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_mode_block").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_mode_nearby").assertIsDisplayed()

        // Selecting a watch scope updates state and closes the sheet cleanly
        composeTestRule.onNodeWithTag("filter_pill_safety").performClick()
        composeTestRule.waitForIdle()
        assertEquals("SAFETY", selectedFilter)
        composeTestRule.onNodeWithTag("home_filter_sheet").assertDoesNotExist()

        // Re-open the burger sheet and verify Reset & Closest First sort switching
        composeTestRule.onNodeWithTag("home_filter_menu_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("filter_reset_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_mode_nearby").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Closest Alerts & Help").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_mode_grid").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Nearby Watch").assertIsDisplayed()
    }

    @Test
    fun activityScreen_filtersLifecycleSegmentsAndAdvancesStates() {
        var advancedIssueId = ""
        var resolvedPostId = ""
        val sampleIssue = CommunityIssue(
            id = "issue_1",
            title = "Crosswalk Signal Dark",
            description = "Pedestrian beacon out at corner",
            category = "SAFETY",
            status = "REPORTED",
            locationSnippet = "4th Ave & Pine",
            reporterId = "user_me",
            reporterName = "Me"
        )
        val samplePost = NeighborPost(
            id = "post_1",
            userId = "user_me",
            authorName = "Me",
            authorCellId = "cell_test",
            type = "NEED",
            title = "Need cones for downed branch",
            description = "Blocking north lane",
            category = "HELP",
            urgency = "URGENT",
            status = "ACTIVE"
        )

        composeTestRule.setContent {
            NearGridTheme {
                ActivityScreen(
                    issues = listOf(sampleIssue),
                    posts = listOf(samplePost),
                    currentUserId = "user_me",
                    onToggleIssueUpvote = {},
                    onAdvanceIssueStatus = { advancedIssueId = it.id },
                    onConnectPost = {},
                    onResolvePost = { resolvedPostId = it },
                    onOpenCreateDialog = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("activity_tab_mine").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("advance_issue_issue_1").performClick()
        assertEquals("issue_1", advancedIssueId)

        composeTestRule.onNodeWithTag("resolve_post_post_1").performScrollTo().performClick()
        assertEquals("post_1", resolvedPostId)
    }

    @Test
    fun createIntentSheet_quickTemplateDispatchesAlertInOneStep() {
        var createdTitle = ""
        var createdLocation = ""
        var createdCategory = ""

        composeTestRule.setContent {
            NearGridTheme {
                CreateIntentSheet(
                    initialType = "ISSUE",
                    defaultAreaName = "4th Ave & Pine",
                    onDismiss = {},
                    onCreateNeed = { _, _, _, _, _, _, _ -> },
                    onCreateOffer = { _, _, _, _, _, _ -> },
                    onCreateIssue = { title, _, location, category, _, _ ->
                        createdTitle = title
                        createdLocation = location
                        createdCategory = category
                    }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_template_lighting").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("submit_action_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("Streetlight outage on corner", createdTitle)
        assertEquals("4th Ave & Pine", createdLocation)
        assertEquals("LIGHTING", createdCategory)
    }

    @Test
    fun communityScreen_burgerIssueFilterSheetOpensAndFiltersWithoutCrash() {
        composeTestRule.setContent {
            NearGridTheme {
                CommunityScreen(
                    notices = emptyList(),
                    issues = emptyList(),
                    onToggleUpvote = {},
                    onUpdateIssueStatus = { _, _, _ -> },
                    onOpenReportIssue = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Issue tracker (0)").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("community_filter_menu_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("community_filter_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Issue Status").assertIsDisplayed()
        composeTestRule.onNodeWithTag("issue_status_pill_reported").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("community_filter_sheet").assertDoesNotExist()
        composeTestRule.onNodeWithText("Showing: Reported").assertIsDisplayed()
    }

    @Test
    fun nearbyControlsBar_burgerFilterSheetOpensAndTogglesSortWithoutCrash() {
        var sortByDistance by mutableStateOf(true)
        var selectedType by mutableStateOf("ALL")

        composeTestRule.setContent {
            NearGridTheme {
                NearbyControlsBar(
                    selectedRadiusMeters = 3000,
                    onRadiusSelect = {},
                    selectedType = selectedType,
                    onTypeSelect = { selectedType = it },
                    onlyWithPhotos = false,
                    onTogglePhotos = {},
                    sortByDistance = sortByDistance,
                    onToggleSort = { sortByDistance = !sortByDistance },
                    itemCount = 4,
                    isRefreshing = false,
                    onRefresh = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nearby_filter_menu_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nearby_filter_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nearby Filters").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nearby_feed_sort_newest_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(false, sortByDistance)
        composeTestRule.onNodeWithTag("nearby_filter_sheet").assertDoesNotExist()
    }

    @Test
    fun authenticatedRecoveryScreen_displaysErrorAndInvokesRetryAndSignOut() {
        var retryClicks = 0
        var signOutClicks = 0

        composeTestRule.setContent {
            NearGridTheme {
                AuthenticatedRecoveryScreen(
                    errorMessage = "Cloud database unavailable.",
                    onRetry = { retryClicks++ },
                    onSignOut = { signOutClicks++ }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("authenticated_recovery_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cloud database unavailable.").assertIsDisplayed()

        composeTestRule.onNodeWithTag("retry_startup_button").performClick()
        composeTestRule.onNodeWithTag("recovery_sign_out_button").performClick()

        assertEquals(1, retryClicks)
        assertEquals(1, signOutClicks)
    }

    @Test
    fun liquidGlassBottomBar_rendersClearActivePillAndSwitchesTabs() {
        var currentDestination by mutableStateOf(NavigationDestination.NEARBY)

        composeTestRule.setContent {
            NearGridTheme {
                val backdrop = rememberLayerBackdrop()
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(backdrop)
                            .background(Color(0xFF0B1020))
                    )
                    LiquidGlassBottomBar(
                        backdrop = backdrop,
                        destinations = listOf(
                            NavigationDestination.NEARBY,
                            NavigationDestination.MAP,
                            NavigationDestination.ACTIVITY,
                            NavigationDestination.INBOX
                        ),
                        currentDestination = currentDestination,
                        onSelectDestination = { currentDestination = it },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bottom_nav_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_active_pill").assertIsDisplayed()

        // Tap navigation switches destination smoothly
        composeTestRule.onNodeWithTag("nav_item_activity").performClick()
        composeTestRule.waitForIdle()
        assertEquals(NavigationDestination.ACTIVITY, currentDestination)
        composeTestRule.onNodeWithTag("bottom_nav_active_pill").assertIsDisplayed()

        // Horizontal swipe scrub switches destination with momentum settle without crashes
        composeTestRule.onNodeWithTag("bottom_nav_bar").performTouchInput {
            swipeRight()
        }
        composeTestRule.waitForIdle()
        assertEquals(NavigationDestination.INBOX, currentDestination)
        composeTestRule.onNodeWithTag("bottom_nav_active_pill").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bottom_nav_bar").performTouchInput {
            swipeLeft()
        }
        composeTestRule.waitForIdle()
        assertEquals(NavigationDestination.NEARBY, currentDestination)
        composeTestRule.onNodeWithTag("bottom_nav_active_pill").assertIsDisplayed()
    }

    @Test
    fun liquidGlassSwitch_shortSlideAndFlickCommitWithoutSnapBack() {
        var checked by mutableStateOf(false)

        composeTestRule.setContent {
            NearGridTheme {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LiquidGlassSwitch(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        modifier = Modifier.testTag("test_glass_switch")
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("test_glass_switch").assertIsOff()

        // Short rightward slide across ~55% of the switch width should commit ON without snapping back
        composeTestRule.onNodeWithTag("test_glass_switch").performTouchInput {
            swipe(
                start = centerLeft,
                end = center.copy(x = center.x + visibleSize.width * 0.15f),
                durationMillis = 180
            )
        }
        composeTestRule.waitForIdle()
        assertEquals(true, checked)
        composeTestRule.onNodeWithTag("test_glass_switch").assertIsOn()

        // Short leftward slide should commit OFF cleanly
        composeTestRule.onNodeWithTag("test_glass_switch").performTouchInput {
            swipeLeft()
        }
        composeTestRule.waitForIdle()
        assertEquals(false, checked)
        composeTestRule.onNodeWithTag("test_glass_switch").assertIsOff()

        // Tap should also toggle cleanly
        composeTestRule.onNodeWithTag("test_glass_switch").performClick()
        composeTestRule.waitForIdle()
        assertEquals(true, checked)
        composeTestRule.onNodeWithTag("test_glass_switch").assertIsOn()
    }

    @Test
    fun profileScreen_slidingSwitchesToggleViaTapAndSlideAndIgnoreRowTaps() {
        var gpsEnabled by mutableStateOf(true)
        var hideDistance by mutableStateOf(false)
        var incognito by mutableStateOf(false)
        var allowDMs by mutableStateOf(true)

        composeTestRule.setContent {
            NearGridTheme {
                ProfileScreen(
                    currentCell = GridCell(
                        id = "cell_test",
                        name = "Downtown Sector",
                        code = "#GPS-11.93,79.83"
                    ),
                    discoveryRadiusMeters = 1000,
                    gpsEnabled = gpsEnabled,
                    onRadiusChange = {},
                    onGpsToggle = { gpsEnabled = !gpsEnabled },
                    onReplayOnboarding = {},
                    incognitoGridPresence = incognito,
                    allowProximityMessaging = allowDMs,
                    hideExactDistance = hideDistance,
                    onToggleIncognito = { incognito = !incognito },
                    onToggleAllowDMs = { allowDMs = !allowDMs },
                    onToggleHideExactDistance = { hideDistance = !hideDistance }
                )
            }
        }

        composeTestRule.waitForIdle()

        // Tapping label row must NOT toggle switch (switch-only rule)
        composeTestRule.onNodeWithText("Hide Exact Distance").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(false, hideDistance)

        // Slide Hide Exact Distance ON inside ProfileScreen's verticalScroll
        composeTestRule.onNodeWithTag("profile_switch_hide_distance")
            .performScrollTo()
            .performTouchInput { swipeRight() }
        composeTestRule.waitForIdle()
        assertEquals(true, hideDistance)
        composeTestRule.onNodeWithTag("profile_switch_hide_distance").assertIsOn()

        // Slide Live GPS OFF
        composeTestRule.onNodeWithTag("profile_switch_gps")
            .performScrollTo()
            .performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
        assertEquals(false, gpsEnabled)
        composeTestRule.onNodeWithTag("profile_switch_gps").assertIsOff()

        // Tap Incognito Presence ON
        composeTestRule.onNodeWithTag("profile_switch_incognito")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals(true, incognito)
        composeTestRule.onNodeWithTag("profile_switch_incognito").assertIsOn()

        // Slide Allow Neighbor Messages OFF
        composeTestRule.onNodeWithTag("profile_switch_allow_dms")
            .performScrollTo()
            .performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
        assertEquals(false, allowDMs)
        composeTestRule.onNodeWithTag("profile_switch_allow_dms").assertIsOff()
    }
}
