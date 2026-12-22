# NearGrid

> **Your neighborhood, connected.** — Hyper-local safety watch, civic issue tracking, and real-time neighbor coordination for Android.

NearGrid (`v1.3.1`, version code `6`) is a privacy-first Android application built with **Kotlin**, **Jetpack Compose**, and **Material Design 3** featuring a **Dark Liquid Glass (Obsidian Aura)** aesthetic. It connects nearby residents through geohash-scoped neighborhood cells, live OpenStreetMap radar discovery, a fast 1-step posting workflow with lifecycle tracking, QR code invitations, and a full-featured real-time messaging experience.

---

## Navigation & Core Workflow

NearGrid uses a streamlined **4-tab floating Liquid Glass dock** (`LiquidGlassBottomBar`), with resident profile, privacy, and settings accessible from the top-right avatar across tabs:

| Tab | Screen | Purpose |
| --- | --- | --- |
| **Nearby** | `HomeScreen` | Local alerts, safety watch updates, community notices, civic issues, and geohash broadcasts filtered by discovery radius, post type, and category. |
| **Map** | `RealtimeMapScreen` | Live `osmdroid` OpenStreetMap view showing nearby neighbors, active posts, and civic issues with radius controls and quick block/report/chat actions. |
| **Activity** | `ActivityScreen` | Request and civic issue lifecycle tracking (reported, acknowledged, in progress, resolved) with upvoting, volunteer claiming, and resolve/reopen actions. |
| **Inbox** | `InboxScreen` | Dark Liquid Glass WhatsApp & Instagram hybrid messaging hub with live search, Active Now strip, filter tabs, message requests, and chat settings. |

### Secondary & Utility Screens
- **Google Sign-In & Onboarding** (`SignInScreen`, `OnboardingScreen`): Verified Google Sign-In via Jetpack Credential Manager (`GetSignInWithGoogleOption` for interactive login and `GetGoogleIdOption` for silent startup restoration), plus startup error recovery (`AuthenticatedRecoveryScreen`).
- **Fast 1-Step Composer** (`CreateIntentSheet`): Quickly dispatch Needs, Offers, Meetups, or Civic Issues with optional media attachments (via the zero-permission Android Photo Picker) and urgency levels.
- **Threaded Comments** (`PostCommentsSheet`): Nested resident replies on neighborhood posts.
- **Profile & Privacy Hub** (`ProfileScreen`, `UserProfileScreen`): Discovery radius, GPS toggle, 3-tier location precision (`EXACT`, `APPROXIMATE`, `NEIGHBORHOOD`), incognito presence, proximity messaging toggle, distance masking, avatar presets/photo, and blocked neighbor management.
- **Grid QR Pass & Scanner** (`GridQrInviteScreen`, `GeohashQrInviteDialog`, `QrCodeScannerDialog`, `CellPickerDialog`): Generate geohash QR invites and scan neighbor codes using CameraX to switch or join local grid cells.
- **App Settings & Diagnostics** (`AppSettingsScreen`): Customization preferences, local storage usage meter with manual cache trimming, in-app support ticket submission, and update checks.
- **Chat Settings & Privacy** (`ChatSettingsScreen`): Read receipts toggle, last seen & online status toggle, message request policy (`EVERYONE` / `NEIGHBORS_ONLY`), live theme preview, 5 wallpapers, 5 bubble accent themes, and blocked user unblock controls.

---

## Messaging Features

NearGrid's upgraded messaging experience combines real-time coordination with modern chat controls synced to Firebase Firestore:

- **Hybrid Inbox**: Live expandable search bar, horizontal **Active Now** neighbor strip, filter tabs (**All**, **Unread**, **Pinned**, **Requests**, **Archived**), unread badges, read-receipt ticks, pin/mute indicators, inline **Accept / Decline** buttons on incoming message requests, and long-press thread actions.
- **Rich Conversations** (`ConversationChatView` & `ChatMessageBubble`):
  - **Replies, Reactions & Receipts**: Quoted reply boxes (tap to jump & highlight the source message), double-tap heart burst, emoji reaction picker (`❤️ 👍 😂 😮 😢 🙏`), and read-receipt checkmarks.
  - **Message Management**: Edit sent messages, unsend messages (clears media and replaces with placeholder text), forward to other conversations, star/unstar messages, copy text, and delete.
  - **Live Presence**: Typing indicators and online status / last-seen display (respecting privacy toggles).
  - **Rich Media & Pins**: Photo attachments via `PickVisualMedia` with compressed Base64 thumbnail sync and full-screen viewer, AAC voice notes (up to 60s) via `MediaRecorder`/`MediaPlayer` with normalized waveform playback, and location pin sharing.
  - **In-Thread Tools**: Search inside a chat, Starred & Media tabs inside `ThreadInfoSheet`, per-thread pin/mute/archive switches, per-thread wallpaper override, and block/report controls (`ReportNeighborDialog`).
