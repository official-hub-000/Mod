# HubBook glass concept

This is an interactive visual mockup, **not** the Facebook/HubBook Android app. It uses fictional content and no accounts, APIs, analytics, or network requests. Navigation, reactions and dark-mode switching are demonstration interactions. Actions such as posting, video playback, messaging and notifications are not connected.

Run locally:

```sh
python3 -m http.server 4173 --bind 0.0.0.0 --directory design
```

Open `/gallery.html` for the screen library: 120 illustrative screens across 12 collections, each previewable in five visual styles. The `pages/` folder contains individual high-resolution images and an index of those screen concepts; several screens use shared layout templates. Search and category filters narrow the library; the heart button saves screen/style combinations in the browser's local storage. Open **Saved** to copy your choices. The saved grid shows matches for the currently selected style, while the copied list includes every saved style. Browser storage can be cleared by the user or browser.

Open `/glass-home.html` for the new home-screen concept based on the user's reference image: a blue-gray translucent header and floating navigation, white post card, rounded stories, and iOS-inspired outline icons. The coastal image and story portraits were cropped from the user's supplied reference. The Like control is demonstrative; other controls explain that they are not connected. Open `/` for the original home-feed concept. These layouts adapt to mobile and desktop, support keyboard focus, and respect `prefers-reduced-motion`.

`assets/coastal-morning.jpg` is generated illustrative artwork. The mockup does not modify the signed Facebook APK or claim to preserve Facebook functionality. Adapting the concept to the existing app requires identifying and testing its obfuscated, account-dependent UI components; see `docs/HUBBOOK_IOS_DESIGN.md` and `docs/HUBBOOK_NAVIGATION_TRACE.md`.
