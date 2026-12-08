# Facebook custom modification checklist

**Target:** Facebook `589.0.0.103.55` / build `707827135` from your Google Drive APKM.  
**Source:** direct inspection of your APK's manifest, resources, and 279,522 decoded smali files.  
**Patch source:** none. This list does **not** use HushFacebook or its patch bundle.

## How to use this list

Check the modifications you want, or reply with their numbers. Each item is a custom module to be implemented directly against your APK.

- **Direct** — manifest/component-level change with a clear target.
- **Hook** — requires a targeted code hook or UI filter.
- **Experimental** — client-side only; Facebook's server may still override or record the behaviour.

> Selecting an item authorises implementation; it does not mean the item is already built. No modified APK has been produced yet.

## Ads & tracking (10)

### 1. Strip advertising permissions — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.001`

Remove ACCESS_ADSERVICES_*, AD_ID, and related advertising permissions from the manifest.

**Evidence in your APK:** Manifest declares ACCESS_ADSERVICES_AD_ID, ATTRIBUTION, CUSTOM_AUDIENCE, TOPICS, com.google.android.gms.permission.AD_ID.

### 2. Disable Audience Network — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.002`

Disable Facebook's Audience Network activities and services so it cannot serve ads inside other apps.

**Evidence in your APK:** AudienceNetworkActivity, AudienceNetworkRemoteService, AudienceNetworkService are present.

### 3. Hide sponsored feed posts — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.003`

Filter sponsored/promoted stories out of the feed client-side.

**Evidence in your APK:** 2,048 smali files contain ad-related code; feed ad components and ad-break controllers are present.

### 4. Block ad screenshot telemetry — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.004`

Stop AdsScreenshotDetector from reporting ad screenshots and related interactions.

**Evidence in your APK:** AdsScreenshotDetector, AdsScreenshotDetector$Companion, and fbacpscreenshotjni are present.

### 5. Block ad prefetch and background downloads — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.005`

Prevent background jobs from downloading ads and ranking models before they are shown.

**Evidence in your APK:** Audience Network, direct-install, and background worker components are present.

### 6. Disable app-install tracking and referrer collection — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.006`

Remove install-referrer and app-install tracker components.

**Evidence in your APK:** GooglePlayInstallRefererService, AppInstallService, AppInstallTrackerService, and InstallReferrerProvider are present.

### 7. Disable analytics upload services — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.007`

Disable the manifest services and receivers that upload analytics batches.

**Evidence in your APK:** Analytics2UploadService, AlarmBasedUploadService, GooglePlayUploadService, and OneFabricUploadAlarmReceiver are present.

### 8. Disable crash and error-report uploads — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.008`

Keep crash reports local or discard them instead of uploading them to Meta.

**Evidence in your APK:** ACRA/Lacrima, bug-report upload, and error-reporting services are present.

### 9. Disable Profilo, MQTT, and Pando telemetry — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.009`

Disable high-frequency performance, messaging, and GraphQL telemetry pipelines.

**Evidence in your APK:** Profilo, MQTT analytics, Pando analytics, and telemetry JNI libraries are present.

### 10. Remove Google/Firebase analytics components — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.010`

Strip optional Google/Firebase telemetry services and receivers from the manifest.

**Evidence in your APK:** FirebaseMessagingService, TransportBackendDiscovery, and Google analytics upload services are present.

## Feed & suggestions (10)

### 11. Hide Suggested for you posts — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.011`

Remove suggested-post cards from the feed while keeping normal posts.

**Evidence in your APK:** Suggested-section and suggested-media code is present in the decoded secondary DEX.

### 12. Hide People you may know — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.012`

Remove PYMK cards, horizontal carousels, and profile previews.

**Evidence in your APK:** PeopleYouMayKnowQuery, PeopleYouMayKnowGroupComponent, and PeopleYouMayKnowHScrollComponent are present.

### 13. Hide suggested groups — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.013`

Filter group recommendation cards from Home, Search, and related feeds.