- **Chat Wallpapers**: *Obsidian Mesh*, *Cobalt Aurora*, *Emerald Night*, *Coral Ember*, and *Minimal Void*.
- **Bubble Accent Themes**: *Electric Cobalt*, *Emerald Mint*, *Fiery Coral*, *Amber Glow*, and *Violet Glow*.

---

## Visual Design & Accessibility

- **Theme**: Obsidian Aura dark color scheme (`NearGridTheme`) with layered glass cards, hairline borders, and translucent backdrop blur (`kyant.backdrop`).
- **Typography**: Locally bundled **Outfit** (display & headings) and **Plus Jakarta Sans** (body & UI copy) via `Type.kt`.
- **Interactive Controls**: Custom `LiquidGlassSwitch` across Profile, User Profile, Nearby filters, Map report sheet, Thread Info, and Chat Settings. Switches support smooth tap and drag/flick gestures **strictly on the switch itself** (surrounding label rows do not accidentally toggle them).
- **Accessibility & Touch Targets**: Minimum `48.dp` interactive targets on buttons and icon controls, `contentDescription` labels on icons/images, predictive `BackHandler` support across secondary screens, and `snake_case` Compose `testTag` identifiers for UI testing.

---

## Architecture & Project Structure

NearGrid follows an **MVVM** architecture with Kotlin Coroutines, `StateFlow`, and `collectAsStateWithLifecycle`:

```text
app/src/main/java/com/example/
├── MainActivity.kt              # Edge-to-edge host, auth gate, 4-tab shell, BackHandler routing
├── NearGridApplication.kt       # Application initialization
├── data/
│   ├── auth/                    # AuthModels, GoogleAuthRepository (Credential Manager)
│   ├── local/                   # Room AppDatabase (v7 with migrations), Converters, DAOs
│   ├── model/                   # Entities, AppSettings, NearGridPayload (Moshi)
│   ├── remote/                  # FirebaseBootstrap, FirestoreErrorHandler
│   ├── repository/              # FirestoreRepository (real-time sync), NearGridRepository
│   └── update/                  # AppUpdateManager, AppUpdateService (Retrofit)
├── ui/
│   ├── AuthViewModel.kt         # Startup auto sign-in, interactive sign-in, sign-out lifecycle
│   ├── NearGridViewModel.kt     # Unified UI state, geohash filtering, issues, posts, messaging
│   ├── components/              # AuraDesignSystem, LiquidGlassBottomBar, ChatMessageBubble,
│   │                            # ConversationChatView, ChatThreadSheets, ChatThemeConfig,
│   │                            # CreateIntentSheet, OpenStreetMapView, QR & media dialogs
│   ├── screens/                 # HomeScreen, RealtimeMapScreen, ActivityScreen, InboxScreen,
│   │                            # ChatSettingsScreen, ProfileScreen, UserProfileScreen,
│   │                            # AppSettingsScreen, GridQrInviteScreen, SignInScreen, etc.
│   └── theme/                   # Color.kt, Theme.kt, Type.kt
└── util/                        # GeohashUtil, LocationHelper, MediaUploadHelper,
                                 # VoiceNoteManager, QrCodeGenerator, QrCodePayloadHelper,
                                 # ChatNotificationManager, CrashTelemetryManager,
                                 # StorageCacheManager
```

### Supporting Root Files
- `firestore.rules` & `firebase-blueprint.json`: Zero-trust Cloud Firestore security rules and schema definitions for the named database (`ai-studio-android-neargrid-b22d8170-446c-4884-bbde-b75aba51eee5`).
- `firestore.test.js` & `firebase.json`: Emulator rules verification suite and Firestore emulator configuration.
- `docs/`: Standalone companion release landing page (`docs/index.html`, `docs/styles.css`).
- `SECURITY.md`: Security notes and reporting guidance.

---

## Backend Data Model & Security

Firebase Firestore stores and syncs data across these protected collections:

- `/users/{userId}` (plus `/private/{docId}`): Public profile, presence, location precision, blocked list, and chat preferences (`readReceiptsEnabled`, `showLastSeen`, `messageRequestPolicy`, `chatWallpaper`, `chatBubbleTheme`).
- `/posts/{postId}` (plus `/comments/{commentId}`): Neighborhood needs, offers, and meetups with upvotes and threaded comments.
- `/issues/{issueId}`: Civic issue reports with lifecycle status (`REPORTED`, `ACKNOWLEDGED`, `IN_PROGRESS`, `RESOLVED`) and volunteer assignment.
- `/conversations/{conversationId}` (plus `/messages/{messageId}`): Participant-restricted threads supporting pin/archive/mute/unread maps, typing indicators, message request status, wallpaper overrides, replies, reactions, stars, read receipts, edits, unsends, and size-capped media/voice payloads.
- `/geohash_messages/{messageId}`: Hyperlocal geohash area broadcasts.
- `/reports/{reportId}`, `/support_tickets/{ticketId}`, `/telemetry_logs/{logId}`: Safety reporting, user support, and telemetry logging.

