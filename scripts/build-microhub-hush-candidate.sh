#!/usr/bin/env bash
# Diagnostic only: the candidate lacks the custom HubBook modules and must not
# be distributed as the requested combined build. No standard script changes.
set -euo pipefail
if [[ $# != 3 ]]; then echo "Usage: $0 INPUT.apkm OUTPUT_DIR EXPERIMENTAL_BUNDLE.mpp" >&2; exit 2; fi
input=$(realpath "$1")
out=$(mkdir -p "$2" && realpath "$2")
bundle=$(realpath "$3")
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
export EXPERIMENTAL_BUNDLE="$bundle"
python3 - "$(dirname "$0")/build-facebook-mod.sh" "$tmp/build.sh" <<'PY'
import pathlib, sys
source = pathlib.Path(sys.argv[1]).read_text()
old = '''bundle="$work_dir/tools/patches-${bundle_version}.mpp"
download_verified "$bundle_url" "$bundle" "$bundle_sha256" "$bundle_size"'''
new = '''bundle="${EXPERIMENTAL_BUNDLE:?Expected the experimental patch bundle}"
[[ -s "$bundle" ]] || fail "Experimental patch bundle is missing"'''
if source.count(old) != 1:
    raise SystemExit('Standard build script changed; refusing to substitute bundle')
pathlib.Path(sys.argv[2]).write_text(source.replace(old, new))
PY
bash "$tmp/build.sh" "$input" "$out" all
