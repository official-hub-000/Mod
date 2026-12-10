#!/usr/bin/env bash
# Sign with the explicitly provisioned HubBook identity. Never generate a key.
# The keystore, password and trusted public certificate digest must be supplied
# by the caller; the password is passed to apksigner by environment reference.
set -euo pipefail
if [[ $# != 2 ]]; then echo 'Usage: sign-hubbook-apk.sh ALIGNED_INPUT.apk OUTPUT.apk' >&2; exit 2; fi
input=$1
output=$2
sdk_root="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
[[ -n "$sdk_root" ]] || { echo 'ANDROID_HOME or ANDROID_SDK_ROOT is required' >&2; exit 1; }
: "${HUBBOOK_KEYSTORE:?HUBBOOK_KEYSTORE is required}"
: "${HUBBOOK_KEYSTORE_PASSWORD:?HUBBOOK_KEYSTORE_PASSWORD is required}"
: "${HUBBOOK_SIGNER_SHA256:?HUBBOOK_SIGNER_SHA256 is required}"
[[ -f "$input" && -f "$HUBBOOK_KEYSTORE" ]] || { echo 'Missing input or signing keystore' >&2; exit 1; }
[[ "$HUBBOOK_SIGNER_SHA256" =~ ^[[:xdigit:]]{64}$ ]] || { echo 'Expected a 64-digit signer SHA-256' >&2; exit 1; }
[[ "$(realpath "$input")" != "$(realpath -m "$output")" ]] || { echo 'Input and output must be different files' >&2; exit 1; }
export HUBBOOK_KEYSTORE_PASSWORD
signer="$sdk_root/build-tools/35.0.0/apksigner"
[[ -x "$signer" ]] || { echo 'Android build-tools 35.0.0 apksigner not found' >&2; exit 1; }
mkdir -p "$(dirname "$output")"
umask 077
tmp=$(mktemp -d "$(dirname "$output")/.hubbook-sign.XXXXXXXX")
trap 'rm -rf "$tmp"' EXIT
"$signer" sign --ks "$HUBBOOK_KEYSTORE" --ks-type PKCS12 --ks-key-alias hubbook \
    --ks-pass env:HUBBOOK_KEYSTORE_PASSWORD --key-pass env:HUBBOOK_KEYSTORE_PASSWORD \
    --out "$tmp/signed.apk" "$input"
"$signer" verify --verbose --print-certs "$tmp/signed.apk" > "$tmp/verification.txt"
python3 - "$tmp/verification.txt" "$HUBBOOK_SIGNER_SHA256" <<'PY'
import re, sys
from pathlib import Path
text = Path(sys.argv[1]).read_text(encoding='utf-8')
certs = re.findall(r'^Signer #(\d+) certificate SHA-256 digest: ([0-9a-fA-F]{64})\s*$', text, re.M)
if len(certs) != 1 or certs[0][0] != '1' or certs[0][1].lower() != sys.argv[2].lower():
    raise SystemExit('APK signing certificate differs from the configured HubBook identity')
PY
mv -f "$tmp/signed.apk" "$output"
echo 'Signed APK with the configured HubBook certificate and verified the certificate digest.'
