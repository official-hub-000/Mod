#!/usr/bin/env python3
"""Apply direct custom modifications to an Apktool-decoded Facebook APK."""

from __future__ import annotations

import json
import pathlib
import re
import sys

from facebook_binary_manifest import patch_manifest

BOOLEAN_FALSE_METHODS = (
    ("Lcom/facebook/ads/AdsScreenshotDetector;", "A00", "(LX/0Awl;)Z"),
    ("Lcom/facebook/ads/screenshot/AdsScreenshotController;", "A00", "(LX/0Awl;)Z"),
    ("LX/0XZn;", "A1F", "()Z"),
    ("LX/0ZTO;", "A1F", "()Z"),
)

NULL_OBJECT_METHODS = (
    ("LX/0XZl;", "render", "(LX/02Jt;)LX/01Hf;"),
    ("LX/0XZn;", "A16", "(LX/01QY;)LX/01Hf;"),
    ("LX/0Z7A;", "render", "(LX/02Jt;)LX/01Hf;"),
    ("LX/0ZT3;", "A16", "(LX/01QY;)LX/01Hf;"),
    ("LX/0ZTO;", "A16", "(LX/01QY;)LX/01Hf;"),
    ("LX/0ZV8;", "A16", "(LX/01QY;)LX/01Hf;"),
    ("LX/0Z7O;", "render", "(LX/02Jt;)LX/01Hf;"),
    ("LX/0Z7P;", "render", "(LX/02Jt;)LX/01Hf;"),
)

MODULES = [
    (1, "Strip advertising permissions", "applied"),
    (2, "Disable Audience Network", "applied"),
    (3, "Hide sponsored feed posts", "unsupported"),
    (4, "Block ad screenshot telemetry", "applied"),
    (5, "Block ad prefetch and background downloads", "partial"),
    (6, "Disable app-install tracking and referrer collection", "applied"),
    (7, "Disable analytics upload services", "applied"),
    (8, "Disable crash and error-report uploads", "partial"),
    (9, "Disable Profilo, MQTT, and Pando telemetry", "partial"),
    (10, "Remove Google/Firebase analytics components", "partial"),
    (11, "Hide Suggested for you posts", "unsupported"),
    (12, "Hide People you may know", "unsupported"),
    (13, "Hide suggested groups", "unsupported"),
    (14, "Hide suggested Pages", "unsupported"),
    (15, "Hide Reels cards in the feed", "unsupported"),
    (16, "Hide the Stories tray", "unsupported"),
    (17, "Hide the Create story card", "unsupported"),
    (18, "Keep feed scroll position", "unsupported"),
    (19, "Disable automatic feed refresh", "unsupported"),
    (20, "Prefer chronological feed", "unsupported"),
    (21, "Remove the Reels tab", "unsupported"),
    (22, "Remove the Watch tab", "unsupported"),
    (23, "Disable feed video autoplay", "unsupported"),
    (24, "Disable Reels autoplay", "unsupported"),
    (25, "Force HD video playback", "unsupported"),
    (26, "Disable Data Saver", "unsupported"),
    (27, "Enable background audio", "unsupported"),
    (28, "Enable picture-in-picture for all videos", "unsupported"),
    (29, "Force full-screen Reels and video", "unsupported"),
    (30, "Disable video prefetch and caching", "unsupported"),
    (31, "Enable a video download button", "unsupported"),
    (32, "Enable photo download on long press", "unsupported"),
    (33, "Download profile photos in full resolution", "unsupported"),
    (34, "Copy post text", "unsupported"),
    (35, "Copy comment text", "unsupported"),
    (36, "Open media in an external player", "unsupported"),
    (37, "Extract or copy the media URL", "unsupported"),
    (38, "Preserve original Reels audio and block AI dubs", "unsupported"),
    (39, "Disable photo compression", "unsupported"),
    (40, "Disable video compression", "unsupported"),
    (41, "Force highest upload quality", "unsupported"),
    (42, "Preserve original audio on upload", "unsupported"),
    (43, "Allow screenshots everywhere", "applied"),
    (44, "Disable screenshot detection", "applied"),
    (45, "Hide typing indicators", "unsupported"),
    (46, "Hide active status", "unsupported"),
    (47, "Suppress read receipts", "unsupported"),
    (48, "Suppress story seen receipts", "unsupported"),
    (49, "Remove contacts permission and sync", "skipped_by_user"),
    (50, "Remove calendar permission", "skipped_by_user"),
    (51, "Block birthday notifications", "unsupported"),
    (52, "Block memories notifications", "unsupported"),
    (53, "Block trending notifications", "unsupported"),
    (54, "Block promotional notifications", "unsupported"),
    (55, "Disable notification badges", "unsupported"),
    (56, "Force dark mode", "unsupported"),
    (57, "AMOLED black theme", "unsupported"),
    (58, "Custom accent colour", "unsupported"),
    (59, "Custom font", "unsupported"),
    (60, "Compact feed spacing", "unsupported"),
    (61, "Hide bottom-navigation labels", "unsupported"),
    (62, "Hide the top search bar", "unsupported"),
    (63, "Disable Play Store updates", "unsupported"),
    (64, "Clone install under a custom package and name", "applied"),
    (65, "Remove Amazon ADM integration", "applied"),
    (66, "Disable Facebook login/SSO services", "unsupported"),
    (67, "Disable app widgets and shortcuts", "applied"),
    (68, "Disable battery and Wi-Fi monitoring", "applied"),
    (69, "Disable keep-warm and background receivers", "applied"),
    (70, "Disable direct-install services", "applied"),
]


