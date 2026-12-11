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
source = source.replace(old, new)
# The custom pipeline supplies clone identity and authority rewrites. Applying
# Hush's separate clone patch first would run two conflicting clone systems.
import os
if os.environ.get('HUBBOOK_EXCLUDE_HUSH_CLONE') == '1':
    old_select = '''selected = [patch["name"] for patch in catalog["patches"] if mode == "all" or patch.get("use")]
expected = 132 if mode == "all" else 127'''
    new_select = '''excluded = {"Clone install under another package name", "AMOLED black theme", "Disable Play Store updates"}
services_mode = __import__("os").environ.get("HUBBOOK_SERVICES_MODE", "microhub")
if services_mode not in ("google", "microhub"):
    raise SystemExit("Invalid HubBook services mode")
if mode != "all":
    raise SystemExit("The combined HubBook build requires all-mode selection")
if services_mode == "google":
    excluded.add("GmsCore support")
all_names = {patch["name"] for patch in catalog["patches"]}
if not excluded.issubset(all_names):
    raise SystemExit("An expected exclusion is missing from the Hush patch catalog")
# The base builder reads the pinned upstream catalog, not the catalog generated
# with our adapted bundle. Map the one renamed patch explicitly and fail closed
# if the pinned catalog changes; the patcher also rejects a missing bundle name.
old_theme = "Material You theme"
new_theme = "HubBook glass colors (runtime)"
if sum(patch["name"] == old_theme for patch in catalog["patches"]) != 1 or new_theme in all_names:
    raise SystemExit("Unexpected upstream runtime theme catalog")
selected = [new_theme if patch["name"] == old_theme else patch["name"]
            for patch in catalog["patches"] if patch["name"] not in excluded]
required_glass = {"Tab bar at the bottom", "Post menu items", "Home header text", "Force dark mode", "HubBook glass colors (runtime)"}
required_features = {"Hide Reels in the feed", "Hide Stories tray", "Hide suggested stories",
                     "Block background-return feed refresh", "Allow screenshots", "Block screenshot detection",
                     "Hide typing indicator", "Hide read receipts", "Tap to play", "Picture-in-picture",
                     "Keep playing in the background", "View stories anonymously", "Hide tab badges",
                     "Block promotional notifications", "Hide the Reels tab", "Default playback quality",
                     "Post action buttons", "Download any video", "Download any photo",
                     "Clean up Reels", "Upload Stories in HD"}
if not (required_glass | required_features).issubset(selected):
    raise SystemExit("Required glass or selected feature hooks missing from selected patches")
if ("GmsCore support" in selected) != (services_mode == "microhub"):
    raise SystemExit("GmsCore patch selection disagrees with services mode")
expected = 128 if services_mode == "google" else 129'''
    if source.count(old_select) != 1:
        raise SystemExit('Standard patch selection changed; refusing to modify selection')
    source = source.replace(old_select, new_select)
if os.environ.get('HUBBOOK_MAVEN_MIRROR') == '1':
    anchor = 'echo "[3/8] Building the desktop Superpack decoder"'
    mirror = '''python3 - "$hushfacebook_dir/scripts/superpack-desktop/settings.gradle.kts" <<'MIRRORPY'
import pathlib, sys
path = pathlib.Path(sys.argv[1])
text = path.read_text()
old = 'mavenCentral()'
if text.count(old) != 1:
    raise SystemExit('Unexpected decoder repository definition')
path.write_text(text.replace(old, 'maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }'))
MIRRORPY
'''
    if source.count(anchor) != 1:
        raise SystemExit('Standard decoder step changed; refusing mirror substitution')
    source = source.replace(anchor, mirror + anchor)
pathlib.Path(sys.argv[2]).write_text(source)
PY
bash "$tmp/build.sh" "$input" "$out" all
