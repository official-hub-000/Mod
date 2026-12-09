# HubBook custom patch report

- Package: `com.facebook.hub`
- App name: `HubBook`
- Base Facebook: `589.0.0.103.55` (`707827135`)
- HushFacebook patches used: **0**
- Standalone base APK: **required density split disabled**
- Runtime/on-device validation: **not performed**

`applied` means the source/APK modification is present; it does not claim on-device behavior was tested.

## Status summary

- Applied: **13**
- Partial: **4**
- Unsupported: **51**
- Skipped by user: **2**

## Module status

- **1. Strip advertising permissions:** `applied`
- **2. Disable Audience Network:** `applied`
- **3. Hide sponsored feed posts:** `unsupported`
- **4. Block ad screenshot telemetry:** `applied`
- **5. Block ad prefetch and background downloads:** `partial`
- **6. Disable app-install tracking and referrer collection:** `applied`
- **7. Disable analytics upload services:** `applied`
- **8. Disable crash and error-report uploads:** `partial`
- **9. Disable Profilo, MQTT, and Pando telemetry:** `partial`
- **10. Remove Google/Firebase analytics components:** `partial`
- **11. Hide Suggested for you posts:** `unsupported`
- **12. Hide People you may know:** `unsupported`
- **13. Hide suggested groups:** `unsupported`
- **14. Hide suggested Pages:** `unsupported`
- **15. Hide Reels cards in the feed:** `unsupported`
- **16. Hide the Stories tray:** `unsupported`
- **17. Hide the Create story card:** `unsupported`
- **18. Keep feed scroll position:** `unsupported`
- **19. Disable automatic feed refresh:** `unsupported`
- **20. Prefer chronological feed:** `unsupported`
- **21. Remove the Reels tab:** `unsupported`
- **22. Remove the Watch tab:** `unsupported`
- **23. Disable feed video autoplay:** `unsupported`
- **24. Disable Reels autoplay:** `unsupported`
- **25. Force HD video playback:** `unsupported`
- **26. Disable Data Saver:** `unsupported`
- **27. Enable background audio:** `unsupported`
- **28. Enable picture-in-picture for all videos:** `unsupported`
- **29. Force full-screen Reels and video:** `unsupported`
- **30. Disable video prefetch and caching:** `unsupported`
- **31. Enable a video download button:** `unsupported`
- **32. Enable photo download on long press:** `unsupported`
- **33. Download profile photos in full resolution:** `unsupported`
- **34. Copy post text:** `unsupported`
- **35. Copy comment text:** `unsupported`
- **36. Open media in an external player:** `unsupported`
- **37. Extract or copy the media URL:** `unsupported`
- **38. Preserve original Reels audio and block AI dubs:** `unsupported`
- **39. Disable photo compression:** `unsupported`
- **40. Disable video compression:** `unsupported`
- **41. Force highest upload quality:** `unsupported`
- **42. Preserve original audio on upload:** `unsupported`
- **43. Allow screenshots everywhere:** `applied`
- **44. Disable screenshot detection:** `applied`
- **45. Hide typing indicators:** `unsupported`
- **46. Hide active status:** `unsupported`
- **47. Suppress read receipts:** `unsupported`
- **48. Suppress story seen receipts:** `unsupported`
- **49. Remove contacts permission and sync:** `skipped_by_user`
- **50. Remove calendar permission:** `skipped_by_user`
- **51. Block birthday notifications:** `unsupported`
- **52. Block memories notifications:** `unsupported`
- **53. Block trending notifications:** `unsupported`
- **54. Block promotional notifications:** `unsupported`
- **55. Disable notification badges:** `unsupported`
- **56. Force dark mode:** `unsupported`
- **57. AMOLED black theme:** `unsupported`
- **58. Custom accent colour:** `unsupported`
- **59. Custom font:** `unsupported`
- **60. Compact feed spacing:** `unsupported`
- **61. Hide bottom-navigation labels:** `unsupported`
- **62. Hide the top search bar:** `unsupported`
- **63. Disable Play Store updates:** `unsupported`
- **64. Clone install under a custom package and name:** `applied`
- **65. Remove Amazon ADM integration:** `applied`
- **66. Disable Facebook login/SSO services:** `unsupported`
- **67. Disable app widgets and shortcuts:** `applied`
- **68. Disable battery and Wi-Fi monitoring:** `applied`
- **69. Disable keep-warm and background receivers:** `applied`
- **70. Disable direct-install services:** `applied`

## Manifest changes

- Removed advertising permissions: **5**
- Renamed clone-specific permissions: **7**
- Preserved contacts/calendar permissions: **4**
- Disabled components: **54**
- Renamed provider authorities: **31**
- Preserved push components found: **28**

## Smali changes

- Patched methods: **12**
- FLAG_SECURE files changed: **7**
- Message-dedup provider routing files changed: **2**
