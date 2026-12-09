# Experimental MicroHub HubBook build failure

No combined APK was published.

```
INFO: Applied: Hide tab badges
INFO: Applied: Hide tabs
INFO: Applied: Hide the Feeds header
INFO: Applied: Hide the Get Messenger card
INFO: Applied: Hide the Reels tab
INFO: Applied: Hide the Reels tab dot
INFO: Applied: Hide typing indicator
INFO: Applied: Hold a reel for 2x
INFO: Applied: Hold back analytics uploads
INFO: Applied: Home header text
INFO: Applied: Hushfacebook in the Menu
INFO: Applied: Hushfacebook settings
INFO: Applied: Install beside Meta's apps
INFO: Applied: Keep feed videos muted
INFO: Applied: Keep playing in the background
INFO: Applied: Keep post dates
INFO: Applied: Keep the progress bar
INFO: Applied: Keep the reel speed
INFO: Applied: Local profile counts
INFO: Applied: Longer music on photo stories
INFO: Applied: Marketplace only
INFO: Applied: Newest reels first
INFO: Applied: Open Messenger from the top bar
INFO: Applied: Open comments at full height
INFO: Applied: Open comments with a gesture
INFO: Applied: Open in Facebook from the share menu
INFO: Applied: Open links in external browser
INFO: Applied: Open on a chosen tab
INFO: Applied: Photo carousel
INFO: Applied: Pick the app icon
INFO: Applied: Picture-in-picture
INFO: Applied: Pinch to zoom
INFO: Applied: Post action buttons
INFO: Applied: Post menu items
INFO: Applied: Remove the gap above Marketplace listings
INFO: Applied: Restore screens on re-signed builds
INFO: Applied: Resume long videos
INFO: Applied: Round stories tray
INFO: Applied: Sanitize sharing links
INFO: Applied: Save files to Downloads
INFO: Applied: Saved button in search
INFO: Applied: Search date range
INFO: Applied: Search inside profiles
INFO: Applied: Search posts tab
INFO: Applied: See who shared
INFO: Applied: Send chat photos and videos at original quality
INFO: Applied: Share sheet items
INFO: Applied: Share to Facebook chats
INFO: Applied: Show View profile on Marketplace sellers
INFO: Applied: Show full post text
INFO: Applied: Skip location prompts
INFO: Applied: Skip silent parts
INFO: Applied: Start on x86 devices
INFO: Applied: Stop Story auto-advance
INFO: Applied: Stop update prompts
INFO: Applied: Story viewer taps
INFO: Applied: Tab bar at the bottom
INFO: Applied: Tag suggestions only after @
INFO: Applied: Tap shows the controls
INFO: Applied: Tap to play
INFO: Applied: Translate posts
INFO: Applied: Turn off HDR brightness
INFO: Applied: Turn off auto-translation
INFO: Applied: Turn off double tap to like
INFO: Applied: Turn off haptics
INFO: Applied: Turn off screen transitions
INFO: Applied: Upload Stories in HD
INFO: Applied: Use the phone's emoji
INFO: Applied: Use the system font
INFO: Applied: Video buffer
INFO: Applied: View stories anonymously
INFO: Applied: Material You theme
INFO: Applied: Disable Play Store updates
INFO: Applied: Badge and logo colors
INFO: Applied: Accent color
INFO: Rebuilding APK...
INFO: Compiling patched dex files
INFO: Copied 3675 unchanged extension classes to 2 DEX files
INFO: Changed 3293 of 283270 classes to mutable
INFO: Writing 3293 new classes to new DEX files
INFO: Processing 3293 classes in parallel (4 threads)
INFO: Wrote 4 dex files to /tmp/modstudio-facebook-mod.EaeQK8/morphe-temp/patching-1796844845499/patcher/patched/newDex
INFO: Stripped 3220 modified classes from 25 original DEX files
INFO: Carried the baseline profile over to 2 DEX files
INFO: Compiling modified resources
INFO: Stripping libs (keeping architectures arm64-v8a, armeabi-v7a, x86, x86_64)
INFO: Stripped 0 lib files
INFO: Decoded 17 of 14605 files on request
INFO: Unescaping strings
INFO: Processing aapt macros
INFO: Generating new resource IDs
INFO: Writing resource APK
INFO: Encoded 3343 of 4173 values in 7 files, 29 resource files and 0 configurations of patches for com.facebook.katana
INFO: Reusing 14389 unchanged archive entries, rebuilding 31 entries, dropping 0 entries, leaving out 31 replaced entries
INFO: Resource APK scan: 300ms write: 1.4s
INFO: Signing APK
INFO: Saved to /home/runner/work/Mod/Mod/output/hush/facebook-mod-707827135-all.apk
INFO: Patching took 55.9 seconds
INFO: Patching result saved to /home/runner/work/Mod/Mod/output/hush/patch-report.json
[8/8] Verifying report, signatures, and packaging
Verified 131 requested patches; output is a single APK
Verified output package: com.facebook.katana
Built: /home/runner/work/Mod/Mod/output/hush/facebook-mod-707827135-all.apk
Report: /home/runner/work/Mod/Mod/output/hush/patch-report.json
Install instructions: /home/runner/work/Mod/Mod/output/hush/INSTALL.txt
/tmp/tmp.Ie5hWWFWfI/apktool.jar: OK
I: Using Apktool 3.0.3 on facebook-mod-707827135-all.apk with 4 threads
I: Baksmaling classes.dex...
I: Baksmaling classes2.dex...
I: Baksmaling classes3.dex...
I: Copying raw resources.arsc...
I: Copying raw AndroidManifest.xml...
I: Baksmaling classes4.dex...
I: Baksmaling classes5.dex...
I: Baksmaling classes6.dex...
I: Baksmaling classes7.dex...
I: Baksmaling classes8.dex...
I: Baksmaling classes9.dex...
I: Baksmaling classes10.dex...
I: Baksmaling classes11.dex...
I: Baksmaling classes12.dex...
I: Baksmaling classes13.dex...
I: Baksmaling classes14.dex...
I: Baksmaling classes15.dex...
I: Baksmaling classes16.dex...
I: Baksmaling classes17.dex...
I: Baksmaling classes18.dex...
I: Baksmaling classes19.dex...
I: Baksmaling classes20.dex...
I: Baksmaling classes21.dex...
I: Baksmaling classes22.dex...
I: Baksmaling classes23.dex...
I: Baksmaling classes24.dex...
I: Baksmaling classes25.dex...
I: Baksmaling classes26.dex...
I: Baksmaling classes27.dex...
I: Baksmaling classes28.dex...
I: Baksmaling classes29.dex...
I: Baksmaling classes30.dex...
I: Baksmaling classes31.dex...
I: Baksmaling classes32.dex...
I: Copying original files...
I: Copying assets...
I: Copying lib...
I: Copying unknown files...
Checked 12 targeted methods; preserving 1 Hush hook(s)
Traceback (most recent call last):
  File "/home/runner/work/Mod/Mod/scripts/apply-custom-with-hush.py", line 22, in <module>
    custom.main()
    ~~~~~~~~~~~^^
  File "/home/runner/work/Mod/Mod/scripts/custom-facebook-patcher.py", line 307, in main
    patched_manifest, manifest_result = patch_manifest(manifest_path.read_bytes(), package, label)
                                        ~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/home/runner/work/Mod/Mod/scripts/facebook_binary_manifest.py", line 594, in patch_manifest
    result = manifest.patch(package, label, full=full)
  File "/home/runner/work/Mod/Mod/scripts/facebook_binary_manifest.py", line 511, in patch
    raise ValueError(
        f"Clone conflicts with stock Facebook: authorities={authority_conflicts}, permissions={permission_conflicts}"
    )
ValueError: Clone conflicts with stock Facebook: authorities=[], permissions=['app.hushfacebook.permission.prod.FB_APP_COMMUNICATION', 'app.hushfacebook.receiver.permission.ACCESS']
```
