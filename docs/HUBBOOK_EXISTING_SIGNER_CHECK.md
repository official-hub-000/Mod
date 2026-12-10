# Previously delivered HubBook signing identity

CI run: https://github.com/official-hub-000/Mod/actions/runs/48506584383
Key matches the previously delivered APK: 
Last verification stage: compare APK certificate

The old workflow uploaded its private signing key as a GitHub Actions artifact and used a password visible in the old build script. Treat that identity as potentially exposed. Do not automatically use it to sign further releases. Device installation and the particular version currently installed remain unverified.
