#!/usr/bin/env bash
set -euo pipefail

usage() {
    echo "Usage: $0 INPUT.apkm OUTPUT_DIR" >&2
    echo "Decodes the pinned Facebook APKM and produces a source/resource inspection report." >&2
}

if [[ $# -ne 2 ]]; then
    usage
    exit 2
fi

input="$(realpath "$1")"
output_dir="$(mkdir -p "$2" && realpath "$2")"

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

java_bin="${JAVA_HOME:+${JAVA_HOME}/bin/}java"
command -v "$java_bin" >/dev/null 2>&1 || fail "JDK 21 or newer is required"
java_version="$("$java_bin" -version 2>&1 | awk -F '"' '/version/ { print $2; exit }')"
java_major="${java_version%%.*}"
if [[ "$java_major" == "1" ]]; then
    java_major="${java_version#1.}"
    java_major="${java_major%%.*}"
fi
[[ "$java_major" =~ ^[0-9]+$ ]] && (( java_major >= 21 )) || fail "JDK 21 or newer is required; found $java_version"

work_dir="$(mktemp -d "${TMPDIR:-/tmp}/modstudio-facebook-inspect.XXXXXX")"
trap 'rm -rf "$work_dir"' EXIT
mkdir -p "$work_dir/tools" "$output_dir"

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

echo "[1/7] Fetching pinned decoder source and Apktool"
download_verified "$hushfacebook_url" "$work_dir/tools/HushFacebook-${hushfacebook_commit}.tar.gz" \
    "$hushfacebook_sha256" "$hushfacebook_size"
download_verified "$apktool_url" "$work_dir/tools/apktool_${apktool_version}.jar" \
    "$apktool_sha256" "$apktool_size"

echo "[2/7] Building the desktop Superpack decoder"
tar -xzf "$work_dir/tools/HushFacebook-${hushfacebook_commit}.tar.gz" -C "$work_dir"
hushfacebook_dir="$work_dir/HushFacebook-${hushfacebook_commit}"
[[ -f "$hushfacebook_dir/scripts/superpack-desktop/build.gradle.kts" ]] || fail "Pinned HushFacebook source was not extracted"
sh "$hushfacebook_dir/gradlew" -p "$hushfacebook_dir/scripts/superpack-desktop" \
    --no-daemon --console=plain --write-verification-metadata sha256 installDist
decoder_lib="$hushfacebook_dir/scripts/superpack-desktop/build/install/superpack-desktop/lib"
[[ -f "$decoder_lib/superpack-desktop.jar" ]] || fail "Desktop decoder build did not produce its jar"

echo "[3/7] Extracting the base APK, Superpack store, metadata, and ARM64 decoder"
python3 - "$input" "$work_dir" <<'PY'
import pathlib
import sys
import zipfile

source = pathlib.Path(sys.argv[1])
work = pathlib.Path(sys.argv[2])
base_path = work / "base.apk"
with zipfile.ZipFile(source) as bundle:
    bases = [entry for entry in bundle.infolist() if entry.filename == "base.apk" and not entry.is_dir()]
    if len(bases) != 1:
        raise SystemExit("APKM must contain exactly one base.apk")
    with bundle.open(bases[0]) as src, base_path.open("wb") as dst:
        while chunk := src.read(1024 * 1024):
            dst.write(chunk)

    def read_named(name):
        with zipfile.ZipFile(base_path) as base:
            try:
                entry = base.getinfo(name)
            except KeyError:
                return None
            if entry.is_dir():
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

echo "[4/7] Decoding and verifying every secondary DEX"
mkdir -p "$work_dir/decoded"
decode_log="$output_dir/superpack-decode.log"
"$java_bin" -Xmx1g --enable-native-access=ALL-UNNAMED -cp "$decoder_lib/*" \
    hushfacebook.superpack.desktop.DesktopDecode \
    "$work_dir/libsuperpack-jni.so" "$work_dir/store-0.dex.spo" "$work_dir/metadata.txt" "$work_dir/decoded" \
    2>&1 | tee "$decode_log"
grep -q '^VERIFIED ' "$decode_log" || fail "Superpack decoding did not pass integrity verification"

echo "[5/7] Producing a store-less APKM and extracting its base APK"
storeless="$work_dir/facebook-storeless.apkm"
"$java_bin" -Xmx2g "$hushfacebook_dir/scripts/superpack/hushfacebook/superpack/StorelessApk.java" \
    "$input" "$work_dir/decoded" "$storeless" 2>&1 | tee "$output_dir/storeless-conversion.log"
[[ -s "$storeless" ]] || fail "Store-less APKM was not produced"
python3 - "$storeless" "$work_dir/storeless-base.apk" <<'PY'
import pathlib
import sys
import zipfile

source = pathlib.Path(sys.argv[1])
target = pathlib.Path(sys.argv[2])
with zipfile.ZipFile(source) as bundle:
    bases = [entry for entry in bundle.infolist() if entry.filename == "base.apk" and not entry.is_dir()]
    if len(bases) != 1:
        raise SystemExit("Store-less APKM must contain exactly one base.apk")
    with bundle.open(bases[0]) as src, target.open("wb") as dst:
        while chunk := src.read(1024 * 1024):
            dst.write(chunk)
PY

echo "[6/7] Decoding resources and smali with Apktool"
"$java_bin" -Xmx4g -jar "$work_dir/tools/apktool_${apktool_version}.jar" \
    d -f "$work_dir/storeless-base.apk" -o "$work_dir/apktool" \
    2>&1 | tee "$output_dir/apktool-decode.log"

echo "[7/7] Analyzing decoded Facebook resources and code"
python3 "$(dirname "$0")/analyze-facebook.py" "$work_dir/apktool" "$output_dir"
python3 "$(dirname "$0")/extract-facebook-targets.py" "$work_dir/apktool" "$output_dir"

echo "Inspection report: $output_dir/facebook-inspection-report.md"
echo "Evidence JSON: $output_dir/facebook-evidence.json"