def patch_method(path: pathlib.Path, class_desc: str, method_name: str, signature: str, kind: str) -> bool:
    text = path.read_text(encoding="utf-8", errors="replace")
    if class_desc not in text.splitlines()[0]:
        return False
    pattern = re.compile(
        rf"(\.method[^\n]*\b{re.escape(method_name)}{re.escape(signature)}[^\n]*\n)(.*?)(\n\.end method)",
        re.DOTALL,
    )
    match = pattern.search(text)
    if not match:
        return False
    if kind == "false":
        body = "\n    .locals 1\n    const/4 v0, 0x0\n    return v0"
    elif kind == "null":
        body = "\n    .locals 1\n    const/4 v0, 0x0\n    return-object v0"
    else:
        raise ValueError(kind)
    new_text = text[: match.start(2)] + body + text[match.end(2) :]
    path.write_text(new_text, encoding="utf-8")
    return True


def patch_dedup_provider_routing(apktool_dir: pathlib.Path, package: str, manifest_result: dict) -> list[dict]:
    """Route the clone's own message-dedup calls to its own protected provider.

    Preserve the Messenger/Lite authorities and all push functionality. These
    exact targets are specific to the inspected Facebook build and fail closed
    if the expected code or cloned manifest authority is missing.
    """
    old_authority = "com.facebook.katana.ClientMessagePushDedupInfoProvider"
    new_authority = package + ".ClientMessagePushDedupInfoProvider"
    if not any(
        item["from"] == old_authority and item["to"] == new_authority
        for item in manifest_result.get("renamedAuthorities", [])
    ):
        raise ValueError("Expected cloned message-dedup provider authority missing from manifest")
    targets = (
        ("X/085T.smali", 2),
        ("com/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl.smali", 1),
    )
    changes = []
    for relative_path, expected_count in targets:
        files = sorted(apktool_dir.glob("smali*/" + relative_path))
        if len(files) != 1:
            raise ValueError(f"Expected exactly one dedup routing target: {relative_path}; got {len(files)}")
        path = files[0]
        text = path.read_text(encoding="utf-8")
        count = text.count(old_authority)
        if count != expected_count:
            raise ValueError(f"Unexpected dedup authority count in {relative_path}: {count}, expected {expected_count}")
        path.write_text(text.replace(old_authority, new_authority), encoding="utf-8")
        changes.append({"file": str(path.relative_to(apktool_dir)), "replacements": count})
    return changes


