#!/usr/bin/env bash
# CI-only test on a disposable emulator: install the previously delivered APK,
# then a lineage-signed test build; never operate on a physical/user device.
# Keys and APKs stay on the runner and are never published by this script.
set -euo pipefail
: "${ANDROID_HOME:?}" "${RUNNER_TEMP:?}" "${GITHUB_WORKSPACE:?}"
old_root="$RUNNER_TEMP/previous-hubbook"
new_apk="$GITHUB_WORKSPACE/output/HubBook-Google-experimental.apk"
report="$GITHUB_WORKSPACE/output/emulator-update-result.json"
work=$(mktemp -d "$RUNNER_TEMP/hubbook-update.XXXXXX")
stage=preflight
result=failed
finish() {
  local code=$?
  STAGE="$stage" RESULT="$result" python3 - "$report" <<'PY'
import json,os,pathlib,sys
path = pathlib.Path(sys.argv[1]); path.parent.mkdir(parents=True,exist_ok=True)
path.write_text(json.dumps({'stage':os.environ['STAGE'], 'result':os.environ['RESULT'],
 'environment':'disposable Android emulator; no real account',
 'scope':'previous delivered APK to throwaway successor key; synthetic app data only',
 'warning':'Not a production key or release. Actual device version, installed APK, user data, login, push, security and visual behavior remain unverified.'},indent=2)+'\n')
PY
  rm -rf "$work"
  exit "$code"
}
trap finish EXIT
old_apk=$(find "$old_root" -type f -name HubBook-standalone.apk -print -quit)
old_key=$(find "$old_root" -type f -name '*.p12' -print -quit)
[[ -n "$old_apk" && -n "$old_key" && -f "$new_apk" ]] || { echo 'Test inputs missing'; exit 1; }
[[ $(adb get-serialno) == emulator-* && $(adb shell getprop ro.kernel.qemu | tr -d '\r') == 1 ]] || { echo 'Refusing to run outside Android emulator'; exit 1; }
[[ $(adb shell getprop ro.build.version.sdk | tr -d '\r') -ge 28 ]] || { echo 'Android 9 or later required'; exit 1; }
echo '1bef43076e9a3032be1bb35d7fc7af970dcbbd4c33d783f96f9fd712eb8b950e  '"$old_apk" | sha256sum -c
export OLD_SIGNING_PASSWORD
OLD_SIGNING_PASSWORD=$(git -C "$GITHUB_WORKSPACE" show 64a5548:scripts/build-custom-facebook.sh | python3 -c 'import re,sys; s=sys.stdin.read(); m=re.search(r"MODSTUDIO_KEYSTORE_PASSWORD:-([^}]+)",s); assert m; print(m.group(1))')
echo "::add-mask::$OLD_SIGNING_PASSWORD"
old_hash=$(keytool -exportcert -keystore "$old_key" -storetype PKCS12 -storepass:env OLD_SIGNING_PASSWORD -alias hubbook | sha256sum | cut -d ' ' -f1)
[[ "$old_hash" == 470731c65e6bb31aaa1b964ceefb2e616e1baf514f49d25760f22a77b57e665a ]] || { echo 'Unexpected previous certificate'; exit 1; }
tools="$ANDROID_HOME/build-tools/35.0.0"
for apk in "$old_apk" "$new_apk"; do
  "$tools/aapt" dump badging "$apk" > "$work/badging.txt"
  grep -q "^package: name='com.facebook.hub' versionCode='707827135'" "$work/badging.txt"
  # An ARM-only APK cannot run on an x86 emulator without native translation.
  # Report this limitation rather than treating an install failure as an app bug.
  native=$(sed -n "s/^native-code: //p" "$work/badging.txt")
  if [[ -n "$native" ]]; then
    compatible=false
    device_abis=$(adb shell getprop ro.product.cpu.abilist | tr -d '\r')
    IFS=, read -ra abis <<< "$device_abis"
    for abi in "${abis[@]}"; do
      if [[ "$native" == *"'$abi'"* ]]; then compatible=true; fi
    done
    if [[ "$compatible" != true ]]; then
      echo 'Incompatible native ABI: this emulator cannot run the APK; startup/update not tested.'
      exit 1
    fi
  fi
