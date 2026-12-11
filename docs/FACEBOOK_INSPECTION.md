# Facebook source inspection report

This report is generated from the exact Facebook APKM in Google Drive. It contains evidence for custom modules; it does not apply HushFacebook patches.

## APK identity

- Package: `com.facebook.katana`
- Version: `None`
- Version code: `None`
- Smali files: `279522`

## Declared permissions

- None found

## Evidence by modification area

### Ads

- Matching smali files: **2048**
- Matching smali lines: **9973**
- Matching string resources: **0**

Example files:
- `smali/X/0000.smali`
- `smali/X/004k.smali`
- `smali/X/011J.smali`
- `smali/X/011Y.smali`
- `smali/X/016d.smali`
- `smali/X/017X.smali`
- `smali/com/facebook/acra/anr/sigquit/SigquitDetectorAcra$2.smali`
- `smali/com/facebook/acra/anr/sigquit/SigquitDetectorAcra.smali`
- `smali/com/facebook/acra/anr/sigquit/SigquitDetectorLacrima$3.smali`
- `smali/com/facebook/acra/anr/sigquit/SigquitDetectorLacrima.smali`
- `smali/com/facebook/ads/internal/ipc/AudienceNetworkExportedActivity.smali`
- `smali/com/facebook/profilo/logger/MultiBufferLogger.smali`
- `smali/com/facebook/profilo/provider/gcstats/GcStatsProvider.smali`
- `smali/com/facebook/profilo/provider/memory/MemoryAllocationProvider.smali`
- `smali/com/facebook/profilo/provider/stacktrace/StackFrameThread.smali`
- `smali/com/facebook/profilo/provider/stacktrace/StackTraceWhitelist.smali`
- `smali/com/facebook/profilo/provider/systemcounters/SystemCounterThread.smali`
- `smali_classes10/X/0ItE.smali`
- `smali_classes10/X/0JaI.smali`
- `smali_classes10/X/0JaJ.smali`

Example code matches:
- `smali/X/0000.smali:3028` — `const-string p0, "AdBreakViewCoordinatorComponent"`
- `smali/X/0000.smali:6348` — `const-string p0, ", currentAdBreak="`
- `smali/X/0000.smali:7753` — `const-string p0, "IcaAdBreakMenuItem"`
- `smali/X/0000.smali:8623` — `const-string p0, "UnifiedAdBreakController"`
- `smali/X/0000.smali:12753` — `const-string p0, "AdBreakStateMachine"`
- `smali/X/004k.smali:19448` — `const-string v0, "AudienceNetworkExportedActivityApiImpl"`
- `smali/X/004k.smali:19475` — `const-string v0, "AudienceNetworkRemoteServiceApiImpl"`
- `smali/X/004k.smali:19529` — `const-string v0, "AudienceNetworkRemoteActivity"`
- `smali/X/011J.smali:45` — `invoke-static {}, Lcom/facebook/profilo/provider/gcstats/GcStatsProvider;->nativeAddDummySystemWeakHolder()V`
- `smali/X/011Y.smali:27` — `invoke-static {p0}, Lcom/facebook/profilo/provider/systemcounters/SystemCounterThread;->nativeAddToWhitelist(I)V`
- `smali/X/016d.smali:4769` — `const-string v0, "com.facebook.samples.AdUnitsSample"`
- `smali/X/016d.smali:4799` — `const-string v0, "com.facebook.samples.NativeAdSample"`

### Feed Suggestions

- Matching smali files: **145**
- Matching smali lines: **288**
- Matching string resources: **0**

Example files:
- `smali_classes11/X/0MwO.smali`
- `smali_classes14/X/0Tgl.smali`
- `smali_classes15/X/0XZl.smali`
- `smali_classes15/X/0XZn.smali`
- `smali_classes15/X/0XZo.smali`
- `smali_classes15/X/0ZT3.smali`
- `smali_classes15/X/0ay2.smali`
- `smali_classes15/X/0ayv.smali`
- `smali_classes16/X/0bZ4.smali`
- `smali_classes16/X/0bZ9.smali`
- `smali_classes16/X/0bZB.smali`
- `smali_classes16/X/0bZm.smali`
- `smali_classes16/X/0bdx.smali`
- `smali_classes16/X/0biV.smali`
- `smali_classes16/X/0dTl.smali`
- `smali_classes16/X/0dTm.smali`
- `smali_classes16/X/0dZo.smali`
- `smali_classes16/X/0dan.smali`
- `smali_classes16/X/0dhQ.smali`
- `smali_classes16/X/0dxR.smali`

Example code matches:
- `smali_classes11/X/0MwO.smali:644` — `iget-object v0, v0, LX/097s;->peopleYouMayKnowLocation:LX/083B;`
- `smali_classes14/X/0Tgl.smali:695` — `const-string v4, "PeopleYouMayKnowQuery"`
- `smali_classes15/X/0XZl.smali:26` — `const-string v1, "PeopleYouMayKnowGroupComponent"`
- `smali_classes15/X/0XZn.smali:68` — `const-string v1, "PeopleYouMayKnowHScrollComponentSpec"`
- `smali_classes15/X/0XZn.smali:88` — `const-string v0, "PeopleYouMayKnowHScrollComponent"`
- `smali_classes15/X/0XZn.smali:184` — `const-string v17, "PeopleYouMayKnowHScrollComponent"`
- `smali_classes15/X/0XZn.smali:240` — `const-string v0, "PeopleYouMayKnowHScrollComponentSpec"`
- `smali_classes15/X/0XZn.smali:300` — `const-string v1, "updateState:PeopleYouMayKnowHScrollComponent.updateRemovedPeopleState"`
- `smali_classes15/X/0XZn.smali:381` — `const-string v15, "PeopleYouMayKnowHScrollComponent"`
- `smali_classes15/X/0XZn.smali:413` — `const-string v15, "PeopleYouMayKnowHScrollComponent"`
- `smali_classes15/X/0XZn.smali:472` — `iget-object v4, v3, LX/097s;->peopleYouMayKnowLocation:LX/083B;`
- `smali_classes15/X/0XZo.smali:24` — `const-string v3, "pymk"`

