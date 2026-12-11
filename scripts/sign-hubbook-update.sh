#!/usr/bin/env bash
# Sign an update using a newly created Android signing lineage. This does not
# provision, back up, or publish either key, or establish what is installed on
# a phone. Only Android 9+ migrations can be evaluated with this configuration.
set -euo pipefail
if [[ $# != 3 ]]; then
  echo 'Usage: sign-hubbook-update.sh PREVIOUS_SIGNED.apk ALIGNED_UPDATE.apk OUTPUT.apk' >&2
  exit 2
fi
previous=$1
input=$2
output=$3
sdk_root="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
: "${sdk_root:?ANDROID_HOME or ANDROID_SDK_ROOT is required}"
: "${HUBBOOK_PREVIOUS_KEYSTORE:?Previous signing keystore is required}"
: "${HUBBOOK_PREVIOUS_KEYSTORE_PASSWORD:?Previous keystore password is required}"
: "${HUBBOOK_PREVIOUS_SIGNER_SHA256:?Previous certificate fingerprint is required}"
: "${HUBBOOK_KEYSTORE:?Successor signing keystore is required}"
: "${HUBBOOK_KEYSTORE_PASSWORD:?Successor keystore password is required}"
: "${HUBBOOK_SIGNER_SHA256:?Successor certificate fingerprint is required}"
for file in "$previous" "$input" "$HUBBOOK_PREVIOUS_KEYSTORE" "$HUBBOOK_KEYSTORE"; do
  [[ -f "$file" ]] || { echo 'A required input file is missing' >&2; exit 1; }
done
for digest in "$HUBBOOK_PREVIOUS_SIGNER_SHA256" "$HUBBOOK_SIGNER_SHA256"; do
  [[ "$digest" =~ ^[[:xdigit:]]{64}$ ]] || { echo 'Certificate fingerprints must be 64 hex digits' >&2; exit 1; }
done
old_digest=${HUBBOOK_PREVIOUS_SIGNER_SHA256,,}
new_digest=${HUBBOOK_SIGNER_SHA256,,}
[[ "$old_digest" != "$new_digest" ]] || { echo 'The successor must use a distinct certificate' >&2; exit 1; }
output_real=$(realpath -m "$output")
for file in "$previous" "$input" "$HUBBOOK_PREVIOUS_KEYSTORE" "$HUBBOOK_KEYSTORE"; do
  [[ "$output_real" != "$(realpath "$file")" ]] || { echo 'Output must not overwrite an input or key' >&2; exit 1; }
done
signer="$sdk_root/build-tools/35.0.0/apksigner"
aapt="$sdk_root/build-tools/35.0.0/aapt"
zipalign="$sdk_root/build-tools/35.0.0/zipalign"
[[ -x "$signer" && -x "$aapt" && -x "$zipalign" ]] || { echo 'Android build-tools 35.0.0 are required' >&2; exit 1; }
export HUBBOOK_PREVIOUS_KEYSTORE_PASSWORD HUBBOOK_KEYSTORE_PASSWORD
mkdir -p "$(dirname "$output")"
umask 077
work=$(mktemp -d "$(dirname "$output")/.hubbook-update.XXXXXXXX")
trap 'rm -rf "$work"' EXIT

# Verify both explicitly supplied certificates before making a lineage. Never
# print passwords, keystore contents, APK contents, or signing material.
old_key_digest=$(keytool -exportcert -keystore "$HUBBOOK_PREVIOUS_KEYSTORE" -storetype PKCS12 \
  -storepass:env HUBBOOK_PREVIOUS_KEYSTORE_PASSWORD -alias hubbook | sha256sum | cut -d ' ' -f1)
new_key_digest=$(keytool -exportcert -keystore "$HUBBOOK_KEYSTORE" -storetype PKCS12 \
  -storepass:env HUBBOOK_KEYSTORE_PASSWORD -alias hubbook | sha256sum | cut -d ' ' -f1)
[[ "$old_key_digest" == "$old_digest" && "$new_key_digest" == "$new_digest" ]] || {
  echo 'A keystore certificate does not match its independently configured fingerprint' >&2; exit 1;
}
"$signer" verify --verbose --print-certs "$previous" > "$work/previous-cert.txt"
"$zipalign" -c -p 4 "$input" >/dev/null
"$aapt" dump badging "$previous" > "$work/previous-badging.txt"
"$aapt" dump badging "$input" > "$work/input-badging.txt"
python3 - "$work/previous-cert.txt" "$old_digest" "$work/previous-badging.txt" "$work/input-badging.txt" <<'PY'
import re, sys
from pathlib import Path
certs = re.findall(r'^Signer #(\d+) certificate SHA-256 digest: ([0-9a-fA-F]{64})\s*$', Path(sys.argv[1]).read_text(), re.M)
if len(certs) != 1 or certs[0][0] != '1' or certs[0][1].lower() != sys.argv[2]:
    raise SystemExit('Previous APK is not signed by the expected certificate')
def badging(path):
    text = Path(path).read_text()
    matches = re.findall(r"^package: name='([^']+)' versionCode='([0-9]+)'", text, re.M)
    if len(matches) != 1:
        raise SystemExit('Could not unambiguously identify APK package/version')
    return matches[0][0], int(matches[0][1])
old_package, old_version = badging(sys.argv[3])
new_package, new_version = badging(sys.argv[4])
if old_package != 'com.facebook.hub' or new_package != old_package:
    raise SystemExit('Both APKs must be the HubBook package')
if new_version < old_version or new_version >= 2147483647:
    raise SystemExit('Update version is lower than the previous APK or leaves no version-code headroom')
PY
"$signer" rotate --out "$work/lineage.bin" \
  --old-signer --ks "$HUBBOOK_PREVIOUS_KEYSTORE" --ks-pass env:HUBBOOK_PREVIOUS_KEYSTORE_PASSWORD --ks-key-alias hubbook \
  --new-signer --ks "$HUBBOOK_KEYSTORE" --ks-pass env:HUBBOOK_KEYSTORE_PASSWORD --ks-key-alias hubbook
"$signer" sign --ks "$HUBBOOK_PREVIOUS_KEYSTORE" --ks-pass env:HUBBOOK_PREVIOUS_KEYSTORE_PASSWORD --ks-key-alias hubbook \
  --next-signer --ks "$HUBBOOK_KEYSTORE" --ks-pass env:HUBBOOK_KEYSTORE_PASSWORD --ks-key-alias hubbook \
  --lineage "$work/lineage.bin" --rotation-min-sdk-version 28 --out "$work/signed.apk" "$input"
"$signer" verify --verbose --print-certs "$work/signed.apk" > "$work/signed-cert.txt"
"$zipalign" -c -p 4 "$work/signed.apk" >/dev/null
python3 - "$work/signed-cert.txt" "$new_digest" <<'PY'
import re, sys
from pathlib import Path
certs = re.findall(r'^Signer #(\d+) certificate SHA-256 digest: ([0-9a-fA-F]{64})\s*$', Path(sys.argv[1]).read_text(), re.M)
if len(certs) != 1 or certs[0][0] != '1' or certs[0][1].lower() != sys.argv[2]:
    raise SystemExit('Update is not signed by the expected successor certificate')
PY
mv -f "$work/signed.apk" "$output"
echo 'Lineage-signed update verified. Device compatibility, account state and key security remain unverified.'