**Security Highlights**:
- All Firestore reads/writes require authenticated Google Sign-In users (no anonymous auth).
- Private user account data is isolated under `/users/{userId}/private/{docId}`.
- Conversation access is strictly restricted to participants; message edits, unsends, and deletes are sender-only, while participants may only update `reactions`, `starredBy`, `readBy`, and `updatedAt`.
- Payload size and enum validation is enforced directly in `firestore.rules` (including photo thumbnail and voice audio Base64 limits).

---

## Tech Stack & Android Configuration

- **Language & Build**: Kotlin, Gradle (Kotlin DSL `.gradle.kts`), KSP, Version Catalog (`gradle/libs.versions.toml`)
- **SDK Targets**: `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1`, Java 11 compatibility
- **UI & Graphics**: Jetpack Compose BOM, Material 3, Material Icons Extended, `kyant.backdrop` (Liquid Glass blur), Coil Compose
- **Backend & Auth**: Firebase BoM, Firestore, Firebase Auth, Firebase AI Logic & App Check, Jetpack Credential Manager, Google Identity (`googleid`)
- **Local Storage**: Room (`version = 7` with safe `ALTER TABLE` migrations and JSON `MessagingConverters`)
- **Location & Maps**: Google Play Services Location, `osmdroid` OpenStreetMap
- **Camera & Media**: CameraX (`core`, `camera2`, `lifecycle`, `view`), Android Photo Picker (`PickVisualMedia`), `MediaRecorder` / `MediaPlayer`
- **Networking & Serialization**: Retrofit, OkHttp, Logging Interceptor, Moshi (KSP codegen), Kotlin Coroutines
- **Testing**: JUnit 4, Robolectric, Compose UI Test (`junit4`), `kotlinx-coroutines-test`

---

## Permissions

Declared in `app/src/main/AndroidManifest.xml`:

- **Install-time**: `INTERNET`, `ACCESS_NETWORK_STATE`
- **Runtime (requested on feature use)**:
  - `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` — GPS neighborhood discovery and live map
  - `CAMERA` — QR code invite scanning (`android.hardware.camera` marked optional)
  - `RECORD_AUDIO` — Voice note recording inside chats (`android.hardware.microphone` marked optional)
  - `POST_NOTIFICATIONS` — Local chat notifications on Android 13+
- **Media selection**: Uses the zero-permission Android Photo Picker (`PickVisualMedia`) instead of broad storage permissions.

---

## Getting Started

### Prerequisites
- Android Studio with Android SDK 36 installed
- JDK 17+ (configured via Android Studio / container toolchain)
- Configured Firebase project (`app/google-services.json`)

### Build & Run
1. Open the project in **Android Studio** or run from the command line:
   ```bash
   ./gradlew assembleDebug
   ```
2. For any optional non-Firebase environment variables, copy `.env.example` to `.env` (or manage keys through the **AI Studio Secrets panel**—never hardcode keys or store them in `local.properties`).

---

## Running Tests

Run the local JVM & Robolectric test suite (covers auth lifecycle, recovery, unit logic, geohashing, privacy/security checks, Liquid Glass switches, 4-tab screens, Inbox filters/requests, rich chat rendering, and Chat Settings):

```bash
./gradlew :app:testDebugUnitTest
```

### Test Files
- `AuthLifecycleTest.kt` — Google Sign-In, silent auto sign-in, cancellation, payload sanitization, and startup recovery.
- `HomeAndRecoveryComposeTest.kt` — `HomeScreen`, `ActivityScreen`, `ProfileScreen` switch-only behavior, `LiquidGlassSwitch` drag/flick, `LiquidGlassBottomBar`, `CreateIntentSheet`, and recovery UI.
- `MessagingUpgradeComposeTest.kt` — `InboxScreen` tabs/search/inline requests, `ConversationChatView` rich bubbles/typing/reactions, and `ChatSettingsScreen` switch-only toggles & themes.
- `ExampleRobolectricTest.kt` & `ExampleUnitTest.kt` — Core unit tests across UI, functional, performance, crash, network, database, security, navigation, compatibility, battery, and memory checks.
- `firestore.test.js` — Firestore emulator security rule tests covering user prefs, conversations, reactions, stars, read receipts, sender-only edit/unsend, and payload limits.

---

## License

Distributed under the MIT License. See `LICENSE` for more information.