def patch_smali(apktool_dir: pathlib.Path, package: str, manifest_result: dict) -> dict:
    dedup_routing = patch_dedup_provider_routing(apktool_dir, package, manifest_result)
    patched_methods = []
    for path in sorted(apktool_dir.glob("smali*/**/*.smali")):
        for class_desc, method_name, signature in BOOLEAN_FALSE_METHODS:
            if patch_method(path, class_desc, method_name, signature, "false"):
                patched_methods.append(f"{class_desc}->{method_name}{signature}")
        for class_desc, method_name, signature in NULL_OBJECT_METHODS:
            if patch_method(path, class_desc, method_name, signature, "null"):
                patched_methods.append(f"{class_desc}->{method_name}{signature}")

    flag_secure_files = []
    flag_secure_pattern = re.compile(r"const(?:/4|/16)?\s+(v\d+),\s+0x2000\b")
    for path in sorted(apktool_dir.glob("smali*/**/*.smali")):
        text = path.read_text(encoding="utf-8", errors="replace")
        lines = text.splitlines()
        changed = False
        for index, line in enumerate(lines):
            match = flag_secure_pattern.search(line)
            if not match:
                continue
            register = match.group(1)
            window = "\n".join(lines[index : index + 12])
            if re.search(rf"Landroid/view/Window;->(?:addFlags|setFlags)\(I\)V", window) and register in window:
                lines[index] = line.replace("0x2000", "0x0")
                changed = True
        if changed:
            path.write_text("\n".join(lines) + "\n", encoding="utf-8")
            flag_secure_files.append(str(path.relative_to(apktool_dir)))
    return {"patchedMethods": patched_methods, "flagSecureFiles": flag_secure_files, "messageDedupRouting": dedup_routing}


