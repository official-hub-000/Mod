# MicroHub built APK routing audit

This inspects the compiled manifest of the previously built experimental debug APK.
It does not verify DEX behavior, push delivery, security alerts, or HubBook integration.

APK SHA-256: `3d7cc676c4d2bd02a91cdf88d0f2077c1a1c0da5b505c7f789aa4fb958f82b95`

## Compiled manifest component blocks

### `org.microg.gms.gcm.PushRegisterService`

```
      E: service (line=375)
        A: android:name(0x01010003)="org.microg.gms.gcm.PushRegisterService" (Raw: "org.microg.gms.gcm.PushRegisterService")
        A: android:process(0x01010011)=":persistent" (Raw: ":persistent")
        E: intent-filter (line=378)
          E: action (line=379)
            A: android:name(0x01010003)="com.google.android.c2dm.intent.REGISTER" (Raw: "com.google.android.c2dm.intent.REGISTER")
          E: action (line=380)
            A: android:name(0x01010003)="com.google.android.c2dm.intent.UNREGISTER" (Raw: "com.google.android.c2dm.intent.UNREGISTER")
          E: category (line=382)
            A: android:name(0x01010003)="android.intent.category.DEFAULT" (Raw: "android.intent.category.DEFAULT")
```

### `org.microg.gms.gcm.PushRegisterReceiver`

```
      E: receiver (line=386)
        A: android:name(0x01010003)="org.microg.gms.gcm.PushRegisterReceiver" (Raw: "org.microg.gms.gcm.PushRegisterReceiver")
        A: android:process(0x01010011)=":persistent" (Raw: ":persistent")
        E: intent-filter (line=389)
          E: action (line=390)
            A: android:name(0x01010003)="com.google.iid.TOKEN_REQUEST" (Raw: "com.google.iid.TOKEN_REQUEST")
```
