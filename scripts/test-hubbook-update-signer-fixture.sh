#!/usr/bin/env bash
# Disposable emulator and synthetic APKs only. No real HubBook key or data.
set -euo pipefail
: "${ANDROID_HOME:?}" "${RUNNER_TEMP:?}"
[[ $(adb get-serialno) == emulator-* && $(adb shell getprop ro.kernel.qemu | tr -d '\r') == 1 ]] || {
  echo 'Refusing to run outside an emulator' >&2; exit 1;
}
if adb shell pm list packages | tr -d '\r' | grep -Fxq 'package:com.facebook.hub'; then
  echo 'Refusing to touch an existing HubBook installation' >&2; exit 1
fi
work=$(mktemp -d "$RUNNER_TEMP/hubbook-signer-fixture.XXXXXXXX")
trap 'rm -rf "$work"' EXIT
tools="$ANDROID_HOME/build-tools/35.0.0"
export HUBBOOK_PREVIOUS_KEYSTORE="$work/old.p12" HUBBOOK_KEYSTORE="$work/new.p12"
export HUBBOOK_PREVIOUS_KEYSTORE_PASSWORD=disposable-ci-only-password HUBBOOK_KEYSTORE_PASSWORD=disposable-ci-only-password
for key in "$HUBBOOK_PREVIOUS_KEYSTORE" "$HUBBOOK_KEYSTORE"; do
  keytool -genkeypair -noprompt -storetype PKCS12 -keystore "$key" \
    -storepass:env HUBBOOK_KEYSTORE_PASSWORD -keypass:env HUBBOOK_KEYSTORE_PASSWORD \
    -alias hubbook -dname 'CN=Disposable HubBook Fixture' -validity 1 -keyalg RSA -keysize 2048 >/dev/null 2>&1
done
export HUBBOOK_PREVIOUS_SIGNER_SHA256="$(keytool -exportcert -keystore "$HUBBOOK_PREVIOUS_KEYSTORE" -storepass:env HUBBOOK_PREVIOUS_KEYSTORE_PASSWORD -alias hubbook | sha256sum | cut -d ' ' -f1)"
export HUBBOOK_SIGNER_SHA256="$(keytool -exportcert -keystore "$HUBBOOK_KEYSTORE" -storepass:env HUBBOOK_KEYSTORE_PASSWORD -alias hubbook | sha256sum | cut -d ' ' -f1)"
for version in 1 2 3; do
  cat > "$work/AndroidManifest.xml" <<EOF
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.facebook.hub" android:versionCode="$version" android:versionName="$version"><uses-sdk android:minSdkVersion="28" android:targetSdkVersion="28"/><application android:label="Disposable Fixture" android:debuggable="true" android:hasCode="false"/></manifest>
EOF
  "$tools/aapt" package -f -M "$work/AndroidManifest.xml" -I "$ANDROID_HOME/platforms/android-35/android.jar" -F "$work/raw-$version.apk"
  "$tools/zipalign" -f 4 "$work/raw-$version.apk" "$work/aligned-$version.apk"
done
for version in 1 3; do
  "$tools/apksigner" sign --ks "$HUBBOOK_PREVIOUS_KEYSTORE" --ks-pass env:HUBBOOK_PREVIOUS_KEYSTORE_PASSWORD \
    --ks-key-alias hubbook --out "$work/old-$version.apk" "$work/aligned-$version.apk"
done
bash scripts/sign-hubbook-update.sh "$work/old-1.apk" "$work/aligned-2.apk" "$work/rotated.apk"
adb install "$work/old-1.apk"
adb shell "run-as com.facebook.hub sh -c 'echo synthetic-fixture-data > files-marker'"
adb install -r "$work/rotated.apk"
[[ $(adb shell run-as com.facebook.hub cat files-marker | tr -d '\r') == synthetic-fixture-data ]] || {
  echo 'Synthetic data marker was lost' >&2; exit 1;
}
if adb install -r "$work/old-3.apk" > "$work/old-retry.log" 2>&1; then
  echo 'Old-key-only fixture update was accepted after rotation' >&2; exit 1
fi
echo 'Disposable fixture update succeeded, retained its marker, and rejected a later old-key-only update.'
