#!/usr/bin/env bash
# Experimental integration. HUBBOOK_SERVICES_MODE=google explicitly excludes
# GmsCore rerouting; the default microhub mode remains separate and opt-in.
set -euo pipefail
if [[ $# != 3 ]]; then echo "Usage: $0 INPUT.apkm OUTPUT_DIR HUSH_BUNDLE.mpp" >&2; exit 2; fi
export HUBBOOK_SERVICES_MODE=${HUBBOOK_SERVICES_MODE:-microhub}
case "$HUBBOOK_SERVICES_MODE" in
  google) apk_name=HubBook-Google-experimental.apk ;;
  microhub) apk_name=HubBook-MicroHub-experimental.apk ;;
  *) echo 'HUBBOOK_SERVICES_MODE must be google or microhub' >&2; exit 2 ;;
esac
input=$(realpath "$1")
out=$(mkdir -p "$2" && realpath "$2")
bundle=$(realpath "$3")
: "${HUBBOOK_KEYSTORE:?Persistent HubBook keystore must be configured}"
: "${HUBBOOK_KEYSTORE_PASSWORD:?HubBook keystore password must be configured}"
: "${HUBBOOK_SIGNER_SHA256:?Expected HubBook signing certificate SHA-256 must be configured}"
[[ -f "$HUBBOOK_KEYSTORE" ]] || { echo 'HubBook signing keystore not found' >&2; exit 1; }
scripts=$(cd "$(dirname "$0")" && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

# Hush clone conflicts with the custom clone pipeline. Two theme patches
# rewrite original resource values; exclude them pending a compatible approach.
# Hush's Play Store patch sets the maximum Android version code, preventing
# switching to the ordinary build and leaving no room for future version bumps.
HUBBOOK_EXCLUDE_HUSH_CLONE=1 HUBBOOK_MAVEN_MIRROR=1 bash "$scripts/build-microhub-hush-candidate.sh" "$input" "$out/hush" "$bundle"
hush="$out/hush/facebook-mod-707827135-all.apk"
python3 - "$input" "$work" <<'PY'
import pathlib, sys, zipfile
with zipfile.ZipFile(sys.argv[1]) as z:
    for name in ('base.apk', 'split_config.xxhdpi.apk'):
        with z.open(name) as src, (pathlib.Path(sys.argv[2]) / name).open('wb') as dst:
            while data := src.read(1024 * 1024): dst.write(data)
PY
curl --fail --location --silent --show-error --retry 3 -o "$work/apktool.jar" \
  'https://github.com/iBotPeaches/Apktool/releases/download/v3.0.3/apktool_3.0.3.jar'
echo "dbf930b076c6b9be08d57c449cacefc3bdd6b71ebd59b3066fc0e1f5b14f9423  $work/apktool.jar" | sha256sum -c
java -Xmx4g -jar "$work/apktool.jar" d -f -r "$hush" -o "$work/decoded" 2>&1 | tee "$out/decode.log"
python3 "$scripts/check-hush-custom-overlap.py" "$work/decoded" "$out/hush-custom-overlap.json" | tee "$out/hush-overlap.log"
python3 "$scripts/apply-custom-with-hush.py" "$work/decoded" "$out" "$out/hush-custom-overlap.json" | tee "$out/custom-patch.log"
python3 "$scripts/rename-hush-menu-entry.py" "$work/decoded" | tee "$out/hub-row.log"
python3 "$scripts/brand-hub-settings-header.py" "$work/decoded" | tee "$out/hub-header.log"
java -Xmx4g -jar "$work/apktool.jar" b "$work/decoded" -o "$work/combined-unsigned.apk" 2>&1 | tee "$out/encode.log"

# Compare original Facebook base + density-split entries against the combined
# resource table. This allows additions for Hush while checking originals.
python3 "$scripts/verify-facebook-resources.py" "$work/base.apk" "$work/split_config.xxhdpi.apk" "$work/combined-unsigned.apk" "$out/original-resource-integrity.json"

tools="${ANDROID_HOME:?Android SDK required}/build-tools/35.0.0"
"$tools/zipalign" -p -f 4 "$work/combined-unsigned.apk" "$work/aligned.apk"
bash "$scripts/sign-hubbook-apk.sh" "$work/aligned.apk" "$out/$apk_name"
"$tools/apksigner" verify --verbose --print-certs "$out/$apk_name" > "$out/signer.txt"
"$tools/aapt" dump badging "$out/$apk_name" > "$out/metadata.txt"
grep -q "package: name='com.facebook.hub'" "$out/metadata.txt"
grep -q "application-label:'HubBook'" "$out/metadata.txt"
grep -q "versionCode='707827135'" "$out/metadata.txt" || { echo 'Unexpected version code; refusing to publish' >&2; exit 1; }
"$tools/zipalign" -c -p 4 "$out/$apk_name"
java -Xmx4g -jar "$work/apktool.jar" d -f -r "$out/$apk_name" -o "$work/verify" > "$out/verify-decode.log" 2>&1
if [[ "$HUBBOOK_SERVICES_MODE" == google ]]; then
  python3 "$scripts/verify-google-hubbook.py" "$work/base.apk" "$work/verify" "$out/route-verification.json"
else
  python3 "$scripts/verify-microhub-hubbook.py" "$work/verify" "$out/route-verification.json"
fi
python3 "$scripts/brand-hub-settings-header.py" --verify "$work/verify" | tee -a "$out/hub-header.log"
python3 "$scripts/verify-glass-hub-settings.py" "$work/verify" | tee "$out/glass-settings.log"
python3 "$scripts/verify-preserved-client-actions.py" "$work/verify" | tee "$out/preserved-client-actions.log"
(cd "$out" && sha256sum "$apk_name" > SHA256SUMS)
echo "Built experimental $HUBBOOK_SERVICES_MODE combined candidate; device and push delivery are not verified."
