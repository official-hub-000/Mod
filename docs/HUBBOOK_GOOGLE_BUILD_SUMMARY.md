# Google services HubBook integration summary

CI run `48514650954` assembled and checked an unpublished throwaway-key APK; it was not tested on a device and is not a release.

- Hush patches applied: 127; GmsCore support excluded to retain the Google-services path.
- Other exclusions: Hush clone (custom clone instead), Material You and AMOLED (original resources), Play Store updates (maximum version code).
- Custom checklist status counts: {"applied": 12, "partial": 4, "skipped_by_user": 2, "unsupported": 52}.
- Contacts/calendar and selected Google push declarations passed static comparisons against the original input.
- Login, FCM/MQTT delivery, security, coexistence and actual glass appearance remain unverified.
- Many custom items and whole-app redesign remain incomplete. A persistent signing identity is not provisioned.