**Evidence in your APK:** Group suggestion and discovery components are present.

### 14. Hide suggested Pages — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.014`

Filter Page recommendation and promoted-Page cards.

**Evidence in your APK:** Page suggestion and feed promotion components are present.

### 15. Hide Reels cards in the feed — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.015`

Remove Reels inserts from Home while leaving the Reels tab available unless separately removed.

**Evidence in your APK:** Reels feed insertion, group Reels banners, and Reels prefetch code are present.

### 16. Hide the Stories tray — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.016`

Remove the horizontal Stories row from the top of Home.

**Evidence in your APK:** Stories tray, archive, highlights, and story-surface components are present.

### 17. Hide the Create story card — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.017`

Remove the first-card prompt to add a story.

**Evidence in your APK:** Story composer and creation-entry components are present.

### 18. Keep feed scroll position — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.018`

Prevent Home from jumping to the top or refreshing when returning to the app.

**Evidence in your APK:** Feed refresh, warm-start, and main-feed lifecycle code is present.

### 19. Disable automatic feed refresh — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.019`

Stop periodic/background feed refresh while keeping manual refresh.

**Evidence in your APK:** Feed prefetch, background-return, and offline-feed components are present.

### 20. Prefer chronological feed — Experimental

- **Select:** [ ]
- **Module ID:** `fb.custom.020`

Bias the client toward newest-first content. Facebook's server may still reorder results.

**Evidence in your APK:** Following-feed and feed-ranking request code is present; final ordering is server-controlled.

## Reels & video (10)

### 21. Remove the Reels tab — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.021`

Remove Reels from the main navigation and shortcut entry points.

**Evidence in your APK:** Reels tab, Reels widget, Reels warm-up, and Reels shortcut components are present.

### 22. Remove the Watch tab — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.022`

Remove Watch from the main navigation and related entry points.

**Evidence in your APK:** WatchTabFragment, WatchNavigationBar, and WatchEntryPointLaunchService are present.

### 23. Disable feed video autoplay — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.023`

Stop videos in Home and Search from playing until tapped.

**Evidence in your APK:** 358 smali files contain autoplay-related code.

### 24. Disable Reels autoplay — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.024`

Require a tap to start each reel instead of advancing automatically.

**Evidence in your APK:** Reels player and autoplay state code is present.

### 25. Force HD video playback — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.025`

Request the highest available non-DRM playback quality.

**Evidence in your APK:** Video-quality query, playback-quality, and Data Saver code is present.

### 26. Disable Data Saver — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.026`

Prevent Facebook from forcing low-quality playback on mobile data.

**Evidence in your APK:** DATA_SAVER and data-saver UI/state code is present.

### 27. Enable background audio — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.027`

Keep video audio playing when the app is minimised.

**Evidence in your APK:** BgAudioPlayerService and playback notification services are present.

### 28. Enable picture-in-picture for all videos — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.028`

Allow PiP even for video types Facebook normally restricts.

**Evidence in your APK:** Picture-in-picture callbacks, mini-player, and Watch-and-Go services are present.

### 29. Force full-screen Reels and video — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.029`

Expand short-form and standard video to fill the display.

**Evidence in your APK:** Reels/video surface and sizing code is present.

### 30. Disable video prefetch and caching — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.030`

Stop background prefetch of Reels and recommended videos to reduce data and storage use.

**Evidence in your APK:** ReelsBackgroundPrefetchUpgradeReceiver and video prefetch workers are present.

## Media tools (8)

### 31. Enable a video download button — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.031`

Add a direct download action for downloadable videos.

**Evidence in your APK:** MediaFileDownloader, DownloadVideoUtils, MediaDownloadManager, and FbShortsMenuDownloadUtil are present.

### 32. Enable photo download on long press — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.032`

Add Save photo to the existing long-press menu.

**Evidence in your APK:** Photo download and media viewer code is present.

### 33. Download profile photos in full resolution — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.033`

