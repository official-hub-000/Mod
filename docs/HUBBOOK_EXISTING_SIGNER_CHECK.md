# Previously delivered HubBook signing identity

CI run: https://github.com/official-hub-000/Mod/actions/runs/48506790631
Key matches the previously delivered APK: 
Last verification stage: compare APK certificate
Detail: 
Key public certificate SHA-256: 470731c65e6bb31aaa1b964ceefb2e616e1baf514f49d25760f22a77b57e665a
APK public certificate SHA-256: 

The old workflow uploaded its private signing key as a GitHub Actions artifact and used a password visible in the old build script. Treat that identity as potentially exposed. Do not automatically use it to sign further releases. Device installation and the particular version currently installed remain unverified.