done
if adb shell pm list packages | tr -d '\r' | grep -Fxq 'package:com.facebook.hub'; then
  echo 'Refusing to touch a pre-existing app, even on the emulator'; exit 1
fi
export FIXTURE_PASSWORD=fixture-only-not-a-production-secret
keytool -genkeypair -noprompt -storetype PKCS12 -keystore "$work/successor.p12" -storepass:env FIXTURE_PASSWORD -keypass:env FIXTURE_PASSWORD -alias hubbook -dname 'CN=CI Update Test Only' -validity 1 -keyalg RSA -keysize 2048 >/dev/null 2>&1
new_hash=$(keytool -exportcert -keystore "$work/successor.p12" -storepass:env FIXTURE_PASSWORD -alias hubbook | sha256sum | cut -d ' ' -f1)
"$tools/apksigner" rotate --out "$work/lineage.bin" \
  --old-signer --ks "$old_key" --ks-pass env:OLD_SIGNING_PASSWORD --ks-key-alias hubbook \
  --new-signer --ks "$work/successor.p12" --ks-pass env:FIXTURE_PASSWORD --ks-key-alias hubbook
"$tools/zipalign" -p -f 4 "$new_apk" "$work/aligned.apk"
"$tools/apksigner" sign --ks "$old_key" --ks-pass env:OLD_SIGNING_PASSWORD --ks-key-alias hubbook \
  --next-signer --ks "$work/successor.p12" --ks-pass env:FIXTURE_PASSWORD --ks-key-alias hubbook \
  --lineage "$work/lineage.bin" --rotation-min-sdk-version 28 --out "$work/rotated.apk" "$work/aligned.apk"
"$tools/apksigner" verify --verbose --print-certs "$work/rotated.apk" > "$work/verify.txt"
grep -Fiq "Signer #1 certificate SHA-256 digest: $new_hash" "$work/verify.txt" || { echo 'Successor signing identity mismatch'; exit 1; }
unset OLD_SIGNING_PASSWORD FIXTURE_PASSWORD
stage=install_previous
adb install "$old_apk"
# A rooted, disposable emulator is required to seed a synthetic marker without
# enabling debugging or modifying the real application's production manifest.
stage=seed_synthetic_data
adb root >/dev/null
adb wait-for-device
[[ $(adb shell id -u | tr -d '\r') == 0 ]] || { echo 'Disposable emulator root unavailable'; exit 1; }
adb shell 'echo hubbook-ci-marker > /data/user/0/com.facebook.hub/ci-update-marker'
stage=install_rotated
adb install -r "$work/rotated.apk"
[[ $(adb shell cat /data/user/0/com.facebook.hub/ci-update-marker | tr -d '\r') == hubbook-ci-marker ]] || { echo 'Synthetic data marker lost'; exit 1; }
stage=launch
adb logcat -b crash -c
adb shell monkey -p com.facebook.hub -c android.intent.category.LAUNCHER 1 > "$work/launch.log"
# Allow an early startup crash to surface. This is a test of a local process,
# not a server readiness polling loop.
sleep 25
adb logcat -b crash -d > "$work/logcat.txt"
if grep -Eq 'Process: com\.facebook\.hub([,: ]|$)|>>> com\.facebook\.hub <<<' "$work/logcat.txt"; then
  echo 'HubBook process appears in an Android crash report'; exit 1
fi
if ! adb shell pidof com.facebook.hub | tr -d '\r' | grep -Eq '^[0-9]+( [0-9]+)*$'; then
  echo 'HubBook process is not running after launch'; exit 1
fi
stage=completed
result=passed
echo 'Emulator accepted the rotation update, retained the synthetic marker, and process survived startup.'