Rewrite profile-photo requests to use the largest available image.

**Evidence in your APK:** Image-quality and profile-photo URL code is present.

### 34. Copy post text — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.034`

Add Copy text to the post menu.

**Evidence in your APK:** Post menu, story rendering, and share components are present.

### 35. Copy comment text — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.035`

Add Copy text to the comment long-press menu.

**Evidence in your APK:** CommentsMenuController and comment action code are present.

### 36. Open media in an external player — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.036`

Send supported video/audio URLs to an external app.

**Evidence in your APK:** Video player, media URL, and share-intent code is present.

### 37. Extract or copy the media URL — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.037`

Expose the direct media URL for downloadable content.

**Evidence in your APK:** Media download and video URL resolution code is present.

### 38. Preserve original Reels audio and block AI dubs — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.038`

Prevent automatic translated/AI audio tracks from replacing the original.

**Evidence in your APK:** Reels audio, dubbing, and media-track code is present.

## Upload quality (4)

### 39. Disable photo compression — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.039`

Upload photos at their original resolution where Facebook permits it.

**Evidence in your APK:** image_quality_utils, photo upload, and use_compression code are present.

### 40. Disable video compression — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.040`

Avoid client-side recompression before upload; Meta may still transcode server-side.

**Evidence in your APK:** MediaUploadVideoTranscodeHandler and videoUploadQuality code are present.

### 41. Force highest upload quality — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.041`

Override low-memory/default quality choices for uploads.

**Evidence in your APK:** lowRamBundleLowerUploadQuality and videoUploadQuality are present.

### 42. Preserve original audio on upload — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.042`

Avoid replacing or degrading original audio during client-side processing.

**Evidence in your APK:** Media upload, audio processing, and Reels composer code is present.

## Privacy & messaging (8)

### 43. Allow screenshots everywhere — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.043`

Remove FLAG_SECURE and related screenshot blocks from Facebook screens.

**Evidence in your APK:** Screenshot blocking, capture detection, and secure-window code is present.

### 44. Disable screenshot detection — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.044`

Remove screen-capture/recording detection permissions and disable detector callbacks.

**Evidence in your APK:** DETECT_SCREEN_CAPTURE, DETECT_SCREEN_RECORDING, and AdsScreenshotDetector are present.

### 45. Hide typing indicators — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.045`

Suppress typing-indicator display and outgoing typing events where possible.

**Evidence in your APK:** typing_indicator_list_by_thread and mailboxtypingindicatorjni are present.

### 46. Hide active status — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.046`

Suppress Active now display and outgoing activity signals where possible.

**Evidence in your APK:** active_status and presence code are present.

### 47. Suppress read receipts — Experimental

- **Select:** [ ]
- **Module ID:** `fb.custom.047`

Block client-side read-receipt sending. Server-side behaviour may vary by chat type.

**Evidence in your APK:** MibReadReceiptsSettingsActivity and read_receipts_settings_params are present.

### 48. Suppress story seen receipts — Experimental

- **Select:** [ ]
- **Module ID:** `fb.custom.048`

Block client-side seen events. Facebook may still record some views server-side.

**Evidence in your APK:** Story viewer and seen-event code is present.

### 49. Remove contacts permission and sync — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.049`

Strip READ_CONTACTS/WRITE_CONTACTS and disable contacts providers/sync.

**Evidence in your APK:** Contacts permissions, ContactsConnectionsProvider, and contact-sync services are present.

### 50. Remove calendar permission — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.050`

Strip READ_CALENDAR/WRITE_CALENDAR and disable calendar integration.

**Evidence in your APK:** Calendar permissions are declared in the manifest.

## Notifications (5)

### 51. Block birthday notifications — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.051`

Drop birthday-related pushes before they reach the system tray.

**Evidence in your APK:** BirthdayComposerAttachmentComponent and birthday story code are present.

### 52. Block memories notifications — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.052`

Drop memories and on-this-day pushes.

