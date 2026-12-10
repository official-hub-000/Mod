# HubBook selected feature defaults

The two WIP Hush source bundles now use `configure-hubbook-feature-defaults.py` to enable reviewed switches corresponding to parts of the requested custom checklist. The build also requires the corresponding Hush hooks to be selected. The switches remain user-configurable and existing saved values take precedence. This is **not** a claim that every part of a checklist item works on the target Facebook version or that the rest of the requested features are implemented.

| Checklist items | Hush defaults enabled | Important limits |
|---|---|---|
| 15–19 | Hide feed reels, hide the stories tray and in-feed stories, hide Create story, block background-return feed refresh with no time limit | Hiding the stories tray deliberately differs from the reference images, because the selected checklist explicitly asks for it. It can be switched back on. Hush's return-refresh hook is not proof that every kind of refresh is disabled. |
| 23–24 | Tap to play | Also affects stories and music; subject to Hush player hooks and account behavior. |
| 27–28 | Background audio and picture-in-picture | PiP requires Android 12+ and supports the video surfaces implemented upstream, not necessarily every video. |
| 43–45, 47–48 | Allow screenshots, block screenshot detection, hide typing in Facebook's own chats, hide chat read receipts, view stories anonymously | Do not rely on these for privacy without testing: server behavior, replies, reactions and other apps can still reveal activity. |
| 51–53, 55 | Suppress selected birthday, memory and trending notification types; suppress app icon count | The other push types are not intentionally disabled by these settings. Runtime message and security-alert delivery is not proven. |

The adapter checks the pinned upstream notification-kind mapping and its fail-open guards, and rejects mappings containing obvious message, login, password or security names. This is a source-level safeguard, **not** proof that Facebook categorizes every security alert safely or that FCM/MQTT works. Contacts and calendar permissions are still preserved.

CI `48555850304` and `48555850515` compiled the Google-services and MicroHub patch bundles respectively. CI `48556774580` assembled an unpublished Google-services APK from the newer bundle using a throwaway key and passed the existing static Google routing, resources and settings checks. The APK and key were not published. These checks do not verify the new feature defaults in a running app, or establish privacy and push behavior. The MicroHub bundle has not been assembled into an APK in this revision. Neither variant is ready to release. The full glass redesign, other checklist items, persistent production signing and safe no-uninstall migration remain unfinished.