### Reels Watch

- Matching smali files: **891**
- Matching smali lines: **1969**
- Matching string resources: **7**

Example files:
- `smali/X/0000.smali`
- `smali/X/00MG.smali`
- `smali_classes10/X/0K8t.smali`
- `smali_classes10/X/0KNM.smali`
- `smali_classes11/X/0Kro.smali`
- `smali_classes11/X/0Ks9.smali`
- `smali_classes11/X/0Luc.smali`
- `smali_classes11/com/facebook/ipc/composer/model/ComposerAutoShortFormPlaylistData$Deserializer.smali`
- `smali_classes11/com/facebook/ipc/composer/model/ComposerAutoShortFormPlaylistData$Serializer.smali`
- `smali_classes11/com/facebook/ipc/composer/model/ComposerAutoShortFormPlaylistData.smali`
- `smali_classes11/com/whatsapp/accountlinking/ipc/api/models/linked/GetStatusAudienceDisplayStringOperation.smali`
- `smali_classes12/X/0Ncw.smali`
- `smali_classes12/X/0Opo.smali`
- `smali_classes12/X/0PTB.smali`
- `smali_classes12/X/0PXR.smali`
- `smali_classes12/X/0PZm.smali`
- `smali_classes12/X/0PaK.smali`
- `smali_classes12/X/0PbE.smali`
- `smali_classes12/X/0PbT.smali`
- `smali_classes12/X/0PcI.smali`

