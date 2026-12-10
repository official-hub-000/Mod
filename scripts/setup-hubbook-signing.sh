#!/usr/bin/env bash
# Decode a provisioned GitHub Actions secret into the ephemeral runner only.
set -euo pipefail
: "${RUNNER_TEMP:?RUNNER_TEMP is required}"
: "${GITHUB_ENV:?GITHUB_ENV is required}"
: "${HUBBOOK_KEYSTORE_BASE64:?HubBook keystore secret is not configured}"
: "${HUBBOOK_KEYSTORE_PASSWORD:?HubBook keystore password secret is not configured}"
: "${HUBBOOK_SIGNER_SHA256:?HubBook certificate fingerprint variable is not configured}"
[[ "$HUBBOOK_SIGNER_SHA256" =~ ^[[:xdigit:]]{64}$ ]] || { echo 'Invalid HubBook certificate fingerprint' >&2; exit 1; }
umask 077
path="$RUNNER_TEMP/hubbook-signing.p12"
[[ ! -e "$path" ]] || { echo 'Refusing to overwrite runner keystore' >&2; exit 1; }
if ! printf '%s' "$HUBBOOK_KEYSTORE_BASE64" | base64 --decode > "$path" || [[ ! -s "$path" ]]; then
  rm -f "$path"
  echo 'Invalid HubBook keystore secret' >&2
  exit 1
fi
printf 'HUBBOOK_KEYSTORE=%s\n' "$path" >> "$GITHUB_ENV"
echo 'Persistent HubBook signing identity is provisioned for this job.'
