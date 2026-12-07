#!/usr/bin/env bash
set -euo pipefail

usage() {
    echo "Usage: $0 INPUT.apkm OUTPUT_DIR [defaults|all]" >&2
    echo "Builds the pinned Facebook 589.0.0.103.55 (707827135) mod." >&2
}

if [[ $# -lt 2 || $# -gt 3 ]]; then
    usage
    exit 2
fi

input="$(realpath "$1")"
output_dir="$(mkdir -p "$2" && realpath "$2")"
patch_set="${3:-defaults}"
case "$patch_set" in
    defaults|all) ;;
    *) usage; exit 2 ;;
esac

readonly input_sha256="b51e35a582ec4791c02a64dc6773d801504e794f771e2be21cdaa4f7eafcc465"
readonly hushfacebook_commit="9e4596668354b003da0dccfa38da300e21a6f19a"
readonly hushfacebook_sha256="f176c461f0bf851d6db74280b4b31de6315f55a446398279eccc2f385a827263"
readonly hushfacebook_size="18843391"
readonly hushfacebook_url="https://codeload.github.com/SysAdminDoc/HushFacebook/tar.gz/${hushfacebook_commit}"
readonly bundle_version="0.27.0"
readonly bundle_sha256="4ada487d8d55480592fe2bfca601638f9bf953a02feee23cc4a394fe11e4ca99"
readonly bundle_size="11372884"
readonly morphe_version="2.6.3"
readonly morphe_sha256="21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628"
readonly morphe_size="48818127"
readonly bundle_url="https://github.com/SysAdminDoc/HushFacebook/releases/download/v${bundle_version}/patches-${bundle_version}.mpp"
readonly morphe_url="https://github.com/MorpheApp/morphe-desktop/releases/download/v${morphe_version}/morphe-desktop-${morphe_version}-all.jar"

fail() {
    echo "ERROR: $*" >&2
    exit 1
}

[[ -f "$input" ]] || fail "Input APKM is missing: $input"
[[ "$(stat -c '%s' "$input")" == "87794615" ]] || fail "Input is not the inspected 87,794,615-byte APKM"
echo "$input_sha256  $input" | sha256sum --check --status || fail "Input SHA-256 does not match build 707827135"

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

work_dir="$(mktemp -d "${TMPDIR:-/tmp}/modstudio-facebook-mod.XXXXXX")"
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

echo "[1/8] Downloading pinned Morphe CLI and HushFacebook bundle"
morphe_jar="${MORPHE_DESKTOP_JAR:-$work_dir/tools/morphe-desktop-${morphe_version}-all.jar}"
if [[ -n "${MORPHE_DESKTOP_JAR:-}" ]]; then
    [[ -f "$morphe_jar" ]] || fail "MORPHE_DESKTOP_JAR does not exist: $morphe_jar"
    echo "$morphe_sha256  $morphe_jar" | sha256sum --check --status || fail "MORPHE_DESKTOP_JAR is not the pinned v${morphe_version} release"
else
    download_verified "$morphe_url" "$morphe_jar" "$morphe_sha256" "$morphe_size"
fi
bundle="$work_dir/tools/patches-${bundle_version}.mpp"
download_verified "$bundle_url" "$bundle" "$bundle_sha256" "$bundle_size"

echo "[2/8] Fetching pinned HushFacebook desktop decoder source"
hushfacebook_archive="$work_dir/tools/HushFacebook-${hushfacebook_commit}.tar.gz"
download_verified "$hushfacebook_url" "$hushfacebook_archive" "$hushfacebook_sha256" "$hushfacebook_size"
tar -xzf "$hushfacebook_archive" -C "$work_dir"
hushfacebook_dir="$work_dir/HushFacebook-${hushfacebook_commit}"
[[ -f "$hushfacebook_dir/scripts/superpack-desktop/build.gradle.kts" ]] || fail "Pinned HushFacebook source was not extracted"

echo "[3/8] Building the desktop Superpack decoder"
# Gradle 9 may request Maven .module metadata that the pinned upstream verification
# file predates. Refresh only missing checksums while retaining SHA-256 verification
# for every decoder dependency instead of disabling dependency verification.
sh "$hushfacebook_dir/gradlew" -p "$hushfacebook_dir/scripts/superpack-desktop" \
    --no-daemon --console=plain --write-verification-metadata sha256 installDist
decoder_lib="$hushfacebook_dir/scripts/superpack-desktop/build/install/superpack-desktop/lib"
[[ -f "$decoder_lib/superpack-desktop.jar" ]] || fail "Desktop decoder build did not produce its jar"

echo "[4/8] Extracting the base APK, Superpack store, metadata, and ARM64 decoder"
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