def write_reports(
    output_dir: pathlib.Path,
    package: str,
    label: str,
    manifest_result: dict,
    smali_result: dict,
) -> None:
    disabled = manifest_result["disabledComponents"]
    patched = smali_result["patchedMethods"]
    has_disabled = lambda prefix: any(component.startswith(prefix) for component in disabled)
    evidence = {
        1: bool(manifest_result["removedPermissions"]),
        2: has_disabled("com.facebook.audiencenetwork."),
        4: any("AdsScreenshot" in method for method in patched),
        5: has_disabled("com.facebook.directinstall."),
        6: any(
            has_disabled(prefix)
            for prefix in (
                "com.facebook.googleplay.GooglePlayInstallReferer",
                "com.facebook.feed.platformads.AppInstall",
                "com.facebook.katana.provider.InstallReferrerProvider",
            )
        ),
        7: has_disabled("com.facebook.analytics2."),
        8: has_disabled("com.facebook.analytics2."),
        9: has_disabled("com.facebook.profilo.upload."),
        10: has_disabled("com.google.android.datatransport.runtime."),
        43: bool(smali_result["flagSecureFiles"]),
        44: bool(patched),
        64: True,
        65: has_disabled("com.amazon.device.messaging") or has_disabled("com.facebook.push.adm."),
        67: has_disabled("com.facebook.fbshorts.appwidget.") or has_disabled("com.facebook.notifications.appwidget."),
        68: has_disabled("com.facebook.battery.monitor.") or has_disabled("com.facebook.glc."),
        69: any(
            has_disabled(prefix)
            for prefix in (
                "com.facebook.startup.appwarmer.KeepWarmReceiver",
                "com.facebook.katana.crossapp.warmup.ReelWarmupBroadcastReceiver",
                "com.facebook.katana.urimap.warmstart.WarmStartBroadcastReceiver",
            )
        ),
        70: has_disabled("com.facebook.directinstall."),
    }
    modules = []
    for number, title, status in MODULES:
        actual_status = status
        if status in {"applied", "partial"} and not evidence.get(number, False):
            actual_status = "unsupported"
        modules.append({"number": number, "title": title, "status": actual_status})
    counts = {}
    for module in modules:
        counts[module["status"]] = counts.get(module["status"], 0) + 1
    report = {
        "targetPackage": package,
        "targetLabel": label,
        "baseFacebook": {"version": "589.0.0.103.55", "versionCode": "707827135"},
        "runtimeValidated": False,
        "statusCounts": counts,
        "modules": modules,
        "manifest": manifest_result,
        "smali": smali_result,
    }
    (output_dir / "custom-patch-report.json").write_text(
        json.dumps(report, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )
    lines = [
        "# HubBook custom patch report",
        "",
        f"- Package: `{package}`",
        f"- App name: `{label}`",
        "- Base Facebook: `589.0.0.103.55` (`707827135`)",
        "- HushFacebook patches used: **0**",
        "- Standalone base APK: **required density split disabled**",
        "- Runtime/on-device validation: **not performed**",
        "",
        "`applied` means the source/APK modification is present; it does not claim on-device behavior was tested.",
        "",
        "## Status summary",
        "",
        f"- Applied: **{counts.get('applied', 0)}**",
        f"- Partial: **{counts.get('partial', 0)}**",
        f"- Unsupported: **{counts.get('unsupported', 0)}**",
        f"- Skipped by user: **{counts.get('skipped_by_user', 0)}**",
        "",
        "## Module status",
        "",
    ]
    for module in modules:
        lines.append(f"- **{module['number']}. {module['title']}:** `{module['status']}`")
    lines.extend(["", "## Manifest changes", ""])
    lines.append(f"- Removed advertising permissions: **{len(manifest_result['removedPermissions'])}**")
    lines.append(f"- Renamed clone-specific permissions: **{len(manifest_result.get('renamedPermissions', []))}**")
    lines.append(f"- Preserved contacts/calendar permissions: **{len(manifest_result['preservedContactCalendarPermissions'])}**")
    lines.append(f"- Disabled components: **{len(disabled)}**")
    lines.append(f"- Renamed provider authorities: **{len(manifest_result['renamedAuthorities'])}**")
    lines.append(f"- Preserved push components found: **{len(manifest_result['preservedPushComponents'])}**")
    lines.extend(["", "## Smali changes", ""])
    lines.append(f"- Patched methods: **{len(patched)}**")
    lines.append(f"- FLAG_SECURE files changed: **{len(smali_result['flagSecureFiles'])}**")
    lines.append(f"- Message-dedup provider routing files changed: **{len(smali_result['messageDedupRouting'])}**")
    (output_dir / "custom-patch-report.md").write_text("\n".join(lines) + "\n", encoding="utf-8")


def main() -> None:
    if len(sys.argv) not in {4, 5}:
        raise SystemExit("Usage: custom-facebook-patcher.py APKTOOL_DIR OUTPUT_DIR PACKAGE [LABEL]")
    apktool_dir = pathlib.Path(sys.argv[1]).resolve()
    output_dir = pathlib.Path(sys.argv[2]).resolve()
    package = sys.argv[3]
    label = sys.argv[4] if len(sys.argv) == 5 else "HubBook"
    output_dir.mkdir(parents=True, exist_ok=True)
    manifest_path = apktool_dir / "AndroidManifest.xml"
    if not manifest_path.is_file():
        raise SystemExit(f"Missing decoded manifest: {manifest_path}")
    patched_manifest, manifest_result = patch_manifest(manifest_path.read_bytes(), package, label)
    manifest_path.write_bytes(patched_manifest)
    smali_result = patch_smali(apktool_dir, package, manifest_result)
    write_reports(output_dir, package, label, manifest_result, smali_result)


if __name__ == "__main__":
    main()
