#!/usr/bin/env bash
set -euo pipefail

usage() {
    echo "Usage: $0 INPUT.apkm OUTPUT_DIR [PACKAGE] [LABEL]" >&2
    echo "Builds a custom HubBook Facebook APK/APKM without HushFacebook patches." >&2
}

if [[ $# -lt 2 || $# -gt 4 ]]; then
    usage
    exit 2
fi

input="$(realpath "$1")"
output_dir="$(mkdir -p "$2" && realpath "$2")"
package="${3:-com.facebook.hub}"
label="${4:-HubBook}"

readonly input_sha256="b51e35a582ec4791c02a64dc6773d801504e794f771e2be21cdaa4f7eafcc465"
readonly hushfacebook_commit="9e4596668354b003da0dccfa38da300e21a6f19a"
readonly hushfacebook_sha256="f176c461f0bf851d6db74280b4b31de6315f55a446398279eccc2f385a827263"
readonly hushfacebook_size="18843391"
readonly hushfacebook_url="https://codeload.github.com/SysAdminDoc/HushFacebook/tar.gz/${hushfacebook_commit}"
readonly apkeditor_version="1.4.9"
readonly apkeditor_sha256="a9cd40df818845456be6d696de6110c89edf4b0a0580cb83438ed6b25a366e67"
readonly apkeditor_size="7733037"
readonly apkeditor_url="https://github.com/REAndroid/APKEditor/releases/download/V${apkeditor_version}/APKEditor-${apkeditor_version}.jar"
readonly apktool_version="3.0.3"
readonly apktool_sha256="dbf930b076c6b9be08d57c449cacefc3bdd6b71ebd59b3066fc0e1f5b14f9423"
readonly apktool_size="15478013"
readonly apktool_url="https://github.com/iBotPeaches/Apktool/releases/download/v${apktool_version}/apktool_${apktool_version}.jar"

fail() {
    echo "ERROR: $*" >&2
    exit 1
}

[[ -f "$input" ]] || fail "Input APKM is missing: $input"
[[ "$(stat -c '%s' "$input")" == "87794615" ]] || fail "Input is not the inspected 87,794,615-byte APKM"
echo "$input_sha256  $input" | sha256sum --check --status || fail "Input SHA-256 does not match build 707827135"
[[ "$package" =~ ^[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+$ ]] || fail "Invalid package name: $package"

java_bin="${JAVA_HOME:+${JAVA_HOME}/bin/}java"
keytool_bin="${JAVA_HOME:+${JAVA_HOME}/bin/}keytool"
command -v "$java_bin" >/dev/null 2>&1 || fail "JDK 21 or newer is required"
command -v "$keytool_bin" >/dev/null 2>&1 || fail "keytool from JDK 21 or newer is required"
java_version="$("$java_bin" -version 2>&1 | awk -F '"' '/version/ { print $2; exit }')"
java_major="${java_version%%.*}"
if [[ "$java_major" == "1" ]]; then
    java_major="${java_version#1.}"
    java_major="${java_major%%.*}"
fi
[[ "$java_major" =~ ^[0-9]+$ ]] && (( java_major >= 21 )) || fail "JDK 21 or newer is required; found $java_version"

work_dir="$(mktemp -d "${TMPDIR:-/tmp}/modstudio-custom-facebook.XXXXXX")"
trap 'rm -rf "$work_dir"' EXIT
mkdir -p "$work_dir/tools" "$output_dir/apks"

download_verified() {
    local url="$1" target="$2" expected_sha256="$3" expected_size="$4"
    if [[ -f "$target" && "$(stat -c '%s' "$target")" == "$expected_size" ]] &&
        echo "$expected_sha256  $target" | sha256sum --check --status; then
        return
    fi
    mkdir -p "$(dirname "$target")"
    rm -f "$target.part"
    curl --fail --location --silent --show-error --retry 3 --retry-delay 3 --connect-timeout 30 \
        --output "$target.part" "$url"
    [[ "$(stat -c '%s' "$target.part")" == "$expected_size" ]] || fail "Downloaded file has the wrong size: $target"
    echo "$expected_sha256  $target.part" | sha256sum --check --status || fail "Downloaded file has the wrong SHA-256: $target"
    mv "$target.part" "$target"
}

echo "[1/10] Fetching pinned decoder source and Apktool"
download_verified "$hushfacebook_url" "$work_dir/tools/HushFacebook-${hushfacebook_commit}.tar.gz" \
    "$hushfacebook_sha256" "$hushfacebook_size"
download_verified "$apktool_url" "$work_dir/tools/apktool_${apktool_version}.jar" \
    "$apktool_sha256" "$apktool_size"
download_verified "$apkeditor_url" "$work_dir/tools/APKEditor-${apkeditor_version}.jar" \
    "$apkeditor_sha256" "$apkeditor_size"

echo "[2/10] Building the desktop Superpack decoder"
tar -xzf "$work_dir/tools/HushFacebook-${hushfacebook_commit}.tar.gz" -C "$work_dir"
hushfacebook_dir="$work_dir/HushFacebook-${hushfacebook_commit}"
sh "$hushfacebook_dir/gradlew" -p "$hushfacebook_dir/scripts/superpack-desktop" \
    --no-daemon --console=plain --write-verification-metadata sha256 installDist
decoder_lib="$hushfacebook_dir/scripts/superpack-desktop/build/install/superpack-desktop/lib"

echo "[3/10] Extracting the base APK, split APK, Superpack store, metadata, and ARM64 decoder"
python3 - "$input" "$work_dir" <<'PY'
import pathlib
import sys
import zipfile

source = pathlib.Path(sys.argv[1])
work = pathlib.Path(sys.argv[2])
with zipfile.ZipFile(source) as bundle:
    for name, target in (("base.apk", work / "base.apk"), ("split_config.xxhdpi.apk", work / "split_config.xxhdpi.apk")):
        try:
            entry = bundle.getinfo(name)
        except KeyError:
            raise SystemExit(f"APKM is missing {name}")
        with bundle.open(entry) as src, target.open("wb") as dst:
            while chunk := src.read(1024 * 1024):
                dst.write(chunk)

    def read_named(name):
        with zipfile.ZipFile(work / "base.apk") as base:
            try:
                entry = base.getinfo(name)
            except KeyError:
                return None
            with base.open(entry) as src, (work / pathlib.Path(name).name).open("wb") as dst:
                while chunk := src.read(1024 * 1024):
                    dst.write(chunk)
                return entry.file_size

    for name in (
        "assets/secondary-program-dex-jars/store-0.dex.spo",
        "assets/secondary-program-dex-jars/metadata.txt",
    ):
        if read_named(name) is None:
            raise SystemExit(f"Base APK is missing {name}")

    library_name = "lib/arm64-v8a/libsuperpack-jni.so"
    library_size = read_named(library_name)
    if library_size is None:
        for entry in bundle.infolist():
            if entry.is_dir() or not entry.filename.endswith(".apk"):
                continue
            split_path = work / "decoder-split.apk"
            with bundle.open(entry) as src, split_path.open("wb") as dst:
                while chunk := src.read(1024 * 1024):
                    dst.write(chunk)
            with zipfile.ZipFile(split_path) as split:
                if library_name not in split.namelist():
                    continue
                with split.open(library_name) as src, (work / "libsuperpack-jni.so").open("wb") as dst:
                    while chunk := src.read(1024 * 1024):
                        dst.write(chunk)
                library_size = (work / "libsuperpack-jni.so").stat().st_size
                break
    if library_size is None:
        raise SystemExit("No ARM64 Superpack decoder was found in the APKM")
PY
chmod 0555 "$work_dir/libsuperpack-jni.so"

echo "[4/10] Decoding and verifying every secondary DEX"
mkdir -p "$work_dir/decoded"
"$java_bin" -Xmx1g --enable-native-access=ALL-UNNAMED -cp "$decoder_lib/*" \
    hushfacebook.superpack.desktop.DesktopDecode \
    "$work_dir/libsuperpack-jni.so" "$work_dir/store-0.dex.spo" "$work_dir/metadata.txt" "$work_dir/decoded" \
    2>&1 | tee "$output_dir/superpack-decode.log"
grep -q '^VERIFIED ' "$output_dir/superpack-decode.log" || fail "Superpack decoding did not pass integrity verification"

echo "[5/10] Producing a store-less APKM and extracting its base APK"
storeless="$work_dir/facebook-storeless.apkm"
"$java_bin" -Xmx2g "$hushfacebook_dir/scripts/superpack/hushfacebook/superpack/StorelessApk.java" \
    "$input" "$work_dir/decoded" "$storeless" 2>&1 | tee "$output_dir/storeless-conversion.log"
python3 - "$storeless" "$work_dir/storeless-base.apk" <<'PY'
import pathlib
import sys
import zipfile
with zipfile.ZipFile(sys.argv[1]) as bundle, pathlib.Path(sys.argv[2]).open("wb") as dst:
    with bundle.open("base.apk") as src:
        while chunk := src.read(1024 * 1024):
            dst.write(chunk)
PY

echo "[6/10] Decoding base code while preserving compiled resources"
"$java_bin" -Xmx4g -jar "$work_dir/tools/apktool_${apktool_version}.jar" \
    d -f -r "$work_dir/storeless-base.apk" -o "$work_dir/apktool-base" \
    2>&1 | tee "$output_dir/apktool-base-decode.log"

echo "[7/10] Applying custom HubBook modules"
python3 "$(dirname "$0")/custom-facebook-patcher.py" \
    "$work_dir/apktool-base" "$output_dir" "$package" "$label" \
    2>&1 | tee "$output_dir/custom-patch.log"
python3 - "$work_dir/split_config.xxhdpi.apk" "$work_dir/split-unsigned.apk" \
    "$package" "$label" "$(dirname "$0")/facebook_binary_manifest.py" <<'PY' 2>&1 | tee "$output_dir/split-patch.log"
import pathlib
import subprocess
import sys
import zipfile

source, target, package, label, patcher = sys.argv[1:]
manifest_path = pathlib.Path(target + ".manifest")
with zipfile.ZipFile(source) as original, zipfile.ZipFile(target, "w") as rebuilt:
    for entry in original.infolist():
        data = original.read(entry)
        if entry.filename == "AndroidManifest.xml":
            manifest_path.write_bytes(data)
            subprocess.run(
                [sys.executable, patcher, str(manifest_path), str(manifest_path), package, label, "--split-only"],
                check=True,
                stdout=subprocess.DEVNULL,
            )
            data = manifest_path.read_bytes()
        rebuilt.writestr(entry, data)
PY

echo "[8/10] Rebuilding base code with original resources"
"$java_bin" -Xmx4g -jar "$work_dir/tools/apktool_${apktool_version}.jar" \
    b "$work_dir/apktool-base" -o "$work_dir/base-unsigned.apk" \
    2>&1 | tee "$output_dir/apktool-base-build.log"
python3 - "$work_dir/storeless-base.apk" "$work_dir/base-unsigned.apk" "$output_dir/resource-integrity.json" <<'PY'
import hashlib
import json
import pathlib
import sys
import zipfile

source, target, report = sys.argv[1:]
with zipfile.ZipFile(source) as original, zipfile.ZipFile(target) as rebuilt:
    source_arsc = hashlib.sha256(original.read("resources.arsc")).hexdigest()
    target_arsc = hashlib.sha256(rebuilt.read("resources.arsc")).hexdigest()
    source_res = {
        entry.filename: (entry.file_size, entry.CRC)
        for entry in original.infolist()
        if entry.filename.startswith("res/") and not entry.is_dir()
    }
    target_res = {
        entry.filename: (entry.file_size, entry.CRC)
        for entry in rebuilt.infolist()
        if entry.filename.startswith("res/") and not entry.is_dir()
    }
    result = {
        "resourcesArscSha256": source_arsc,
        "rebuiltResourcesArscSha256": target_arsc,
        "resourceFileCount": len(source_res),
        "resourcesPreserved": source_arsc == target_arsc and source_res == target_res,
    }
pathlib.Path(report).write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
if not result["resourcesPreserved"]:
    raise SystemExit("Original Facebook resources were not preserved")
print(f"Verified {len(source_res)} original Facebook resource files and resources.arsc")
PY

echo "[9/10] Signing base and split"
keystore="${MODSTUDIO_KEYSTORE:-$output_dir/signing/hubbook.p12}"
keystore_password="${MODSTUDIO_KEYSTORE_PASSWORD:-hubbook}"
key_alias="${MODSTUDIO_KEY_ALIAS:-hubbook}"
if [[ ! -f "$keystore" ]]; then
    mkdir -p "$(dirname "$keystore")"
    "$keytool_bin" -genkeypair -noprompt -storetype PKCS12 \
        -keystore "$keystore" -storepass "$keystore_password" -keypass "$keystore_password" \
        -alias "$key_alias" -dname "CN=HubBook, O=Mod Studio, C=BD" \
        -validity 3650 -keyalg RSA -keysize 2048 >/dev/null 2>&1
fi
sdk_root="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
[[ -n "$sdk_root" && -d "$sdk_root/build-tools" ]] || fail "Android SDK build-tools were not found"
build_tools="$(find "$sdk_root/build-tools" -mindepth 1 -maxdepth 1 -type d -printf '%f\n' | sort -V | tail -n 1)"
build_tools="$sdk_root/build-tools/$build_tools"
zipalign="$build_tools/zipalign"
apksigner="$build_tools/apksigner"
aapt2="$build_tools/aapt2"
[[ -x "$zipalign" ]] || fail "zipalign was not found"
[[ -x "$apksigner" ]] || fail "apksigner was not found"
[[ -x "$aapt2" ]] || fail "aapt2 was not found"
"$zipalign" -p -f 4 "$work_dir/base-unsigned.apk" "$work_dir/base-aligned.apk"
"$zipalign" -p -f 4 "$work_dir/split-unsigned.apk" "$work_dir/split-aligned.apk"
"$apksigner" sign --ks "$keystore" --ks-key-alias "$key_alias" \
    --ks-pass "pass:$keystore_password" --key-pass "pass:$keystore_password" \
    --out "$output_dir/apks/base.apk" "$work_dir/base-aligned.apk"
"$apksigner" sign --ks "$keystore" --ks-key-alias "$key_alias" \
    --ks-pass "pass:$keystore_password" --key-pass "pass:$keystore_password" \
    --out "$output_dir/apks/split_config.xxhdpi.apk" "$work_dir/split-aligned.apk"
# Merge compiled density resources into the base; the base alone cannot render
# density-only entries such as the startup logo.
"$java_bin" -Xmx4g -jar "$work_dir/tools/APKEditor-${apkeditor_version}.jar" m \
    -i "$output_dir/apks" -o "$work_dir/standalone-unsigned.apk" -clean-meta -validate-modules \
    2>&1 | tee "$output_dir/standalone-merge.log"
python3 "$(dirname "$0")/verify-facebook-resources.py" \
    "$output_dir/apks/base.apk" "$output_dir/apks/split_config.xxhdpi.apk" \
    "$work_dir/standalone-unsigned.apk" "$output_dir/merged-resource-integrity.json"
# Apply a small, reversible icon pass only after the original merged resources
# have been validated. The resource table itself is not recompiled or changed.
python3 "$(dirname "$0")/apply-hubbook-icon-style.py" \
    "$work_dir/standalone-unsigned.apk" "$work_dir/standalone-styled.apk" "$output_dir/icon-style-report.json"
"$zipalign" -p -f 4 "$work_dir/standalone-styled.apk" "$work_dir/standalone-aligned.apk"
"$apksigner" sign --ks "$keystore" --ks-key-alias "$key_alias" \
    --ks-pass "pass:$keystore_password" --key-pass "pass:$keystore_password" \
    --out "$output_dir/HubBook-standalone.apk" "$work_dir/standalone-aligned.apk"

echo "[10/10] Verifying and packaging HubBook"
[[ "$("$aapt2" dump packagename "$output_dir/apks/base.apk")" == "$package" ]] || fail "Base package verification failed"
[[ "$("$aapt2" dump packagename "$output_dir/apks/split_config.xxhdpi.apk")" == "$package" ]] || fail "Split package verification failed"
"$aapt2" dump badging "$output_dir/apks/base.apk" > "$output_dir/apk-metadata.txt"
grep -q "package: name='$package'" "$output_dir/apk-metadata.txt" || fail "Package metadata verification failed"
grep -q "application-label:'$label'" "$output_dir/apk-metadata.txt" || fail "Application label verification failed"
python3 - "$output_dir/HubBook-standalone.apk" "$(dirname "$0")" <<'PY'
import pathlib
import sys
import zipfile

sys.path.insert(0, sys.argv[2])
from facebook_binary_manifest import BinaryManifest, NO_INDEX

with zipfile.ZipFile(sys.argv[1]) as apk:
    manifest = BinaryManifest(apk.read("AndroidManifest.xml"))
attribute = next(
    (
        item
        for item in manifest.root.attributes
        if item.namespace != NO_INDEX
        and manifest.pool.strings[item.name] == "requiredSplitTypes"
    ),
    None,
)
if attribute is not None and manifest._attribute_value(attribute) != "":
    raise SystemExit("Standalone APK still requires a split")
print("Verified standalone APK has no required split dependency")
PY
python3 - "$output_dir/HubBook-standalone.apk" "$output_dir/icon-style-report.json" <<'PY'
import hashlib
import json
import sys
import zipfile
report = json.load(open(sys.argv[2], encoding='utf-8'))
with zipfile.ZipFile(sys.argv[1]) as apk:
    for item in report['changed']:
        for path_key, sha_key in (('resourcePath', 'replacementSha256'), ('originalBackup', 'originalSha256')):
            if hashlib.sha256(apk.read(item[path_key])).hexdigest() != item[sha_key]:
                raise SystemExit(f"Signed APK icon verification failed: {item[path_key]}")
print(f"Verified {len(report['changed'])} styled icons and original backups in signed APK")
PY
"$aapt2" dump badging "$output_dir/HubBook-standalone.apk" > "$output_dir/standalone-metadata.txt"
grep -q "package: name='$package'" "$output_dir/standalone-metadata.txt" || fail "Standalone package verification failed"
grep -q "application-label:'$label'" "$output_dir/standalone-metadata.txt" || fail "Standalone label verification failed"
"$zipalign" -c -p 4 "$output_dir/HubBook-standalone.apk" >/dev/null || fail "Standalone alignment verification failed"
# Re-decode the actual signed APK to verify the two caller URIs and provider
# matcher survived smali assembly and standalone resource merging.
"$java_bin" -Xmx4g -jar "$work_dir/tools/apktool_${apktool_version}.jar" \
    d -f -r "$output_dir/HubBook-standalone.apk" -o "$work_dir/verify-standalone" \
    > "$output_dir/standalone-code-verify.log" 2>&1
python3 - "$work_dir/verify-standalone" "$package" <<'PY'
import pathlib
import sys
root = pathlib.Path(sys.argv[1])
package = sys.argv[2]
old = "com.facebook.katana.ClientMessagePushDedupInfoProvider"
new = package + ".ClientMessagePushDedupInfoProvider"
for name, expected in (("X/085T.smali", 2), ("com/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl.smali", 1)):
    paths = list(root.glob("smali*/" + name))
    if len(paths) != 1:
        raise SystemExit(f"Missing or duplicate dedup routing target: {name}")
    text = paths[0].read_text(encoding="utf-8")
    if old in text or text.count(new) != expected:
        raise SystemExit(f"Dedup routing verification failed: {name}")
    print(f"Verified {expected} cloned message-dedup authority references in {name}")
PY
"$apksigner" verify --verbose --print-certs "$output_dir/HubBook-standalone.apk" > "$output_dir/signer-certificate.txt" 2>&1
"$apksigner" verify --verbose --print-certs "$output_dir/apks/base.apk" >> "$output_dir/signer-certificate.txt" 2>&1
"$apksigner" verify --verbose --print-certs "$output_dir/apks/split_config.xxhdpi.apk" >> "$output_dir/signer-certificate.txt" 2>&1

python3 - "$output_dir" "$package" "$label" <<'PY'
import pathlib
import sys
import zipfile
out = pathlib.Path(sys.argv[1])
package, label = sys.argv[2:]
with zipfile.ZipFile(out / "HubBook.apkm", "w", compression=zipfile.ZIP_DEFLATED) as bundle:
    for name in ("base.apk", "split_config.xxhdpi.apk"):
        bundle.write(out / "apks" / name, name)
PY
(
    cd "$output_dir"
    sha256sum HubBook-standalone.apk HubBook.apkm apks/base.apk apks/split_config.xxhdpi.apk custom-patch-report.json > SHA256SUMS
)
cat > "$output_dir/INSTALL.txt" <<EOF
HubBook — custom Facebook build
Base Facebook: 589.0.0.103.55 (707827135)
Package: $package
App name: $label
HushFacebook patches used: 0

Install HubBook-standalone.apk directly as a single APK. It includes the
compiled xxhdpi density resources merged from the original split. This APK
also has eight experimental rounded navigation/feed icon variants; original
icon bytes are backed up inside assets/hubbook/original-icons. Screens and
layouts have not been redesigned and no icon animations have been added.

Alternatively, install the APKM with an APKMirror-compatible installer, or install both APKs:
  adb install-multiple apks/base.apk apks/split_config.xxhdpi.apk

This build is signed with a local HubBook key and installs beside stock Facebook.
Keep signing/hubbook.p12 to sign future updates with the same identity. Its default
password is "hubbook" unless MODSTUDIO_KEYSTORE_PASSWORD was changed for the build.
Read custom-patch-report.md for applied, partial, unsupported, and user-skipped modules.
EOF

echo "Built standalone APK: $output_dir/HubBook-standalone.apk"
echo "Built APKM: $output_dir/HubBook.apkm"
echo "Base APK: $output_dir/apks/base.apk"
echo "Report: $output_dir/custom-patch-report.md"