echo "[5/8] Decoding and verifying every secondary DEX"
mkdir -p "$work_dir/decoded"
decode_log="$output_dir/superpack-decode.log"
"$java_bin" -Xmx1g --enable-native-access=ALL-UNNAMED -cp "$decoder_lib/*" \
    hushfacebook.superpack.desktop.DesktopDecode \
    "$work_dir/libsuperpack-jni.so" "$work_dir/store-0.dex.spo" "$work_dir/metadata.txt" "$work_dir/decoded" \
    2>&1 | tee "$decode_log"
grep -q '^VERIFIED ' "$decode_log" || fail "Superpack decoding did not pass integrity verification"

storeless="$work_dir/facebook-storeless.apkm"
"$java_bin" -Xmx2g "$hushfacebook_dir/scripts/superpack/hushfacebook/superpack/StorelessApk.java" \
    "$input" "$work_dir/decoded" "$storeless" 2>&1 | tee "$output_dir/storeless-conversion.log"
[[ -s "$storeless" ]] || fail "Store-less APKM was not produced"

echo "[6/8] Selecting $patch_set HushFacebook modules"
patches_file="$work_dir/patches.txt"
python3 - "$hushfacebook_dir/patches-list.json" "$patch_set" "$patches_file" <<'PY'
import json
import pathlib
import sys

catalog = json.loads(pathlib.Path(sys.argv[1]).read_text(encoding="utf-8"))
mode = sys.argv[2]
selected = [patch["name"] for patch in catalog["patches"] if mode == "all" or patch.get("use")]
expected = 132 if mode == "all" else 127
if len(selected) != expected:
    raise SystemExit(f"Expected {expected} patches for {mode}, found {len(selected)}")
pathlib.Path(sys.argv[3]).write_text("\n".join(selected) + "\n", encoding="utf-8")
print(f"Selected {len(selected)} patches")
PY

echo "[7/8] Signing identity and Morphe patch run"
keystore="${MODSTUDIO_KEYSTORE:-$output_dir/signing/modstudio-facebook.p12}"
keystore_password="${MODSTUDIO_KEYSTORE_PASSWORD:-modstudio}"
key_alias="${MODSTUDIO_KEY_ALIAS:-modstudio}"
if [[ ! -f "$keystore" ]]; then
    mkdir -p "$(dirname "$keystore")"
    "$keytool_bin" -genkeypair -noprompt -storetype PKCS12 \
        -keystore "$keystore" -storepass "$keystore_password" -keypass "$keystore_password" \
        -alias "$key_alias" -dname "CN=Mod Studio Facebook, O=Mod Studio, C=BD" \
        -validity 3650 -keyalg RSA -keysize 2048 >/dev/null 2>&1
fi

output="$output_dir/facebook-mod-707827135-${patch_set}.apk"
report="$output_dir/patch-report.json"
rm -f "$output" "$report"
args_file="$work_dir/morphe.args"
python3 - "$args_file" "$bundle" "$output" "$work_dir/morphe-temp" "$report" \
    "$keystore" "$keystore_password" "$key_alias" "$patches_file" "$storeless" <<'PY'
import json
import pathlib
import sys

args_path, bundle, output, temp, report, keystore, password, alias, patches_file, storeless = sys.argv[1:]
args = [
    "patch", "--exclusive", "--force",
    "-p", bundle,
    "-o", output,
    "-t", temp,
    "-r", report,
    "--keystore", keystore,
    "--keystore-password", password,
    "--keystore-entry-alias", alias,
    "--keystore-entry-password", password,
]
for name in pathlib.Path(patches_file).read_text(encoding="utf-8").splitlines():
    if name:
        args.extend(["-e", name])
args.append(storeless)
pathlib.Path(args_path).write_text(
    "".join(json.dumps(arg, ensure_ascii=False) + "\n" for arg in args),
    encoding="utf-8",
)
PY
"$java_bin" -Xmx5g --enable-native-access=ALL-UNNAMED -jar "$morphe_jar" "@$args_file" \
    2>&1 | tee "$output_dir/morphe-patch.log"

echo "[8/8] Verifying report, signatures, and packaging"
python3 - "$report" "$patches_file" "$output" "$output_dir" <<'PY'
import json
import pathlib
import sys
import zipfile

report_path, patches_path, output_path, output_dir = sys.argv[1:]
report = json.loads(pathlib.Path(report_path).read_text(encoding="utf-8"))
selected = set(pathlib.Path(patches_path).read_text(encoding="utf-8").splitlines())
applied = set(report.get("appliedPatches", []))
failed = report.get("failedPatches", [])
if not report.get("success"):
    raise SystemExit(f"Morphe reported failure: {report.get('failureReason')} {report.get('failureDetail')}")
