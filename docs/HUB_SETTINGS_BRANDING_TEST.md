# Hub settings header: experimental test

The user reported that the previous experimental APK still looked like Facebook and the settings page displayed Hushfacebook. Both observations are consistent with the build: the approved whole-app glass design has **not** been implemented, and renaming the Menu row did not rename the settings header.

Build `48470206013` makes one narrow visual change on top of the MicroHub experimental build: the Hush-derived settings page header text is `Hub` instead of `Hushfacebook`. It retains Hushfacebook attribution, internal preference keys and the rest of that settings implementation. Other user-visible Hush references and the original Facebook interface may remain. This is not the requested redesign.

- Experimental APK: https://github.com/official-hub-000/Mod/releases/download/hubbook-settings-branding-9d7430b399d7/HubBook-settings-branding-experimental.apk
- SHA-256: `2decef2b763a3c9685e694ae4ff4a0cd86903f911e49bf8867dd6f5020fd8a67`
- Static checks: header literal present after rebuilding, binary manifest and all `res/` files and `resources.arsc` byte-identical to the input experimental APK, existing narrow MicroHub routing checks pass, 24 unit tests pass. Display and behavior are not device-tested.
- It uses a **new disposable signing key** and cannot update earlier HubBook builds. Uninstalling a previous build may erase its data. Don't install merely to check this label if keeping that data matters.
- Still experimental: actual sign-in, FCM/MQTT, alerts, coexistence, security and other service actions require device testing. Do not rely on it for important messages or real accounts.

The paired MicroHub service is unchanged. Standard Google Play services build remains separate.
