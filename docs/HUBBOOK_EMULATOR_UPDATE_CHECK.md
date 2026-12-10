# HubBook emulator update check

Only a disposable emulator and throwaway successor key were used. No APK or key was published. No real account or phone was tested.

Run: https://github.com/official-hub-000/Mod/actions/runs/48573352055
Build step outcome: success
Emulator test outcome: success

## Emulator result
```json
{
  "stage": "completed",
  "result": "passed",
  "environment": "disposable Android emulator; no real account",
  "scope": "previous delivered APK to throwaway successor key; synthetic app data only",
  "warning": "Not a production key or release. Actual device version, installed APK, user data, login, push, security and visual behavior remain unverified."
}
```

## Static glass check
```
Settings gradient constants present; visual appearance and runtime unverified
```

## Google manifest check
```json
{
  "protectedPushComponents": 28,
  "googleActionsPreserved": [
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.gms.actions.SEARCH_ACTION",
    "com.google.android.gms.auth.api.phone.SMS_RETRIEVED",
    "com.google.android.gms.gcm.ACTION_TASK_READY",
    "com.google.android.gms.wallet.callback.PAYMENT_DATA_CALLBACKS"
  ],
  "googlePermissionsPreserved": [
    "com.google.android.c2dm.permission.RECEIVE"
  ],
  "preservedContactsCalendar": [
    "android.permission.READ_CALENDAR",
    "android.permission.READ_CONTACTS",
    "android.permission.WRITE_CALENDAR",
    "android.permission.WRITE_CONTACTS"
  ],
  "runtimeValidated": false,
  "warning": "Manifest comparison only: delivery, security, login and runtime behavior are unverified."
}
```

## Resource check
```json
{
  "checkedConfigurations": {
    "base": 52045,
    "split": 7782
  },
  "complexEntriesPresenceOnly": 6688,
  "startupLogoResolved": true,
  "errors": [],
  "errorCount": 0,
  "runtimeValidated": false
}
```
