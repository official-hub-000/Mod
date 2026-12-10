# Previously delivered HubBook signing identity

CI run: https://github.com/official-hub-000/Mod/actions/runs/48507193476
Key matches the previously delivered APK: true
Last verification stage: compare APK certificate
Detail: 
Key public certificate SHA-256: 470731c65e6bb31aaa1b964ceefb2e616e1baf514f49d25760f22a77b57e665a
APK public certificate SHA-256: 470731c65e6bb31aaa1b964ceefb2e616e1baf514f49d25760f22a77b57e665a
## Public APK verification output
```
V3.0 Signer: certificate DN: CN=HubBook, O=Mod Studio, C=BD
V3.0 Signer: certificate SHA-256 digest: 470731c65e6bb31aaa1b964ceefb2e616e1baf514f49d25760f22a77b57e665a
V3.0 Signer: certificate SHA-1 digest: adffdad09f911a9b62195172d4561fb9d4f2d384
V3.0 Signer: certificate MD5 digest: d5c7f3fa3947060e3873cd5861be8ca3
```

The old workflow uploaded its private signing key as a GitHub Actions artifact and used a password visible in the old build script. Treat that identity as potentially exposed. Do not automatically use it to sign further releases. Device installation and the particular version currently installed remain unverified.
