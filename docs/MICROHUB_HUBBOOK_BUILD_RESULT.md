# Experimental MicroHub HubBook build

Static build checks passed. Device, account, message and security-alert behavior is unverified.

```json
{
  "microhubPackageQuery": true,
  "microhubExtensionPackage": true,
  "microhubReceivePermission": true,
  "spoofedSignatureMetadata": true,
  "preservedContactsCalendar": [
    "android.permission.READ_CALENDAR",
    "android.permission.READ_CONTACTS",
    "android.permission.WRITE_CALENDAR",
    "android.permission.WRITE_CONTACTS"
  ],
  "hubRowLiteral": true,
  "dedupProviderRoute": true,
  "runtimeValidated": false,
  "warning": "Static checks only: registration, message delivery, security and login are not established."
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
