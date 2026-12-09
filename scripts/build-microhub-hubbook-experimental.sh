#!/usr/bin/env bash
# Experimental integration; never changes the standard Google services build.
set -euo pipefail
if [[ $# != 3 ]]; then echo "Usage: $0 INPUT.apkm OUTPUT_DIR EXPERIMENTAL_HUSH.mpp" >&2; exit 2; fi
input=$(realpath "$1")
out=$(mkdir -p "$2" && realpath "$2")
bundle=$(realpath "$3")
scripts=$(cd "$(dirname "$0")" && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

# Hush clone patch conflicts with the custom clone pipeline. Record its
# exclusion; custom item 64 supplies the package/label/authority rewrite.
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
python3 "$scripts/check-hush-custom-overlap.py" "$work/decoded" | tee "$out/hush-overlap.log"
python3 "$scripts/custom-facebook-patcher.py" "$work/decoded" "$out" com.facebook.hub HubBook | tee "$out/custom-patch.log"
python3 - "$out" <<'PY'
import json, pathlib, sys
out = pathlib.Path(sys.argv[1])
report = json.loads((out / 'custom-patch-report.json').read_text())
report['hushPatchesApplied'] = 131
report['hushExcluded'] = ['Clone install under another package name (replaced by the custom clone pipeline)']
(out / 'custom-patch-report.json').write_text(json.dumps(report, indent=2) + '\n')
p = out / 'custom-patch-report.md'
text = p.read_text()
old = '- HushFacebook patches used: **0**'
if text.count(old) != 1: raise SystemExit('Unexpected custom report format')
p.write_text(text.replace(old, '- HushFacebook patches reported applied: **131**; Hush clone excluded in favor of custom clone.'))
PY
python3 "$scripts/rename-hush-menu-entry.py" "$work/decoded" | tee "$out/hub-row.log"
java -Xmx4g -jar "$work/apktool.jar" b "$work/decoded" -o "$work/combined-unsigned.apk" 2>&1 | tee "$out/encode.log"

# Compare original Facebook base + density-split entries against the combined
# resource table. This allows additions for Hush while checking originals.
python3 "$scripts/verify-facebook-resources.py" "$work/base.apk" "$work/split_config.xxhdpi.apk" "$work/combined-unsigned.apk" "$out/original-resource-integrity.json"

tools="${ANDROID_HOME:?Android SDK required}/build-tools/35.0.0"
"$tools/zipalign" -p -f 4 "$work/combined-unsigned.apk" "$work/aligned.apk"
keytool -genkeypair -noprompt -storetype PKCS12 -keystore "$work/experimental.p12" -storepass experimental -keypass experimental \
  -alias hubbook -dname 'CN=HubBook Experimental, O=Mod Studio, C=BD' -validity 3650 -keyalg RSA -keysize 2048 >/dev/null 2>&1
"$tools/apksigner" sign --ks "$work/experimental.p12" --ks-key-alias hubbook --ks-pass pass:experimental --key-pass pass:experimental --out "$out/HubBook-MicroHub-experimental.apk" "$work/aligned.apk"
"$tools/apksigner" verify --verbose --print-certs "$out/HubBook-MicroHub-experimental.apk" > "$out/signer.txt"
"$tools/aapt" dump badging "$out/HubBook-MicroHub-experimental.apk" > "$out/metadata.txt"
grep -q "package: name='com.facebook.hub'" "$out/metadata.txt"
grep -q "application-label:'HubBook'" "$out/metadata.txt"
"$tools/zipalign" -c -p 4 "$out/HubBook-MicroHub-experimental.apk"
java -Xmx4g -jar "$work/apktool.jar" d -f -r "$out/HubBook-MicroHub-experimental.apk" -o "$work/verify" > "$out/verify-decode.log" 2>&1
python3 "$scripts/verify-microhub-hubbook.py" "$work/verify" "$out/route-verification.json"
(cd "$out" && sha256sum HubBook-MicroHub-experimental.apk > SHA256SUMS)
echo 'Built experimental combined candidate; device and push delivery are not verified.'