**Evidence in your APK:** Memories notification and mailboxmemories code are present.

### 53. Block trending notifications — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.053`

Drop trending-topic and trending-video pushes.

**Evidence in your APK:** Trending notification and trending-search code is present.

### 54. Block promotional notifications — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.054`

Drop re-engagement, feature-promo, and marketing pushes while keeping messages and security alerts.

**Evidence in your APK:** Notification channels, campaign pushes, and promotional notification code are present.

### 55. Disable notification badges — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.055`

Remove launcher badge providers and unread-count receivers.

**Evidence in your APK:** Samsung, Sony, HTC, Motorola, and Nokia badge permissions/receivers are present.

## Appearance & navigation (7)

### 56. Force dark mode — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.056`

Keep Facebook in dark mode regardless of its own theme setting.

**Evidence in your APK:** force_theme_mode, DarkModeDebugReceiver, and theme code are present.

### 57. AMOLED black theme — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.057`

Use true black for the dark background with custom card colours.

**Evidence in your APK:** Theme resources and dark-mode code are present.

### 58. Custom accent colour — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.058`

Replace Facebook blue with a user-selected accent colour.

**Evidence in your APK:** Theme and colour-attribute code is present.

### 59. Custom font — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.059`

Apply a user-selected typeface across Facebook screens.

**Evidence in your APK:** FontFamily and Typeface code is present.

### 60. Compact feed spacing — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.060`

Reduce vertical padding and card spacing in Home.

**Evidence in your APK:** Feed layout and component spacing code is present.

### 61. Hide bottom-navigation labels — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.061`

Show icons only in the main navigation bar.

**Evidence in your APK:** Main navigation and tab-shortcut code is present.

### 62. Hide the top search bar — Hook

- **Select:** [ ]
- **Module ID:** `fb.custom.062`

Remove or collapse the Home search field.

**Evidence in your APK:** Search entry-point and top-bar code is present.

## System & components (8)

### 63. Disable Play Store updates — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.063`

Mark the build as not eligible for normal Play Store updates.

**Evidence in your APK:** Package/version metadata can be adjusted during repackaging.

### 64. Clone install under a custom package and name — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.064`

Install beside stock Facebook with a different package/app label.

**Evidence in your APK:** Manifest package and application label are editable.

### 65. Remove Amazon ADM integration — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.065`

Strip Amazon Device Messaging components and permissions.

**Evidence in your APK:** ADM services, receivers, and com.amazon.device.messaging.permission.RECEIVE are present.

### 66. Disable Facebook login/SSO services — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.066`

Remove Facebook authentication and cross-app identity services.

**Evidence in your APK:** FacebookAuthenticationService, TokenRefreshService, and identity providers are present.

### 67. Disable app widgets and shortcuts — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.067`

Remove Reels/notifications widgets and shortcut receivers.

**Evidence in your APK:** ReelsTabWidgetProvider, notification widgets, and shortcut receivers are present.

### 68. Disable battery and Wi-Fi monitoring — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.068`

Remove background battery/Wi-Fi monitor services and schedulers.

**Evidence in your APK:** ContinuousBatteryMonitorService and GLC Wi-Fi monitor services are present.

### 69. Disable keep-warm and background receivers — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.069`

Remove boot, warm-start, keep-warm, and nonessential background triggers.

**Evidence in your APK:** KeepWarmReceiver, BootCompleteBroadcastReceiver, and warm-start receivers are present.

### 70. Disable direct-install services — Direct

- **Select:** [ ]
- **Module ID:** `fb.custom.070`

Remove Facebook's app recommendation/direct-install pipeline.

**Evidence in your APK:** DirectInstallAppDetails, InstallNotificationService, ProgressService, and AppInstallService are present.

## Selection summary

- Total proposed custom modules: **70**
- Direct modules: **17**
- Hook modules: **50**
- Experimental modules: **3**

Reply with numbers, for example: `1, 3, 11, 21, 31, 43, 56, 63`.

