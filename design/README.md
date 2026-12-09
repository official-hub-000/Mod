# HubBook glass concept

This is an interactive visual mockup, **not** the Facebook/HubBook Android app. It uses fictional content and no accounts, APIs, analytics, or network requests. Navigation, reactions and dark-mode switching are demonstration interactions. Actions such as posting, video playback, messaging and notifications are not connected.

Run locally:

```sh
python3 -m http.server 4173 --bind 0.0.0.0 --directory design
```

Open the server in a browser. The layout adapts to mobile and desktop, supports keyboard focus, and respects `prefers-reduced-motion`.

`assets/coastal-morning.jpg` is generated illustrative artwork. The mockup does not modify the signed Facebook APK or claim to preserve Facebook functionality. Adapting the concept to the existing app requires identifying and testing its obfuscated, account-dependent UI components; see `docs/HUBBOOK_IOS_DESIGN.md` and `docs/HUBBOOK_NAVIGATION_TRACE.md`.