if failed:
    raise SystemExit(f"Morphe reported failed patches: {failed}")
if selected - applied:
    raise SystemExit(f"Patches missing from the report: {sorted(selected - applied)}")
if report.get("packageName") != "com.facebook.katana":
    raise SystemExit(f"Unexpected input package in report: {report.get('packageName')}")
if report.get("packageVersion") != "589.0.0.103.55":
    raise SystemExit(f"Unexpected version: {report.get('packageVersion')}")
if not pathlib.Path(output_path).is_file() or pathlib.Path(output_path).stat().st_size == 0:
    raise SystemExit("Morphe did not produce an APK")

expected_package = (
    "com.facebook.katana.hush"
    if "Clone install under another package name" in selected
    else "com.facebook.katana"
)
pathlib.Path(output_dir, "package-name.txt").write_text(expected_package + "\n", encoding="utf-8")

apk_dir = pathlib.Path(output_dir) / "apks"
apk_dir.mkdir(parents=True, exist_ok=True)
with zipfile.ZipFile(output_path) as bundle:
    names = [entry.filename for entry in bundle.infolist() if entry.filename.endswith(".apk") and not entry.is_dir()]
    if "base.apk" in names:
        packaging = "bundle"
        for name in names:
            target = apk_dir / pathlib.Path(name).name
            with bundle.open(name) as src, target.open("wb") as dst:
                while chunk := src.read(1024 * 1024):
                    dst.write(chunk)
    else:
        if "AndroidManifest.xml" not in bundle.namelist():
            raise SystemExit("Morphe output is neither an APK nor an APKM with base.apk")
        packaging = "single"
        names = []
pathlib.Path(output_dir, "packaging.txt").write_text(packaging + "\n", encoding="utf-8")
print(f"Verified {len(selected)} requested patches; output is a {packaging} APK")
PY

expected_package="$(cat "$output_dir/package-name.txt")"
aapt2="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}/build-tools/35.0.0/aapt2"
[[ -x "$aapt2" ]] || fail "Android SDK aapt2 was not found"
actual_package="$("$aapt2" dump packagename "$output")"
[[ "$actual_package" == "$expected_package" ]] || fail "Unexpected output package: $actual_package (expected $expected_package)"
echo "Verified output package: $actual_package" | tee "$output_dir/apk-metadata.txt"

apksigner="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}/build-tools/35.0.0/apksigner"
[[ -x "$apksigner" ]] || fail "Android SDK apksigner was not found"
: > "$output_dir/signer-certificate.txt"
sign_targets=("$output")
shopt -s nullglob
split_apks=("$output_dir"/apks/*.apk)
if (( ${#split_apks[@]} )); then
    sign_targets+=("${split_apks[@]}")
fi
for apk in "${sign_targets[@]}"; do
    echo "=== $(basename "$apk") ===" >> "$output_dir/signer-certificate.txt"
    "$apksigner" verify --verbose --print-certs "$apk" >> "$output_dir/signer-certificate.txt" 2>&1
done

packaging="$(cat "$output_dir/packaging.txt")"
if [[ "$packaging" == "single" ]]; then
    install_command="adb install -r $(basename "$output")"
else
    install_command="adb install-multiple apks/*.apk"
fi
if [[ "$expected_package" == "com.facebook.katana.hush" ]]; then
    coexistence_note="The selected clone patch installs this build as $expected_package beside stock Facebook."
else
    coexistence_note="This build uses Facebook's package name; uninstall stock Facebook first because the signing key differs."
fi

(
    cd "$output_dir"
    hash_files=("facebook-mod-707827135-${patch_set}.apk" patch-report.json)
    for apk in apks/*.apk; do
        hash_files+=("$apk")
    done
    sha256sum "${hash_files[@]}" > SHA256SUMS
)

cat > "$output_dir/INSTALL.txt" <<EOF
Facebook 589.0.0.103.55 build 707827135 Mod Studio build
Patch set: $patch_set ($(wc -l < "$patches_file") modules)
Output package: $expected_package
HushFacebook bundle: $bundle_version
Morphe Desktop: $morphe_version (Morphe Patcher 2.8.2)

This APK is signed with a local Mod Studio key, not Meta's key. It cannot update over
stock Facebook under the same package name. Back up Facebook data before replacing
an existing installation.
$coexistence_note

Install with ADB:
  $install_command

The pinned bundle formally declares builds 707827137 and 707827136. This build targets
the upstream-documented 707827135 input and uses Morphe --force for that mismatch.
On-device patch behavior still requires a smoke test.
EOF

echo "Built: $output"
echo "Report: $report"
echo "Install instructions: $output_dir/INSTALL.txt"
