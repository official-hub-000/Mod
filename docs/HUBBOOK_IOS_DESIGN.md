# HubBook glass-inspired design direction

This is an incremental design plan, not a claim that Facebook's screens have been redesigned.
HubBook continues to use Facebook's original compiled layouts, rendering code, resources, and networking unless explicitly noted below.

## Visual direction

- Light frosted surfaces with cool blue accents, restrained translucency and softly rounded corners.
- Clear typographic hierarchy, comfortable spacing and legible contrast in light and dark modes.
- Familiar monochrome rounded-line icons that remain compatible with the app's existing tinting.
- Motion should be short and purposeful, preserve touch targets, and follow Android's reduced-motion setting.

## Implemented first pass

- Eight 72 × 72 bitmap variants: home, feed, menu and feedback, each in filled and outlined form.
- The compiled resource table is retained; selected bitmap bytes are replaced after resource merging. Their original byte-for-byte assets are retained inside `assets/hubbook/original-icons/` in the standalone APK.
- Other APK entries are checked for unchanged CRC and size at this step. Other Facebook resources and the existing messaging/push behavior are not deliberately changed by this icon pass.
- These resources are named candidates, not a guarantee Facebook's dynamically rendered UI uses them on every screen or account. On-device appearance and interaction remain untested.
- The split APK/APKM outputs remain unstyled; only the standalone APK contains this first pass.

## Not implemented

- Glass surfaces, card redesigns, navigation layout changes, global typography or color schemes.
- Animated icons and transitions; these require identifying the specific rendered views, animation lifecycle, and accessibility hooks first.
- A full redesign of feed, stories, reels, marketplace, messaging, menus, settings, login, and account-specific screens.

## Next investigation

Identify the actual icon and view implementations used by the user's device and account before altering screen layouts. Facebook's obfuscated Litho/native components and remote configuration can select different layouts. Any future edits should be individually guarded and tested for startup, scrolling, dark mode, touch targets, login, FCM/MQTT delivery, and security alerts. Avoid Android overlays or permission changes that expose Facebook's private content or interrupt notifications.
