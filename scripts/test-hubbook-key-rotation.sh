#!/usr/bin/env bash
# Isolated emulator experiment only. Never use real HubBook signing material.
# Verifies Android accepts a signed lineage update and retains app-private data;
# a separate old-key-only update attempt probes, but does not prove, resistance
# to a compromised former key. No part of this script publishes an APK or key.
set -euo pipefail
: "${ANDROID_HOME:?ANDROID_HOME is required}"
: "${RUNNER_TEMP:?RUNNER_TEMP is required}"
work=$(mktemp -d "$RUNNER_TEMP/hubbook-lineage.XXXXXXXX")
trap 'rm -rf "$work"' EXIT
pkg=example.hubbook.rotationtest
build="$ANDROID_HOME/build-tools/35.0.0"
android_jar="$ANDROID_HOME/platforms/android-35/android.jar"
password=fixture-password-not-a-real-secret
for label in original successor; do
  keytool -genkeypair -noprompt -keystore "$work/$label.p12" -storetype PKCS12 \
    -storepass "$password" -keypass "$password" -alias fixture -dname "CN=Fixture $label" \
    -validity 1 -keyalg RSA -keysize 2048 > /dev/null 2>&1
done
"$build/apksigner" rotate --out "$work/lineage.bin" \
  --old-signer --ks "$work/original.p12" --ks-pass "pass:$password" --ks-key-alias fixture \
  --new-signer --ks "$work/successor.p12" --ks-pass "pass:$password" --ks-key-alias fixture

make_apk() {
  local code=$1
  cat > "$work/AndroidManifest.xml" <<EOF
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="$pkg" android:versionCode="$code" android:versionName="$code"><uses-sdk android:minSdkVersion="28" android:targetSdkVersion="28"/><application android:label="Rotation Test" android:debuggable="true" android:hasCode="false"/></manifest>
EOF
  "$build/aapt" package -f -M "$work/AndroidManifest.xml" -I "$android_jar" -F "$work/raw-$code.apk"
  "$build/zipalign" -f 4 "$work/raw-$code.apk" "$work/aligned-$code.apk"
}
for code in 1 2 3 4; do make_apk "$code"; done
sign_old() {
  "$build/apksigner" sign --ks "$work/original.p12" --ks-pass "pass:$password" --ks-key-alias fixture \
    --out "$work/old-$1.apk" "$work/aligned-$1.apk"
}
sign_rotated() {
  "$build/apksigner" sign --ks "$work/original.p12" --ks-pass "pass:$password" --ks-key-alias fixture \
    --next-signer --ks "$work/successor.p12" --ks-pass "pass:$password" --ks-key-alias fixture \
    --lineage "$work/lineage.bin" --rotation-min-sdk-version 28 \
    --out "$work/rotated-$1.apk" "$work/aligned-$1.apk"
}
sign_old 1
sign_rotated 2
sign_old 3
sign_rotated 4
"$build/apksigner" verify --verbose --print-certs "$work/rotated-2.apk"
"$build/apksigner" lineage --in "$work/rotated-2.apk" --print-certs
adb wait-for-device
adb install "$work/old-1.apk"
adb shell "run-as $pkg sh -c 'mkdir -p files && echo data-before-update > files/keep-me'"
adb install -r "$work/rotated-2.apk"
[[ $(adb shell run-as "$pkg" cat files/keep-me | tr -d '\r') == data-before-update ]]
# Observe whether an old-key-only package can be installed after rotation.
# Whether accepted or rejected is a security finding, not an instruction to
# modify the user's phone. Do not run this against a real package/device.
if adb install -r "$work/old-3.apk" > "$work/old-retry.log" 2>&1; then
  echo 'SECURITY FINDING: old-key-only update was accepted after rotation.'
  echo 'old_key_update=accepted' >> "$GITHUB_OUTPUT"
else
  echo 'Old-key-only update rejected after rotation.'
  echo 'old_key_update=rejected' >> "$GITHUB_OUTPUT"
fi
adb install -r "$work/rotated-4.apk"
[[ $(adb shell run-as "$pkg" cat files/keep-me | tr -d '\r') == data-before-update ]]
echo 'Fixture lineage update and private-data retention checks passed.'