Example string resources:
- `APKTOOL_RENAMED_0x7f1400c7` = Reels
- `APKTOOL_RENAMED_0x7f1400c7` = "Reels-video's"
- `APKTOOL_RENAMED_0x7f1400c7` = Reels
- `APKTOOL_RENAMED_0x7f1400c7` = [Reels#474eafd57c066e587b6a26d8443a8ff5:1]
- `APKTOOL_RENAMED_0x7f1400c7` = סרטוני Reels
- `APKTOOL_RENAMED_0x7f1400c7` = Reels
- `APKTOOL_RENAMED_0x7f1400c7` = Відео Reels

Example code matches:
- `smali/X/0000.smali:3428` — `const-string p0, "Launched on Reels Tab only"`
- `smali/X/0000.smali:14033` — `const-string p0, "reels-keyword"`
- `smali/X/00MG.smali:173` — `const-string v0, "com.facebook.reels.SHARE_TO_REEL"`
- `smali_classes10/X/0K8t.smali:3312` — `invoke-static {v0}, Lcom/facebook/inspiration/reels/composerlanding/landing/header/ReelsComposerLandingHeaderButtonType;->valueOf(Ljava/lang/String;)Lcom/facebook/inspiration/reels/composerlanding/landing/header/ReelsComposerLandingHeaderButtonType;`
- `smali_classes10/X/0K8t.smali:4696` — `new-array v0, p1, [Lcom/facebook/inspiration/reels/composerlanding/landing/header/ReelsComposerLandingHeaderButtonType;`
- `smali_classes10/X/0KNM.smali:3449` — `const-string v2, "Reel preview query returned "`
- `smali_classes11/X/0Kro.smali:862` — `const-string p0, "https://www.instagram.com/reel/"`
- `smali_classes11/X/0Ks9.smali:1585` — `new-instance v9, Lcom/facebook/ipc/composer/model/ComposerAutoShortFormPlaylistData;`
- `smali_classes11/X/0Ks9.smali:1587` — `invoke-direct {v9, v0}, Lcom/facebook/ipc/composer/model/ComposerAutoShortFormPlaylistData;-><init>(Z)V`
- `smali_classes11/X/0Ks9.smali:6209` — `new-array v0, p1, [Lcom/facebook/ipc/composer/model/ComposerAutoShortFormPlaylistData;`
- `smali_classes11/X/0Luc.smali:34` — `const-string v2, "https://www.instagram.com/reel/"`
- `smali_classes11/com/facebook/ipc/composer/model/ComposerAutoShortFormPlaylistData$Deserializer.smali:1` — `.class public final Lcom/facebook/ipc/composer/model/ComposerAutoShortFormPlaylistData$Deserializer;`

### Autoplay

- Matching smali files: **358**
- Matching smali lines: **1041**
- Matching string resources: **0**

Example files:
- `smali/X/00LQ.smali`
- `smali/X/012c.smali`
- `smali_classes10/X/0ItF.smali`
- `smali_classes10/com/facebook/stories/model/NotificationAutoPlayLaunchConfig.smali`
- `smali_classes11/X/0MXN.smali`
- `smali_classes11/X/0NFA.smali`
- `smali_classes11/X/0NSU.smali`
- `smali_classes12/X/0OmK.smali`
- `smali_classes12/X/0OmO.smali`
- `smali_classes13/X/0RXl.smali`
- `smali_classes13/X/0SSC.smali`
- `smali_classes14/X/0Tgv.smali`
- `smali_classes14/X/0Th5.smali`
- `smali_classes14/X/0W31.smali`
- `smali_classes14/X/0W33.smali`
- `smali_classes14/X/0W34.smali`
- `smali_classes14/com/facebook/stories/viewer/datalayer/datafetch/FbStories1x1AutoPlayDataFetch.smali`
- `smali_classes14/com/facebook/stories/viewer/datalayer/datafetch/FbStories1x1AutoPlayV2DataFetch.smali`
- `smali_classes14/com/facebook/stories/viewer/datalayer/datafetch/FbStoriesArchiveCardThenTrayDataFetch.smali`
- `smali_classes14/com/facebook/stories/viewer/datalayer/datafetch/FbStoriesArchiveDataFetch.smali`

Example code matches:
- `smali/X/00LQ.smali:315` — `const-string v1, "IG_VIDEO_AUTOPLAY"`
- `smali/X/012c.smali:6668` — `const-string p0, "RVP_DID_FAIL_AUTOPLAY"`
- `smali_classes10/X/0ItF.smali:1135` — `new-instance v10, Lcom/facebook/stories/model/NotificationAutoPlayLaunchConfig;`
- `smali_classes10/X/0ItF.smali:1137` — `invoke-direct {v10, v0}, Lcom/facebook/stories/model/NotificationAutoPlayLaunchConfig;-><init>(Landroid/os/Parcel;)V`
- `smali_classes10/X/0ItF.smali:6740` — `new-array v0, p1, [Lcom/facebook/stories/model/NotificationAutoPlayLaunchConfig;`
- `smali_classes10/com/facebook/stories/model/NotificationAutoPlayLaunchConfig.smali:1` — `.class public final Lcom/facebook/stories/model/NotificationAutoPlayLaunchConfig;`
- `smali_classes10/com/facebook/stories/model/NotificationAutoPlayLaunchConfig.smali:39` — `sput-object v0, Lcom/facebook/stories/model/NotificationAutoPlayLaunchConfig;->CREATOR:Landroid/os/Parcelable$Creator;`
- `smali_classes10/com/facebook/stories/model/NotificationAutoPlayLaunchConfig.smali:49` — `iput p4, p0, Lcom/facebook/stories/model/NotificationAutoPlayLaunchConfig;->A00:I`
- `smali_classes10/com/facebook/stories/model/NotificationAutoPlayLaunchConfig.smali:51` — `iput p5, p0, Lcom/facebook/stories/model/NotificationAutoPlayLaunchConfig;->A01:I`
- `smali_classes10/com/facebook/stories/model/NotificationAutoPlayLaunchConfig.smali:53` — `iput p6, p0, Lcom/facebook/stories/model/NotificationAutoPlayLaunchConfig;->A02:I`
- `smali_classes10/com/facebook/stories/model/NotificationAutoPlayLaunchConfig.smali:55` — `iput-object p3, p0, Lcom/facebook/stories/model/NotificationAutoPlayLaunchConfig;->A05:Ljava/lang/String;`
- `smali_classes10/com/facebook/stories/model/NotificationAutoPlayLaunchConfig.smali:57` — `iput-object p1, p0, Lcom/facebook/stories/model/NotificationAutoPlayLaunchConfig;->A03:LX/0E0q;`

### Video Quality

- Matching smali files: **44**
- Matching smali lines: **91**
- Matching string resources: **1**

Example files:
- `smali/X/0000.smali`
- `smali/com/facebook/soloader/MergedSoMapping$Invoke_JNI_OnLoad.smali`
- `smali/com/facebook/soloader/SoLoader.smali`
- `smali_classes10/X/0KcM.smali`
- `smali_classes11/com/facebook/composer/publish/api/model/MediaPostParam.smali`
- `smali_classes13/X/0Qpa.smali`
- `smali_classes13/X/0TE9.smali`
- `smali_classes15/X/0Ziv.smali`
- `smali_classes17/X/0ggc.smali`
- `smali_classes19/X/0nvd.smali`
- `smali_classes19/X/0ogM.smali`
- `smali_classes2/X/01Bt.smali`
- `smali_classes2/X/01Of.smali`
- `smali_classes2/X/01Y3.smali`
- `smali_classes2/com/facebook/video/exoserviceclient/FbVpsController.smali`
- `smali_classes21/X/0ven.smali`
- `smali_classes21/X/0vep.smali`
- `smali_classes21/com/facebook/rsys/ended/gen/EndedModel.smali`
- `smali_classes22/com/facebook/smartcapture/config/ChallengeProvider.smali`
- `smali_classes23/X/11Jd.smali`

Example string resources:
- `APKTOOL_RENAMED_0x7f14021a` = "For best live video quality, disconnect other Bluetooth devices. If connected to Wi-Fi, ensure it's not a 2.4 GHz network."

Example code matches:
- `smali/X/0000.smali:4403` — `const-string p0, "data_saver_disable_button"`
- `smali/X/0000.smali:4408` — `const-string p0, "data_saver_enable_button"`
- `smali/com/facebook/soloader/MergedSoMapping$Invoke_JNI_OnLoad.smali:1930` — `.method public static native libmediastreaming_videoqualityquery_so()I`
- `smali/com/facebook/soloader/SoLoader.smali:7955` — `const-string v0, "mediastreaming-videoqualityquery"`
- `smali/com/facebook/soloader/SoLoader.smali:20297` — `const-string v0, "mediastreaming-videoqualityquery"`
- `smali/com/facebook/soloader/SoLoader.smali:20306` — `invoke-static {}, Lcom/facebook/soloader/MergedSoMapping$Invoke_JNI_OnLoad;->libmediastreaming_videoqualityquery_so()I`
- `smali_classes10/X/0KcM.smali:459` — `const-string v5, "lowRamBundleLowerUploadQuality$fbandroid_java_com_facebook_messaging_quicksnap_gating_gating(Lcom/facebook/auth/usersession/FbUserSession;)Z"`
- `smali_classes10/X/0KcM.smali:465` — `const-string v4, "lowRamBundleLowerUploadQuality"`
- `smali_classes11/com/facebook/composer/publish/api/model/MediaPostParam.smali:4498` — `const-string v0, ", videoUploadQuality="`
- `smali_classes13/X/0Qpa.smali:287` — `const-string p0, "videoUploadQuality"`
- `smali_classes13/X/0TE9.smali:10` — `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MediaUploadVideoTranscodeHandler$logVideoQuality$1"`
- `smali_classes15/X/0Ziv.smali:20` — `const-string v1, "DATA_SAVER"`

### Download Save

- Matching smali files: **89**
- Matching smali lines: **197**
- Matching string resources: **0**

Example files:
- `smali_classes10/X/0KXX.smali`
- `smali_classes11/com/facebook/composer/publish/api/model/MediaPostParam.smali`
- `smali_classes12/X/0QEh.smali`
- `smali_classes13/X/0Qpa.smali`
- `smali_classes13/X/0Qzw.smali`
- `smali_classes13/X/0SQT.smali`
- `smali_classes13/X/0Sgs.smali`
- `smali_classes13/X/0Sgv.smali`
- `smali_classes13/X/0Sgw.smali`
- `smali_classes13/X/0Shz.smali`
- `smali_classes13/X/0Skp.smali`
- `smali_classes13/X/0Src.smali`
- `smali_classes13/X/0Srq.smali`
- `smali_classes13/X/0SyX.smali`
- `smali_classes13/X/0T2S.smali`
- `smali_classes13/X/0T92.smali`
- `smali_classes13/X/0TAe.smali`
- `smali_classes13/X/0TDK.smali`
- `smali_classes13/X/0TEE.smali`
- `smali_classes13/X/0TG9.smali`

Example code matches:
- `smali_classes10/X/0KXX.smali:10` — `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MediaFileDownloader$downloadMedia$1"`
- `smali_classes11/com/facebook/composer/publish/api/model/MediaPostParam.smali:4094` — `const-string v0, ", inspirationMediaDownloadState="`
- `smali_classes12/X/0QEh.smali:10` — `.field public static final __redex_internal_original_name:Ljava/lang/String; = "DownloadVideoUtils$showVideoDownloadErrorDialog$1$1"`
- `smali_classes13/X/0Qpa.smali:2867` — `const-string p0, "MediaDownloader"`
- `smali_classes13/X/0Qzw.smali:44` — `const-string v0, "InspirationRemoteMediaDownloadControllerOrchestrator"`
- `smali_classes13/X/0SQT.smali:555` — `const-string v4, "BKBloksActionMediaDownloadMultipleImpl"`
- `smali_classes13/X/0SQT.smali:1018` — `const-string v2, "BKBloksActionMediaDownloadMultipleImpl"`
- `smali_classes13/X/0Sgs.smali:12` — `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MediaDownloaderUtil"`
- `smali_classes13/X/0Sgv.smali:12` — `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MediaDownloadManager"`
- `smali_classes13/X/0Sgw.smali:12` — `.field public static final __redex_internal_original_name:Ljava/lang/String; = "InspirationEffectMediaDownloader"`
- `smali_classes13/X/0Sgw.smali:31` — `const-string v0, "InspirationEffectMediaDownloader"`
- `smali_classes13/X/0Shz.smali:31` — `const-string v0, "InspirationRemoteMediaDownloadController"`

### Screenshots

- Matching smali files: **417**
- Matching smali lines: **1570**
- Matching string resources: **0**

Example files:
- `smali/X/0000.smali`
- `smali/X/004k.smali`
- `smali/com/facebook/soloader/MergedSoMapping$Invoke_JNI_OnLoad.smali`
- `smali/com/facebook/soloader/SoLoader.smali`
- `smali_classes10/X/0ItE.smali`
- `smali_classes10/X/0KKq.smali`
- `smali_classes10/X/0KRL.smali`
- `smali_classes10/X/0KSB.smali`
- `smali_classes10/X/0KZz.smali`
- `smali_classes10/X/0Ka4.smali`
- `smali_classes10/X/0Kaq.smali`
- `smali_classes10/X/0Kb0.smali`
- `smali_classes10/X/0Kb3.smali`
- `smali_classes10/X/0Kb4.smali`
- `smali_classes10/com/facebook/directinstall/intent/DirectInstallAppDetails$Screenshot.smali`
- `smali_classes10/com/meta/hatch/ui/settings/support/HatchBugReportScreenshotUtil.smali`
- `smali_classes11/X/0Kro.smali`
- `smali_classes11/X/0LFq.smali`
- `smali_classes11/X/0MR6.smali`
- `smali_classes11/X/0MRO.smali`

Example code matches:
- `smali/X/0000.smali:3038` — `const-string p0, "AdsWithScrollNudgeCTAScreenShotClick"`
- `smali/X/004k.smali:18574` — `const-string v0, "AdsScreenshotDetector$Companion"`
- `smali/X/004k.smali:18739` — `const-string v0, "AdsScreenshotDetector$OnScreenshotCapturedListener"`
- `smali/X/004k.smali:18793` — `const-string v0, "AdsScreenshotDetector"`
- `smali/com/facebook/soloader/MergedSoMapping$Invoke_JNI_OnLoad.smali:688` — `.method public static native libfbacpscreenshotjni_so()I`
- `smali/com/facebook/soloader/SoLoader.smali:12503` — `const-string v0, "fbacpscreenshotjni"`
- `smali/com/facebook/soloader/SoLoader.smali:32299` — `const-string v0, "fbacpscreenshotjni"`
- `smali/com/facebook/soloader/SoLoader.smali:32308` — `invoke-static {}, Lcom/facebook/soloader/MergedSoMapping$Invoke_JNI_OnLoad;->libfbacpscreenshotjni_so()I`
- `smali_classes10/X/0ItE.smali:4114` — `new-instance v10, Lcom/facebook/directinstall/intent/DirectInstallAppDetails$Screenshot;`
- `smali_classes10/X/0ItE.smali:4116` — `invoke-direct {v10, v0}, Lcom/facebook/directinstall/intent/DirectInstallAppDetails$Screenshot;-><init>(Landroid/os/Parcel;)V`
- `smali_classes10/X/0ItE.smali:6225` — `new-array v0, p1, [Lcom/facebook/directinstall/intent/DirectInstallAppDetails$Screenshot;`
- `smali_classes10/X/0KKq.smali:105` — `const-string v7, "TamClientThreadScreenshotNotification"`

### Analytics Tracking

- Matching smali files: **4452**
- Matching smali lines: **21792**
- Matching string resources: **1**

Example files:
- `smali/X/0000.smali`
- `smali/X/0007.smali`
- `smali/X/002u.smali`
- `smali/X/0047.smali`
- `smali/X/004k.smali`
- `smali/X/0059.smali`
- `smali/X/005b.smali`
- `smali/X/00F3.smali`
- `smali/X/00Jw.smali`
- `smali/X/00KH.smali`
- `smali/X/00Kb.smali`
- `smali/X/00Kc.smali`
- `smali/X/00Ke.smali`
- `smali/X/00P3.smali`
- `smali/X/00P7.smali`
- `smali/X/00PB.smali`
- `smali/X/00d9.smali`
- `smali/X/00dZ.smali`
- `smali/X/00iQ.smali`
- `smali/X/00mG.smali`

Example string resources:
- `APKTOOL_RENAMED_0x7f140314` = papayaanalyticstorch

Example code matches:
- `smali/X/0000.smali:998` — `const-string p0, "analytics_claim"`
- `smali/X/0000.smali:2098` — `const-string p0, "extra_tracking_codes"`
- `smali/X/0000.smali:2918` — `const-string p0, ", trackingCode="`
- `smali/X/0000.smali:3858` — `const-string p0, "ads_lwi_boost_cta?ad_account_id=%s&boost_again_id=%s&boost_id=%s&coupon_promotion_group_id=%s&custom_audience_id=%s&draft_id=%s&entry_point_details=%s&page_id=%s&request_data=%s&scroll_to_section=%s&so=%s&source=%s&target_id=%s&tracking_data=%s"`
- `smali/X/0000.smali:3863` — `const-string p0, "ads_lwi_boost_local_awareness?ad_account_id=%s&boost_id=%s&coupon_promotion_group_id=%s&draft_id=%s&entry_point_details=%s&request_data=%s&page_id=%s&scroll_to_section=%s&so=%s&source=%s&tracking_data=%s"`
- `smali/X/0000.smali:3868` — `const-string p0, "ads_lwi_boost_website?ad_account_id=%s&boost_id=%s&coupon_promotion_group_id=%s&custom_audience_id=%s&draft_id=%s&entry_point_details=%s&request_data=%s&page_id=%s&scroll_to_section=%s&so=%s&source=%s&tracking_data=%s"`
- `smali/X/0000.smali:4513` — `const-string p0, "dynamic_analytics_module"`
- `smali/X/0000.smali:6113` — `const-string p0, "tracking_info"`
- `smali/X/0000.smali:6283` — `const-string p0, ", adTrackingCode="`
- `smali/X/0000.smali:8918` — `const-string p0, "ads_lwi_automated_ads?ad_account_id=%s&boost_id=%s&coupon_promotion_group_id=%s&request_data=%s&page_id=%s&scroll_to_section=%s&source=%s&tracking_data=%s"`
- `smali/X/0000.smali:8923` — `const-string p0, "ads_lwi_boost_ig_media?ad_account_id=%s&boost_id=%s&custom_audience_id=%s&draft_id=%s&entry_point_details=%s&is_standalone_ig=%s&page_id=%s&request_data=%s&scroll_to_section=%s&so=%s&source=%s&target_id=%s&tracking_data=%s"`
- `smali/X/0000.smali:8928` — `const-string p0, "ads_lwi_boost_lead_gen?ad_account_id=%s&boost_id=%s&coupon_promotion_group_id=%s&entry_point_details=%s&page_id=%s&request_data=%s&scroll_to_section=%s&so=%s&source=%s&tracking_data=%s"`

### Comments

- Matching smali files: **26**
- Matching smali lines: **37**
- Matching string resources: **0**

Example files:
- `smali_classes15/X/0Zm0.smali`
- `smali_classes16/X/0e3L.smali`
- `smali_classes16/com/facebook/fbshorts/feedback/comments/ui/basicdialog/FbShortsInstagramCommentsDialogFragment.smali`
- `smali_classes19/X/0mDr.smali`
- `smali_classes19/X/0mI5.smali`
- `smali_classes19/X/0oS9.smali`
- `smali_classes20/X/0ri0.smali`
- `smali_classes20/X/0sxr.smali`
- `smali_classes20/X/0syV.smali`
- `smali_classes22/X/0wn2.smali`
- `smali_classes23/X/118u.smali`
- `smali_classes25/X/19BV.smali`
- `smali_classes6/X/07eG.smali`
- `smali_classes6/X/08jk.smali`
- `smali_classes6/X/0970.smali`
- `smali_classes6/X/09JC.smali`
- `smali_classes6/X/09JI.smali`
- `smali_classes6/X/0A55.smali`
- `smali_classes6/X/0AOM.smali`
- `smali_classes7/X/0Aqx.smali`

Example code matches:
- `smali_classes15/X/0Zm0.smali:338` — `const-string v0, "COMMENT_COUNT"`
- `smali_classes16/X/0e3L.smali:280` — `const-string v0, "fb_shorts_instagram_comment_count"`
- `smali_classes16/com/facebook/fbshorts/feedback/comments/ui/basicdialog/FbShortsInstagramCommentsDialogFragment.smali:260` — `const-string v8, "fb_shorts_instagram_comment_count"`
- `smali_classes19/X/0mDr.smali:1200` — `const-string v0, "ig_comment_count"`
- `smali_classes19/X/0mI5.smali:1106` — `const-string v0, "MATCHING_COPYRIGHT_COMMENT_COUNT"`
- `smali_classes19/X/0mI5.smali:1114` — `const-string v0, "MATCHING_COPYRIGHT_DAILY_COMMENT_COUNT"`
- `smali_classes19/X/0oS9.smali:149` — `const-string v1, "nf_midcard_m2_comment_count"`
- `smali_classes20/X/0ri0.smali:108` — `const-string v1, "comment_count"`
- `smali_classes20/X/0ri0.smali:110` — `const-string v0, "COMMENT_COUNT"`
- `smali_classes20/X/0sxr.smali:817` — `const-string v0, "comment_count"`
- `smali_classes20/X/0syV.smali:426` — `const-string v0, "comment_count"`
- `smali_classes22/X/0wn2.smali:232` — `const-string v0, "TOTAL_COMMENT_COUNT"`

### Messages Privacy

- Matching smali files: **204**
- Matching smali lines: **408**
- Matching string resources: **0**

Example files:
- `smali/X/0000.smali`
- `smali_classes10/X/0Ix2.smali`
- `smali_classes10/X/0Ix4.smali`
- `smali_classes10/X/0JyW.smali`
- `smali_classes10/X/0K31.smali`
- `smali_classes10/X/0KE0.smali`
- `smali_classes10/X/0KJF.smali`
- `smali_classes10/X/0KJI.smali`
- `smali_classes10/X/0KQz.smali`
- `smali_classes10/X/0KS8.smali`
- `smali_classes10/com/facebook/messaginginblue/e2ee/readreceipts/ui/activities/MibReadReceiptsSettingsActivity.smali`
- `smali_classes11/X/0NFj.smali`
- `smali_classes12/X/0P8s.smali`
- `smali_classes13/X/0SD9.smali`
- `smali_classes13/X/0TBI.smali`
- `smali_classes14/X/0Tji.smali`
- `smali_classes14/X/0Tlr.smali`
- `smali_classes14/X/0W5J.smali`
- `smali_classes14/X/0W8M.smali`
- `smali_classes14/X/0WRa.smali`

Example code matches:
- `smali/X/0000.smali:8878` — `const-string p0, "active_status"`
- `smali/X/0000.smali:12373` — `const-string p0, "typing_indicator_list_by_thread"`
- `smali_classes10/X/0Ix2.smali:129` — `const-string v0, "read_receipts_settings_params"`
- `smali_classes10/X/0Ix4.smali:121` — `const-string v0, "read_receipts_settings_params"`
- `smali_classes10/X/0JyW.smali:179` — `const-string v0, "message_requests_thread_action_tapped"`
- `smali_classes10/X/0K31.smali:84` — `const-string p0, "accept_message_request"`
- `smali_classes10/X/0KE0.smali:384` — `const-string v2, "read_receipt_fragment_content_tag"`
- `smali_classes10/X/0KJF.smali:342` — `const-string v0, "read_receipt_fragment_content_tag"`
- `smali_classes10/X/0KJI.smali:61` — `const-string v0, "typing_indicator_list_by_client_thread"`
- `smali_classes10/X/0KQz.smali:262` — `const-string v0, "read_receipts_settings_params"`
- `smali_classes10/X/0KS8.smali:53` — `const-string v0, "Failed to get read receipt, exception thrown"`
- `smali_classes10/com/facebook/messaginginblue/e2ee/readreceipts/ui/activities/MibReadReceiptsSettingsActivity.smali:32` — `const-string v4, "read_receipts_settings_params"`

### Notifications

- Matching smali files: **983**
- Matching smali lines: **4406**
- Matching string resources: **0**

Example files:
- `smali/X/0000.smali`
- `smali/X/00Vz.smali`
- `smali/X/00W0.smali`
- `smali/X/00W1.smali`
- `smali/X/0154.smali`
- `smali/X/016d.smali`
- `smali/X/017X.smali`
- `smali/com/facebook/soloader/MergedSoMapping$Invoke_JNI_OnLoad.smali`
- `smali/com/facebook/soloader/SoLoader.smali`
- `smali_classes10/X/0ItF.smali`
- `smali_classes10/X/0ItP.smali`
- `smali_classes10/X/0Itg.smali`
- `smali_classes10/X/0IuD.smali`
- `smali_classes10/X/0IxD.smali`
- `smali_classes10/X/0JzK.smali`
- `smali_classes10/X/0KH3.smali`
- `smali_classes10/X/0KJl.smali`
- `smali_classes10/X/0KK2.smali`
- `smali_classes10/X/0KSJ.smali`
- `smali_classes10/X/0KSX.smali`

Example code matches:
- `smali/X/0000.smali:6118` — `const-string p0, "trending_topics_entry_point"`
- `smali/X/0000.smali:6478` — `const-string p0, ", isTrending="`
- `smali/X/0000.smali:7028` — `const-string p0, "BirthdayComposerAttachmentComponent"`
- `smali/X/0000.smali:7068` — `const-string p0, "CELEBRANT_BIRTHDAY_STORY"`
- `smali/X/0000.smali:8278` — `const-string p0, "REELS_TRENDING_SEARCHES_MIDCARD"`
- `smali/X/0000.smali:12358` — `const-string p0, "trending_topics_privacy_setting_session_id"`
- `smali/X/0000.smali:14223` — `const-string p0, "trending_title"`
- `smali/X/00Vz.smali:7` — `.method public static A00(Landroid/app/NotificationChannel;)V`
- `smali/X/00Vz.smali:11` — `invoke-virtual {p0}, Landroid/app/NotificationChannel;->canBubble()Z`
- `smali/X/00W0.smali:7` — `.method public static A00(Landroid/app/NotificationChannel;)V`
- `smali/X/00W0.smali:11` — `invoke-virtual {p0}, Landroid/app/NotificationChannel;->getConversationId()Ljava/lang/String;`
- `smali/X/00W0.smali:19` — `.method public static A01(Landroid/app/NotificationChannel;)V`

### Appearance

- Matching smali files: **120**
- Matching smali lines: **249**
- Matching string resources: **0**

Example files:
- `smali/X/00NC.smali`
- `smali/X/00NT.smali`
- `smali/X/00XK.smali`
- `smali/X/00XL.smali`
- `smali/X/00Xp.smali`
- `smali/X/012c.smali`
- `smali_classes10/X/0JkX.smali`
- `smali_classes10/X/0JlP.smali`
- `smali_classes10/X/0JlR.smali`
- `smali_classes10/com/crossapp/graphql/facebook/enums/stringdefs/GraphQLMessengerThreadViewModeSet.smali`
- `smali_classes11/X/0KsB.smali`
- `smali_classes11/X/0Kww.smali`
- `smali_classes11/X/0L1q.smali`
- `smali_classes11/X/0L1r.smali`
- `smali_classes11/X/0LuN.smali`
- `smali_classes11/X/0MF2.smali`
- `smali_classes11/X/0MGm.smali`
- `smali_classes11/X/0MOg.smali`
- `smali_classes11/X/0MQ0.smali`
- `smali_classes11/X/0MSd.smali`

Example code matches:
- `smali/X/00NC.smali:818` — `new-instance v0, Landroid/graphics/fonts/FontFamily$Builder;`
- `smali/X/00NC.smali:820` — `invoke-direct {v0, v1}, Landroid/graphics/fonts/FontFamily$Builder;-><init>(Landroid/graphics/fonts/Font;)V`
- `smali/X/00NC.smali:822` — `invoke-virtual {v0}, Landroid/graphics/fonts/FontFamily$Builder;->build()Landroid/graphics/fonts/FontFamily;`
- `smali/X/00NC.smali:832` — `new-instance v0, Landroid/graphics/fonts/FontFamily$Builder;`
- `smali/X/00NC.smali:834` — `invoke-direct {v0, v12}, Landroid/graphics/fonts/FontFamily$Builder;-><init>(Landroid/graphics/fonts/Font;)V`
- `smali/X/00NC.smali:836` — `invoke-virtual {v0}, Landroid/graphics/fonts/FontFamily$Builder;->build()Landroid/graphics/fonts/FontFamily;`
- `smali/X/00NC.smali:846` — `invoke-direct {v2, v0}, Landroid/graphics/Typeface$CustomFallbackBuilder;-><init>(Landroid/graphics/fonts/FontFamily;)V`
- `smali/X/00NC.smali:855` — `invoke-virtual {v2, v0}, Landroid/graphics/Typeface$CustomFallbackBuilder;->addCustomFallback(Landroid/graphics/fonts/FontFamily;)Landroid/graphics/Typeface$CustomFallbackBuilder;`
- `smali/X/00NT.smali:19` — `.method public static A00(Landroid/graphics/fonts/FontFamily;I)Landroid/graphics/fonts/Font;`
- `smali/X/00NT.smali:67` — `invoke-virtual {p0, v1}, Landroid/graphics/fonts/FontFamily;->getFont(I)Landroid/graphics/fonts/Font;`
- `smali/X/00NT.smali:145` — `invoke-virtual {p0}, Landroid/graphics/fonts/FontFamily;->getSize()I`
- `smali/X/00NT.smali:157` — `invoke-virtual {p0, v8}, Landroid/graphics/fonts/FontFamily;->getFont(I)Landroid/graphics/fonts/Font;`

### Navigation

- Matching smali files: **3092**
- Matching smali lines: **16997**
- Matching string resources: **1**

Example files:
- `smali/X/0000.smali`
- `smali/X/0010.smali`
- `smali/X/002o.smali`
- `smali/X/0032.smali`
- `smali/X/003U.smali`
- `smali/X/004q.smali`
- `smali/X/006I.smali`
- `smali/X/0086.smali`
- `smali/X/009L.smali`
- `smali/X/00DQ.smali`
- `smali/X/00Dg.smali`
- `smali/X/00F5.smali`
- `smali/X/00FK.smali`
- `smali/X/00FU.smali`
- `smali/X/00FZ.smali`
- `smali/X/00Go.smali`
- `smali/X/00JX.smali`
- `smali/X/00TH.smali`
- `smali/X/00V1.smali`
- `smali/X/00Wr.smali`

Example string resources:
- `APKTOOL_RENAMED_0x7f140052` = CVV anda disulitkan dan hanya tersedia untuk autoisi pada peranti ini. Anda boleh mematikan autoisi, mengurus CVV anda yang disimpan dan menukar tetapan autoisi tambahan di [Browser settings](browser-settings://) pada bila-bila masa dan men

Example code matches:
- `smali/X/0000.smali:2153` — `const-string p0, "genai_transparency_menu_item_impression"`
- `smali/X/0000.smali:2343` — `const-string p0, "messaginginblue.threadview.features.navigationbar.implementations.gemstone.GemstoneThreadNavigationBar"`
- `smali/X/0000.smali:2348` — `const-string p0, "messaginginblue.threadview.features.navigationbar.implementations.marketplace.MarketplaceNavigationBar"`
- `smali/X/0000.smali:2353` — `const-string p0, "messaginginblue.threadview.features.navigationbar.implementations.publicchats.PublicChatsNavigationBar"`
- `smali/X/0000.smali:3108` — `const-string p0, "CommentsMenuController"`
- `smali/X/0000.smali:3148` — `const-string p0, "EntityMenuDialog"`
- `smali/X/0000.smali:3258` — `const-string p0, "FbShortsMenuDownloadUtil"`
- `smali/X/0000.smali:3473` — `const-string p0, "MenuClickListeners"`
- `smali/X/0000.smali:3578` — `const-string p0, "PAGE_FB_STORY_MENU"`
- `smali/X/0000.smali:4038` — `const-string p0, "bookmarks_menu"`
- `smali/X/0000.smali:4713` — `const-string p0, "feed_sharing_menu_interface_identifier"`
- `smali/X/0000.smali:5103` — `const-string p0, "maisa_help_and_support_bookmark_tile"`

### Media Upload

- Matching smali files: **159**
- Matching smali lines: **510**
- Matching string resources: **0**

Example files:
- `smali/X/00KH.smali`
- `smali/X/00sa.smali`
- `smali/X/00sd.smali`
- `smali/X/00sn.smali`
- `smali/X/00wK.smali`
- `smali/X/017Q.smali`
- `smali/com/facebook/soloader/MergedSoMapping$Invoke_JNI_OnLoad.smali`
- `smali/com/facebook/soloader/SoLoader.smali`
- `smali/com/facebook/superpack/AssetDecompressionException.smali`
- `smali_classes10/X/0JaY.smali`
- `smali_classes11/X/0MUB.smali`
- `smali_classes13/X/0Rsl.smali`
- `smali_classes13/X/0Rt1.smali`
- `smali_classes13/X/0SI9.smali`
- `smali_classes13/X/0SSC.smali`
- `smali_classes13/X/0SV2.smali`
- `smali_classes13/X/0SVg.smali`
- `smali_classes13/X/0Skr.smali`
- `smali_classes13/X/0Sku.smali`
- `smali_classes13/X/0SuN.smali`

Example code matches:
- `smali/X/00KH.smali:596` — `const-string v0, "use_compression"`
- `smali/X/00sa.smali:163` — `.catch Lcom/facebook/superpack/AssetDecompressionException; {:try_start_0 .. :try_end_0} :catch_0`
- `smali/X/00sa.smali:312` — `.catch Lcom/facebook/superpack/AssetDecompressionException; {:try_start_1 .. :try_end_1} :catch_0`
- `smali/X/00sa.smali:379` — `.catch Lcom/facebook/superpack/AssetDecompressionException; {:try_start_3 .. :try_end_3} :catch_0`
- `smali/X/00sa.smali:415` — `.catch Lcom/facebook/superpack/AssetDecompressionException; {:try_start_5 .. :try_end_5} :catch_0`
- `smali/X/00sd.smali:109` — `const-string v0, "Invalid libs compression type: "`
- `smali/X/00sn.smali:876` — `const-string v1, "FbSoLoader unable to determine primary compression type "`
- `smali/X/00wK.smali:111` — `const-string v0, "ZlibCompressionUtil"`
- `smali/X/017Q.smali:2335` — `const-string v3, "exception/compression_error"`
- `smali/com/facebook/soloader/MergedSoMapping$Invoke_JNI_OnLoad.smali:1039` — `.method public static native libimage_quality_utils_so()I`
- `smali/com/facebook/soloader/MergedSoMapping$Invoke_JNI_OnLoad.smali:2620` — `.method public static native libproxygen_lib_utils_compression_so()I`
- `smali/com/facebook/soloader/SoLoader.smali:2046` — `const-string v0, "proxygen_lib_utils_compression"`

## Component inventory

### Activities


### Services


### Receivers


### Providers

