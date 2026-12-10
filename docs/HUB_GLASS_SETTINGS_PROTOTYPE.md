# Experimental glass-inspired Hub settings

This is an **early settings-screen-only implementation**, not the requested whole-app glass redesign. The approved home, feed, menu, navigation and other Facebook surfaces remain unchanged. The new surfaces use opaque blue-gray gradients and rounded cards; they do not perform live backdrop blur and are not a recreation of the full visual reference. Hushfacebook remains the settings engine and attribution is retained.

`scripts/prepare-glass-hub-settings.py` adapts two pinned Hush extension Java classes, programmatically changing the settings screen palette, card shape, search shape and page background in light/dark modes. It does not alter original Facebook resource values. Its anchor checks refuse an unexpected source version. Unit tests check source transformation and text colour contrast against the chosen endpoints. CI run `48477937575` compiled the experimental Hush bundle; it did **not** build a HubBook APK or test the UI on a device.

The experimental pair workflow now selects that bundle and checks a few compiled colour constants after APK assembly. That check is not proof that the gradient is visible or that controls work. The pair cannot currently be built until a persistent signing identity is provisioned; see `HUBBOOK_STABLE_SIGNING.md`. No new glass APK has been published. The standard Google-services build does not yet include the settings prototype.

Remaining work includes the actual whole-app glass interface, iOS-style navigation/icons, compatible theme controls, the unsupported custom modules, and real-device testing of readability, accessibility, interaction, startup, login, coexistence, push, and security alerts.
