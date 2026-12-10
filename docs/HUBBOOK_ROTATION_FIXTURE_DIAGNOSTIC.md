# Signing rotation fixture diagnostic

Run 48512711329 used throwaway keys and isolated emulators; no production keys or user devices were used. This is not a test of the HubBook APK or Facebook login.

```
Android API 28 fixture only	Exercise throwaway keys and data retention	2026-12-10T09:17:14.3164759Z Old-key-only update rejected after rotation.
Android API 28 fixture only	Exercise throwaway keys and data retention	2026-12-10T09:17:14.4608197Z Fixture lineage update and private-data retention checks passed.
Android API 35 fixture only	Exercise throwaway keys and data retention	2026-12-10T09:17:06.8089609Z Old-key-only update rejected after rotation.
Android API 35 fixture only	Exercise throwaway keys and data retention	2026-12-10T09:17:06.9361707Z Fixture lineage update and private-data retention checks passed.
```

These results do not establish that all old-key attacks are blocked, or that an installed HubBook can be updated in place. Version codes, exact signer, device version, server-side checks and lineage security remain unresolved.
