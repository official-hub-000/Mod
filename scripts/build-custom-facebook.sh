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

echo "[6/10] Decoding base and split with Apktool"
"$java_bin" -Xmx4g -jar "$work_dir/tools/apktool_${apktool_version}.jar" \
    d -f "$work_dir/storeless-base.apk" -o "$work_dir/apktool-base" \
    2>&1 | tee "$output_dir/apktool-base-decode.log"
"$java_bin" -Xmx2g -jar "$work_dir/tools/apktool_${apktool_version}.jar" \
    d -f -s "$work_dir/split_config.xxhdpi.apk" -o "$work_dir/apktool-split" \
    2>&1 | tee "$output_dir/apktool-split-decode.log"

echo "[7/10] Normalizing resources and applying custom HubBook modules"
python3 - "$work_dir/apktool-base" "$work_dir/apktool-split" "$output_dir/resource-normalization.json" <<'PY'
import json
import pathlib
import shutil
import sys

try:
    from PIL import Image
except ImportError:
    raise SystemExit("Pillow is required to normalize Facebook's non-PNG .png resources")

converted = []
removed_invalid_dirs = []
for raw_root in sys.argv[1:3]:
    root = pathlib.Path(raw_root)
    res_root = root / "res"
    for invalid_dir in sorted(res_root.glob("invalid*")):
        if invalid_dir.is_dir():
            removed_invalid_dirs.append(str(invalid_dir.relative_to(root)))
            shutil.rmtree(invalid_dir)
    for path in sorted(res_root.rglob("*.png")):
        with path.open("rb") as src:
            signature = src.read(12)
        if signature.startswith(b"\x89PNG\r\n\x1a\n"):
            continue
        try:
            with Image.open(path) as image:
                image_format = image.format
                image.load()
                rgba = image.convert("RGBA")
                rgba.save(path, format="PNG", optimize=True)
        except Exception as exc:
            raise SystemExit(f"Cannot normalize resource {path}: {exc}")
        converted.append({"path": str(path.relative_to(root)), "sourceFormat": image_format})
pathlib.Path(sys.argv[3]).write_text(
    json.dumps({"converted": converted, "removedInvalidResourceDirs": removed_invalid_dirs}, indent=2) + "\n",
    encoding="utf-8",
)
print(f"Normalized {len(converted)} non-PNG resources to PNG")
print(f"Removed {len(removed_invalid_dirs)} Apktool invalid resource directories")
PY
python3 "$(dirname "$0")/custom-facebook-patcher.py" \
    "$work_dir/apktool-base" "$output_dir" "$package" "$label" \
    2>&1 | tee "$output_dir/custom-patch.log"
python3 - "$work_dir/apktool-split/AndroidManifest.xml" "$package" <<'PY'
import pathlib
import sys
import xml.etree.ElementTree as ET
path = pathlib.Path(sys.argv[1])
tree = ET.parse(path)
root = tree.getroot()
root.set("package", sys.argv[2])
tree.write(path, encoding="utf-8", xml_declaration=True)
PY

echo "[8/10] Rebuilding base and split"
for resource_xml in "$work_dir/apktool-base/res"/values*/dimens.xml "$work_dir/apktool-base/res/values-ldrtl/drawables.xml"; do
    if [[ -f "$resource_xml" ]]; then
        echo "--- RESOURCE DIAGNOSTIC: ${resource_xml#"$work_dir/apktool-base/"} ---"
        cat "$resource_xml"
    fi
done
"$java_bin" -Xmx4g -jar "$work_dir/tools/apktool_${apktool_version}.jar" \
    b "$work_dir/apktool-base" -o "$work_dir/base-unsigned.apk" \
    2>&1 | tee "$output_dir/apktool-base-build.log"
"$java_bin" -Xmx2g -jar "$work_dir/tools/apktool_${apktool_version}.jar" \
    b "$work_dir/apktool-split" -o "$work_dir/split-unsigned.apk" \
    2>&1 | tee "$output_dir/apktool-split-build.log"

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

echo "[10/10] Verifying and packaging HubBook"
[[ "$("$aapt2" dump packagename "$output_dir/apks/base.apk")" == "$package" ]] || fail "Base package verification failed"
[[ "$("$aapt2" dump packagename "$output_dir/apks/split_config.xxhdpi.apk")" == "$package" ]] || fail "Split package verification failed"
"$aapt2" dump badging "$output_dir/apks/base.apk" > "$output_dir/apk-metadata.txt"
grep -q "package: name='$package'" "$output_dir/apk-metadata.txt" || fail "Package metadata verification failed"
"$apksigner" verify --verbose --print-certs "$output_dir/apks/base.apk" > "$output_dir/signer-certificate.txt" 2>&1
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
    sha256sum HubBook.apkm apks/base.apk apks/split_config.xxhdpi.apk custom-patch-report.json > SHA256SUMS
)
cat > "$output_dir/INSTALL.txt" <<EOF
HubBook — custom Facebook build
Base Facebook: 589.0.0.103.55 (707827135)
Package: $package
App name: $label
HushFacebook patches used: 0

Install the APKM with an APKMirror-compatible installer, or install both APKs:
  adb install-multiple apks/base.apk apks/split_config.xxhdpi.apk

This build is signed with a local HubBook key and installs beside stock Facebook.
Keep signing/hubbook.p12 to sign future updates with the same identity. Its default
password is "hubbook" unless MODSTUDIO_KEYSTORE_PASSWORD was changed for the build.
Read custom-patch-report.md for applied, partial, unsupported, and user-skipped modules.
EOF

echo "Built: $output_dir/HubBook.apkm"
echo "Base APK: $output_dir/apks/base.apk"
echo "Report: $output_dir/custom-patch-report.md"
